package consultorio.ui;

import consultorio.hilos.AutoRespaldo;
import consultorio.hilos.ImportadorPacientes;
import consultorio.hilos.RelojConsultorio;
import consultorio.modelo.Cita;
import consultorio.modelo.Paciente;
import consultorio.persistencia.ArchivoCitas;
import consultorio.persistencia.ArchivoPacientes;
import consultorio.persistencia.ServicioArchivos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;


public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String AUTORES = "Fabiola Elguezabal, Jesus Javier Fernandez, Akzel Perez, Aaron Cervantes";
    private static final File CARPETA_REPORTES = new File("reportes");
    private static final File CARPETA_RESPALDOS = new File("respaldos");
    private static final DateTimeFormatter FORMATO_ARCHIVO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final ArchivoPacientes pacientes;
    private final ArchivoCitas citas;
    private final ServicioArchivos servicio = new ServicioArchivos();

    private final DefaultTableModel modeloPacientes = crearModelo("ID", "Nombre", "CURP",
            "Teléfono", "Correo", "Fecha nac.", "Notas");
    private final DefaultTableModel modeloCitas = crearModelo("ID", "Paciente", "Fecha", "Hora",
            "Tratamiento", "Estado", "Notas");
    private final JTable tablaPacientes = new JTable(modeloPacientes);
    private final JTable tablaCitas = new JTable(modeloCitas);

    private final JTextField txtBuscarPac = new JTextField(18);
    private final JComboBox<String> cmbCampoPac =
            new JComboBox<>(new String[]{"Nombre", "CURP", "Teléfono", "Correo"});
    private final JTextField txtBuscarCit = new JTextField(18);
    private final JComboBox<String> cmbCampoCit =
            new JComboBox<>(new String[]{"Paciente", "Fecha", "Tratamiento", "Estado"});

    private final JButton btnModPac = new JButton("Modificar");
    private final JButton btnElimPac = new JButton("Eliminar");
    private final JButton btnModCit = new JButton("Modificar");
    private final JButton btnElimCit = new JButton("Eliminar");

    private final JLabel lblEstado = new JLabel("Listo.");
    private final JLabel lblReloj = new JLabel("--");
    private final JLabel lblProxima = new JLabel(" ");
    private final JProgressBar barra = new JProgressBar(0, 100);
    private final JButton btnCancelarImport = new JButton("Cancelar");

    private JMenuItem itemImportar;
    private JCheckBoxMenuItem chkAuto;
    private JCheckBoxMenuItem chkPausa;

    private RelojConsultorio reloj;
    private Thread hiloReloj;
    private AutoRespaldo autoRespaldo;
    private ImportadorPacientes importador;

  
    public VentanaPrincipal(ArchivoPacientes pacientes, ArchivoCitas citas) {
        super("Consultorio Dental");
        this.pacientes = pacientes;
        this.citas = citas;

        configurarTabla(tablaPacientes, this::modificarPaciente);
        configurarTabla(tablaCitas, this::modificarCita);
        DocumentListener alEscribir = alCambiar(this::refrescarTablas);
        txtBuscarPac.getDocument().addDocumentListener(alEscribir);
        txtBuscarCit.getDocument().addDocumentListener(alEscribir);
        cmbCampoPac.addActionListener(e -> refrescarTablas());
        cmbCampoCit.addActionListener(e -> refrescarTablas());
        btnModPac.addActionListener(e -> modificarPaciente());
        btnElimPac.addActionListener(e -> eliminarPaciente());
        btnModCit.addActionListener(e -> modificarCita());
        btnElimCit.addActionListener(e -> eliminarCita());
        barra.setStringPainted(true);
        barra.setVisible(false);
        btnCancelarImport.setVisible(false);
        btnCancelarImport.addActionListener(e -> {
            if (importador != null) {
                importador.cancelar();
            }
        });

        setJMenuBar(crearMenu());
        setLayout(new BorderLayout());
        add(crearPestanas(), BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);
        setSize(980, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        actualizarBotones();
        refrescarTablas();
        
        iniciarReloj();
    }


    private static DefaultTableModel crearModelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private void configurarTabla(JTable tabla, Runnable alDobleClic) {
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoCreateRowSorter(true);
        tabla.setRowHeight(22);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarBotones();
            }
        });
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    alDobleClic.run();
                }
            }
        });
    }

    private DocumentListener alCambiar(Runnable accion) {
        return new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                accion.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                accion.run();
            }
        };
    }

    private JMenuItem item(String texto, ActionListener accion) {
        JMenuItem it = new JMenuItem(texto);
        it.addActionListener(accion);
        return it;
    }

    private JMenuBar crearMenu() {
        JMenuBar barraMenu = new JMenuBar();

        JMenu archivo = new JMenu("Archivo");
        archivo.add(item("Exportar reporte (.txt)...", e -> exportarReporte()));
        archivo.add(item("Exportar pacientes (.csv)...", e -> exportarCsv()));
        itemImportar = item("Importar pacientes (.csv)...", e -> importarPacientes());
        archivo.add(itemImportar);
        archivo.addSeparator();
        archivo.add(item("Respaldar datos...", e -> respaldar()));
        archivo.add(item("Restaurar respaldo...", e -> restaurar()));
        archivo.addSeparator();
        JMenu admin = new JMenu("Administrar archivos");
        admin.add(item("Crear carpeta...", e -> crearCarpeta()));
        admin.add(item("Copiar archivo...", e -> copiarArchivo()));
        admin.add(item("Mover archivo...", e -> moverArchivo()));
        admin.add(item("Eliminar archivo...", e -> eliminarArchivo()));
        archivo.add(admin);
        archivo.addSeparator();
        archivo.add(item("Salir", e -> salir()));

        JMenu menuPac = new JMenu("Pacientes");
        JMenuItem nuevoPac = item("Nuevo paciente...", e -> nuevoPaciente());
        nuevoPac.setAccelerator(KeyStroke.getKeyStroke("control N"));
        menuPac.add(nuevoPac);
        menuPac.add(item("Modificar paciente...", e -> modificarPaciente()));
        menuPac.add(item("Eliminar paciente", e -> eliminarPaciente()));

        JMenu menuCit = new JMenu("Citas");
        JMenuItem nuevaCit = item("Nueva cita...", e -> nuevaCita());
        nuevaCit.setAccelerator(KeyStroke.getKeyStroke("control T"));
        menuCit.add(nuevaCit);
        menuCit.add(item("Modificar cita...", e -> modificarCita()));
        menuCit.add(item("Eliminar cita", e -> eliminarCita()));

        JMenu herramientas = new JMenu("Herramientas");
        herramientas.add(item("Buscar y reemplazar en notas...", e -> buscarReemplazar()));
        herramientas.addSeparator();
        chkAuto = new JCheckBoxMenuItem("Respaldo automático");
        chkAuto.addActionListener(e -> alternarAutoRespaldo(chkAuto.isSelected()));
        chkPausa = new JCheckBoxMenuItem("Pausar respaldo automático");
        chkPausa.setEnabled(false);
        chkPausa.addActionListener(e -> {
            if (autoRespaldo != null) {
                if (chkPausa.isSelected()) {
                    autoRespaldo.pausar();
                    mostrarEstado("Respaldo automático en pausa.");
                } else {
                    autoRespaldo.reanudar();
                    mostrarEstado("Respaldo automático reanudado.");
                }
            }
        });
        herramientas.add(chkAuto);
        herramientas.add(chkPausa);

        JMenu ayuda = new JMenu("Ayuda");
        ayuda.add(item("Acerca de...", e -> UiUtil.exito(this,
                "Consultorio Dental bien pro\nProyecto Final -Sentimientos Programacionales III\n" + AUTORES)));

        barraMenu.add(archivo);
        barraMenu.add(menuPac);
        barraMenu.add(menuCit);
        barraMenu.add(herramientas);
        barraMenu.add(ayuda);
        return barraMenu;
    }

    private JTabbedPane crearPestanas() {
        JTabbedPane tabs = new JTabbedPane();
        JButton nuevoPac = new JButton("Nuevo");
        nuevoPac.addActionListener(e -> nuevoPaciente());
        JButton nuevaCit = new JButton("Nueva");
        nuevaCit.addActionListener(e -> nuevaCita());
        tabs.addTab("Pacientes", crearPanelTabla(tablaPacientes, txtBuscarPac, cmbCampoPac,
                nuevoPac, btnModPac, btnElimPac));
        tabs.addTab("Citas", crearPanelTabla(tablaCitas, txtBuscarCit, cmbCampoCit,
                nuevaCit, btnModCit, btnElimCit));
        return tabs;
    }

    private JPanel crearPanelTabla(JTable tabla, JTextField txt, JComboBox<String> combo,
            JButton... botones) {
        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        busqueda.add(new JLabel("Buscar por:"));
        busqueda.add(combo);
        busqueda.add(txt);

        JPanel acciones = new JPanel(new GridLayout(0, 1, 0, 6));
        for (JButton b : botones) {
            acciones.add(b);
        }
        JPanel lateral = new JPanel(new BorderLayout());
        lateral.add(acciones, BorderLayout.NORTH);

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        panel.add(busqueda, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(lateral, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearBarraEstado() {
        JPanel izquierda = new JPanel(new BorderLayout(8, 0));
        izquierda.add(lblEstado, BorderLayout.WEST);
        JPanel progreso = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        progreso.add(barra);
        progreso.add(btnCancelarImport);
        izquierda.add(progreso, BorderLayout.CENTER);

        JPanel derecha = new JPanel();
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.X_AXIS));
        derecha.add(lblProxima);
        derecha.add(javax.swing.Box.createHorizontalStrut(16));
        derecha.add(lblReloj);

        JPanel estado = new JPanel(new BorderLayout());
        estado.setBorder(new EmptyBorder(4, 8, 4, 8));
        estado.add(izquierda, BorderLayout.WEST);
        estado.add(derecha, BorderLayout.EAST);
        return estado;
    }


    private void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void actualizarBotones() {
        boolean pac = tablaPacientes.getSelectedRow() >= 0;
        boolean cit = tablaCitas.getSelectedRow() >= 0;
        btnModPac.setEnabled(pac);
        btnElimPac.setEnabled(pac);
        btnModCit.setEnabled(cit);
        btnElimCit.setEnabled(cit);
    }

    private int idSeleccionado(JTable tabla, DefaultTableModel modelo) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            return -1;
        }
        return (Integer) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 0);
    }

    private static Pattern filtro(String texto) {
        return Pattern.compile(Pattern.quote(texto.trim()),
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    private void refrescarTablas() {
        try {
            List<Paciente> listaPac = pacientes.listar();
            Map<Integer, String> nombres = new HashMap<>();
            for (Paciente p : listaPac) {
                nombres.put(p.getId(), p.getNombre());
            }

            Pattern fp = filtro(txtBuscarPac.getText());
            int campoPac = cmbCampoPac.getSelectedIndex();
            modeloPacientes.setRowCount(0);
            for (Paciente p : listaPac) {
                String[] campos = {p.getNombre(), p.getCurp(), p.getTelefono(), p.getCorreo()};
                if (fp.matcher(campos[campoPac]).find()) {
                    modeloPacientes.addRow(new Object[]{p.getId(), p.getNombre(), p.getCurp(),
                        p.getTelefono(), p.getCorreo(), p.getFechaNacimiento(), p.getNotas()});
                }
            }

            List<Cita> listaCit = citas.listar();
            listaCit.sort(Comparator.comparing(Cita::getFechaHora));
            Pattern fc = filtro(txtBuscarCit.getText());
            int campoCit = cmbCampoCit.getSelectedIndex();
            modeloCitas.setRowCount(0);
            for (Cita c : listaCit) {
                String paciente = nombres.getOrDefault(c.getIdPaciente(), "(paciente eliminado)");
                String[] campos = {paciente, c.getFecha(), c.getTratamiento(), c.getEstado()};
                if (fc.matcher(campos[campoCit]).find()) {
                    modeloCitas.addRow(new Object[]{c.getId(), paciente, c.getFecha(), c.getHora(),
                        c.getTratamiento(), c.getEstado(), c.getNotas()});
                }
            }
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudieron leer los datos: " + ex.getMessage());
        }
        actualizarBotones();
    }

    private void nuevoPaciente() {
        PacienteDialog d = new PacienteDialog(this, null);
        d.setVisible(true);
        guardarPaciente(d.getResultado(), "agregado");
    }

    private void modificarPaciente() {
        int id = idSeleccionado(tablaPacientes, modeloPacientes);
        if (id < 0) {
            UiUtil.aviso(this, "Selecciona un paciente de la tabla.");
            return;
        }
        try {
            Paciente actual = pacientes.consultar(id);
            if (actual == null) {
                UiUtil.error(this, "El paciente ya no existe.");
                refrescarTablas();
                return;
            }
            PacienteDialog d = new PacienteDialog(this, actual);
            d.setVisible(true);
            guardarPaciente(d.getResultado(), "modificado");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo leer el paciente: " + ex.getMessage());
        }
    }

    private void guardarPaciente(Paciente p, String verbo) {
        if (p == null) {
            return;
        }
        try {
            if (pacientes.guardar(p)) {
                refrescarTablas();
                mostrarEstado("Paciente " + verbo + ": " + p.getNombre());
                UiUtil.exito(this, "Paciente " + verbo + " correctamente.");
            } else {
                UiUtil.error(this, "Campo 'CURP': ya existe otro paciente con esa CURP.");
            }
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo guardar el paciente: " + ex.getMessage());
        }
    }

    private void eliminarPaciente() {
        int id = idSeleccionado(tablaPacientes, modeloPacientes);
        if (id < 0) {
            UiUtil.aviso(this, "Selecciona un paciente de la tabla.");
            return;
        }
        if (!UiUtil.confirmar(this, "¿Eliminar al paciente #" + id + " y todas sus citas?")) {
            return;
        }
        try {
            pacientes.baja(id);
            int n = citas.bajaPorPaciente(id);
            refrescarTablas();
            mostrarEstado("Paciente eliminado.");
            UiUtil.exito(this, "Paciente eliminado correctamente (" + n + " cita(s) eliminadas).");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo eliminar el paciente: " + ex.getMessage());
        }
    }

   
    private void nuevaCita() {
        try {
            List<Paciente> lista = pacientes.listar();
            if (lista.isEmpty()) {
                UiUtil.aviso(this, "Primero registra al menos un paciente.");
                return;
            }
            CitaDialog d = new CitaDialog(this, lista, null);
            d.setVisible(true);
            guardarCita(d.getResultado(), "agendada");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudieron leer los pacientes: " + ex.getMessage());
        }
    }

    private void modificarCita() {
        int id = idSeleccionado(tablaCitas, modeloCitas);
        if (id < 0) {
            UiUtil.aviso(this, "Selecciona una cita de la tabla.");
            return;
        }
        try {
            Cita actual = citas.consultar(id);
            if (actual == null) {
                UiUtil.error(this, "La cita ya no existe.");
                refrescarTablas();
                return;
            }
            CitaDialog d = new CitaDialog(this, pacientes.listar(), actual);
            d.setVisible(true);
            guardarCita(d.getResultado(), "modificada");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo leer la cita: " + ex.getMessage());
        }
    }

    private void guardarCita(Cita c, String verbo) {
        if (c == null) {
            return;
        }
        try {
            if (citas.guardar(c)) {
                refrescarTablas();
                mostrarEstado("Cita " + verbo + " (" + c.getFecha() + " " + c.getHora() + ").");
                UiUtil.exito(this, "Cita " + verbo + " correctamente.");
            } else {
                UiUtil.error(this, "Campo 'Hora': ya hay una cita pendiente en esa fecha y hora.");
            }
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo guardar la cita: " + ex.getMessage());
        }
    }

    private void eliminarCita() {
        int id = idSeleccionado(tablaCitas, modeloCitas);
        if (id < 0) {
            UiUtil.aviso(this, "Selecciona una cita de la tabla.");
            return;
        }
        if (!UiUtil.confirmar(this, "¿Eliminar la cita #" + id + "?")) {
            return;
        }
        try {
            citas.baja(id);
            refrescarTablas();
            mostrarEstado("Cita eliminada.");
            UiUtil.exito(this, "Cita eliminada correctamente.");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo eliminar la cita: " + ex.getMessage());
        }
    }

    

    private void exportarReporte() {
        File f = UiUtil.elegirArchivoGuardar(this, CARPETA_REPORTES, "reporte_consultorio.txt",
                "Archivo de texto (*.txt)", "txt");
        if (f == null) {
            return;
        }
        try {
            servicio.exportarReporte(f, pacientes.listar(), citas.listar());
            mostrarEstado("Reporte exportado " + f.getName());
            UiUtil.exito(this, "Reporte exportado correctamente en:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo exportar el reporte " + ex.getMessage());
        }
    }

    private void exportarCsv() {
        File f = UiUtil.elegirArchivoGuardar(this, CARPETA_REPORTES, "pacientes.csv",
                "Archivo CSV (*.csv)", "csv");
        if (f == null) {
            return;
        }
        try {
            servicio.exportarCsv(f, pacientes.listar());
            mostrarEstado("Pacientes exportados: " + f.getName());
            UiUtil.exito(this, "Pacientes exportados correctamente en:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo exportar el CSV: " + ex.getMessage());
        }
    }

    private void importarPacientes() {
        File f = UiUtil.elegirArchivoAbrir(this, CARPETA_REPORTES, "Archivo CSV (*.csv)", "csv");
        if (f == null) {
            return;
        }
        itemImportar.setEnabled(false);
        barra.setValue(0);
        barra.setVisible(true);
        btnCancelarImport.setVisible(true);
        importador = new ImportadorPacientes(f, pacientes, new ImportadorPacientes.Listener() {
            @Override
            public void progreso(int porcentaje, String mensaje) {
                barra.setValue(porcentaje);
                mostrarEstado(mensaje);
            }

            @Override
            public void terminado(int importados, int rechazados, List<String> errores) {
                terminarImportacion();
                refrescarTablas();
                mostrarEstado("Importación terminada: " + importados + " agregado(s), "
                        + rechazados + " rechazado(s).");
                StringBuilder sb = new StringBuilder();
                sb.append(importados).append(" paciente(s) importado(s).\n");
                sb.append(rechazados).append(" línea(s) rechazada(s).\n");
                for (String e : errores) {
                    sb.append("\n").append(e);
                }
                UiUtil.mostrarTexto(VentanaPrincipal.this, "Resultado de la importación",
                        sb.toString(), rechazados == 0 ? JOptionPane.INFORMATION_MESSAGE
                                : JOptionPane.WARNING_MESSAGE);
            }

            @Override
            public void fallo(String mensaje) {
                terminarImportacion();
                refrescarTablas();
                UiUtil.error(VentanaPrincipal.this, mensaje);
            }
        });
        Thread hilo = new Thread(importador, "Importador");
        hilo.start();
    }

    private void terminarImportacion() {
        barra.setVisible(false);
        btnCancelarImport.setVisible(false);
        itemImportar.setEnabled(true);
        importador = null;
    }

    private void respaldar() {
        String sugerido = "respaldo_" + LocalDateTime.now().format(FORMATO_ARCHIVO) + ".bak";
        File f = UiUtil.elegirArchivoGuardar(this, CARPETA_RESPALDOS, sugerido,
                "Respaldo (*.bak)", "bak");
        if (f == null) {
            return;
        }
        try {
            servicio.respaldar(f, pacientes, citas);
            mostrarEstado("Respaldo creado: " + f.getName());
            UiUtil.exito(this, "Respaldo creado correctamente en:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo crear el respaldo: " + ex.getMessage());
        }
    }

    private void restaurar() {
        File f = UiUtil.elegirArchivoAbrir(this, CARPETA_RESPALDOS, "Respaldo (*.bak)", "bak");
        if (f == null || !UiUtil.confirmar(this,
                "Esto reemplazará TODOS los datos actuales por los del respaldo. ¿Continuar?")) {
            return;
        }
        try {
            servicio.restaurar(f, pacientes, citas);
            refrescarTablas();
            mostrarEstado("Respaldo restaurado: " + f.getName());
            UiUtil.exito(this, "Respaldo restaurado correctamente.");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo restaurar el respaldo: " + ex.getMessage());
        }
    }

    private void crearCarpeta() {
        JFileChooser fc = new JFileChooser(new File("."));
        fc.setDialogTitle("Elige la carpeta donde se creará la nueva");
        fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        String nombre = JOptionPane.showInputDialog(this, "Nombre de la nueva carpeta:");
        if (nombre == null) {
            return;
        }
        try {
            File nueva = servicio.crearCarpeta(fc.getSelectedFile(), nombre.trim());
            UiUtil.exito(this, "Carpeta creada:\n" + nueva.getAbsolutePath());
        } catch (IllegalArgumentException | IOException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void copiarArchivo() {
        File origen = UiUtil.elegirArchivoAbrir(this, new File("."), "Cualquier archivo");
        if (origen == null) {
            return;
        }
        File destino = UiUtil.elegirArchivoGuardar(this, origen.getParentFile(),
                "copia_" + origen.getName(), null, null);
        if (destino == null) {
            return;
        }
        try {
            servicio.copiar(origen, destino);
            UiUtil.exito(this, "Archivo copiado correctamente.");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo copiar el archivo: " + ex.getMessage());
        }
    }

    private void moverArchivo() {
        File origen = UiUtil.elegirArchivoAbrir(this, new File("."), "Cualquier archivo");
        if (origen == null) {
            return;
        }
        File destino = UiUtil.elegirArchivoGuardar(this, origen.getParentFile(),
                origen.getName(), null, null);
        if (destino == null) {
            return;
        }
        try {
            servicio.mover(origen, destino);
            UiUtil.exito(this, "Archivo movido correctamente.");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo mover el archivo: " + ex.getMessage());
        }
    }

    private void eliminarArchivo() {
        File f = UiUtil.elegirArchivoAbrir(this, CARPETA_RESPALDOS, "Cualquier archivo");
        if (f == null || !UiUtil.confirmar(this, "¿Eliminar definitivamente " + f.getName() + "?")) {
            return;
        }
        try {
            servicio.eliminar(f);
            UiUtil.exito(this, "Archivo eliminado correctamente.");
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo eliminar el archivo: " + ex.getMessage());
        }
    }


    private void buscarReemplazar() {
        new BuscarReemplazarDialog(this, pacientes, citas, this::refrescarTablas).setVisible(true);
    }

    private void iniciarReloj() {
        reloj = new RelojConsultorio(lblReloj, lblProxima, pacientes, citas);
        hiloReloj = new Thread(reloj, "Reloj");
        hiloReloj.setDaemon(true);
        hiloReloj.start();
    }

    private Integer pedirIntervalo() {
        while (true) {
            String texto = JOptionPane.showInputDialog(this,
                    "Intervalo del respaldo automático en segundos (10 a 3600):", "60");
            if (texto == null) {
                return null;
            }
            texto = texto.trim();
            if (texto.matches("\\d{2,4}") && Integer.parseInt(texto) >= 10
                    && Integer.parseInt(texto) <= 3600) {
                return Integer.parseInt(texto);
            }
            UiUtil.error(this, "Campo 'Intervalo': escribe un número entero entre 10 y 3600.");
        }
    }

    private void alternarAutoRespaldo(boolean activar) {
        if (activar) {
            Integer segundos = pedirIntervalo();
            if (segundos == null) {
                chkAuto.setSelected(false);
                return;
            }
            autoRespaldo = new AutoRespaldo(pacientes, citas, servicio, CARPETA_RESPALDOS,
                    segundos, this::mostrarEstado);
            autoRespaldo.setDaemon(true);
            autoRespaldo.start();
            chkPausa.setEnabled(true);
            mostrarEstado("Respaldo automático activado cada " + segundos + " s.");
        } else if (autoRespaldo != null) {
            autoRespaldo.detener();
            autoRespaldo = null;
            chkPausa.setSelected(false);
            chkPausa.setEnabled(false);
        }
    }

    private void salir() {
        reloj.detener();
        hiloReloj.interrupt();
        if (autoRespaldo != null) {
            autoRespaldo.detener();
        }
        if (importador != null) {
            importador.cancelar();
        }
        dispose();
    }
    //AKZELINI
}
