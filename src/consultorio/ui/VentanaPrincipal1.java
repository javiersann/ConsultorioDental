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
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;


public class VentanaPrincipal1 extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final String AUTORES = "Fabiola Elguezabal, Jesus Javier Fernandez, Akzel Perez, Aaron Cervantes";
    private static final File CARPETA_REPORTES = new File("reportes");
    private static final File CARPETA_RESPALDOS = new File("respaldos");
    private static final DateTimeFormatter FORMATO_ARCHIVO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final ArchivoPacientes pacientes;
    private final ArchivoCitas citas;
    private final ServicioArchivos servicio = new ServicioArchivos();

    private DefaultTableModel modeloPacientes;
    private DefaultTableModel modeloCitas;

    private RelojConsultorio reloj;
    private Thread hiloReloj;
    private AutoRespaldo autoRespaldo;
    private ImportadorPacientes importador;

  
    public VentanaPrincipal1(ArchivoPacientes pacientes, ArchivoCitas citas) {
        this.pacientes = pacientes;
        this.citas = citas;

        initComponents();

        // Los modelos de las tablas los crea el diseñador (pestaña Design).
        modeloPacientes = (DefaultTableModel) tablaPacientes.getModel();
        modeloCitas = (DefaultTableModel) tablaCitas.getModel();

        configurarTabla(tablaPacientes, this::modificarPaciente);
        configurarTabla(tablaCitas, this::modificarCita);
        DocumentListener alEscribir = alCambiar(this::refrescarTablas);
        txtBuscarPac.getDocument().addDocumentListener(alEscribir);
        txtBuscarCit.getDocument().addDocumentListener(alEscribir);

        itemNuevoPac.setAccelerator(KeyStroke.getKeyStroke("control N"));
        itemNuevaCit.setAccelerator(KeyStroke.getKeyStroke("control T"));

        setSize(980, 580);
        setLocationRelativeTo(null);

        actualizarBotones();
        refrescarTablas();

        iniciarReloj();
    }

    /**
    
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabs = new javax.swing.JTabbedPane();
        panelPacientes = new javax.swing.JPanel();
        lblBuscarPac = new javax.swing.JLabel();
        cmbCampoPac = new javax.swing.JComboBox<>();
        txtBuscarPac = new javax.swing.JTextField();
        scrollPacientes = new javax.swing.JScrollPane();
        tablaPacientes = new javax.swing.JTable();
        btnNuevoPac = new javax.swing.JButton();
        btnModPac = new javax.swing.JButton();
        btnElimPac = new javax.swing.JButton();
        panelCitas = new javax.swing.JPanel();
        lblBuscarCit = new javax.swing.JLabel();
        cmbCampoCit = new javax.swing.JComboBox<>();
        txtBuscarCit = new javax.swing.JTextField();
        scrollCitas = new javax.swing.JScrollPane();
        tablaCitas = new javax.swing.JTable();
        btnNuevaCit = new javax.swing.JButton();
        btnModCit = new javax.swing.JButton();
        btnElimCit = new javax.swing.JButton();
        panelEstado = new javax.swing.JPanel();
        lblEstado = new javax.swing.JLabel();
        barra = new javax.swing.JProgressBar();
        btnCancelarImport = new javax.swing.JButton();
        lblProxima = new javax.swing.JLabel();
        lblReloj = new javax.swing.JLabel();
        menuBar = new javax.swing.JMenuBar();
        menuArchivo = new javax.swing.JMenu();
        itemExportarReporte = new javax.swing.JMenuItem();
        itemExportarCsv = new javax.swing.JMenuItem();
        itemImportar = new javax.swing.JMenuItem();
        separadorArchivo1 = new javax.swing.JPopupMenu.Separator();
        itemRespaldar = new javax.swing.JMenuItem();
        itemRestaurar = new javax.swing.JMenuItem();
        separadorArchivo2 = new javax.swing.JPopupMenu.Separator();
        menuAdmin = new javax.swing.JMenu();
        itemCrearCarpeta = new javax.swing.JMenuItem();
        itemCopiarArchivo = new javax.swing.JMenuItem();
        itemMoverArchivo = new javax.swing.JMenuItem();
        itemEliminarArchivo = new javax.swing.JMenuItem();
        separadorArchivo3 = new javax.swing.JPopupMenu.Separator();
        itemSalir = new javax.swing.JMenuItem();
        menuPacientes = new javax.swing.JMenu();
        itemNuevoPac = new javax.swing.JMenuItem();
        itemModPac = new javax.swing.JMenuItem();
        itemElimPac = new javax.swing.JMenuItem();
        menuCitas = new javax.swing.JMenu();
        itemNuevaCit = new javax.swing.JMenuItem();
        itemModCit = new javax.swing.JMenuItem();
        itemElimCit = new javax.swing.JMenuItem();
        menuHerramientas = new javax.swing.JMenu();
        itemBuscarReemplazar = new javax.swing.JMenuItem();
        separadorHerramientas = new javax.swing.JPopupMenu.Separator();
        chkAuto = new javax.swing.JCheckBoxMenuItem();
        chkPausa = new javax.swing.JCheckBoxMenuItem();
        menuAyuda = new javax.swing.JMenu();
        itemAcerca = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Consultorio Dental");
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosing(java.awt.event.WindowEvent evt) {
                formWindowClosing(evt);
            }
        });

        lblBuscarPac.setText("Buscar por:");

        cmbCampoPac.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nombre", "CURP", "Teléfono", "Correo" }));
        cmbCampoPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbCampoPacActionPerformed(evt);
            }
        });

        txtBuscarPac.setColumns(18);

        tablaPacientes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Nombre", "CURP", "Teléfono", "Correo", "Fecha nac.", "Notas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollPacientes.setViewportView(tablaPacientes);

        btnNuevoPac.setText("Nuevo");
        btnNuevoPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoPacActionPerformed(evt);
            }
        });

        btnModPac.setText("Modificar");
        btnModPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModPacActionPerformed(evt);
            }
        });

        btnElimPac.setText("Eliminar");
        btnElimPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnElimPacActionPerformed(evt);
            }
        });

        org.jdesktop.layout.GroupLayout panelPacientesLayout = new org.jdesktop.layout.GroupLayout(panelPacientes);
        panelPacientes.setLayout(panelPacientesLayout);
        panelPacientesLayout.setHorizontalGroup(
            panelPacientesLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(panelPacientesLayout.createSequentialGroup()
                .add(10, 10, 10)
                .add(panelPacientesLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(panelPacientesLayout.createSequentialGroup()
                        .add(lblBuscarPac)
                        .add(6, 6, 6)
                        .add(cmbCampoPac, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                        .add(6, 6, 6)
                        .add(txtBuscarPac, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                    .add(scrollPacientes, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 417, Short.MAX_VALUE))
                .add(8, 8, 8)
                .add(panelPacientesLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING, false)
                    .add(btnNuevoPac, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(btnModPac, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(btnElimPac, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .add(10, 10, 10))
        );
        panelPacientesLayout.setVerticalGroup(
            panelPacientesLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(panelPacientesLayout.createSequentialGroup()
                .add(10, 10, 10)
                .add(panelPacientesLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(lblBuscarPac)
                    .add(cmbCampoPac, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(txtBuscarPac, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                .add(8, 8, 8)
                .add(panelPacientesLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(scrollPacientes, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 149, Short.MAX_VALUE)
                    .add(panelPacientesLayout.createSequentialGroup()
                        .add(btnNuevoPac)
                        .add(6, 6, 6)
                        .add(btnModPac)
                        .add(6, 6, 6)
                        .add(btnElimPac)))
                .add(10, 10, 10))
        );

        tabs.addTab("Pacientes", panelPacientes);

        lblBuscarCit.setText("Buscar por:");

        cmbCampoCit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Paciente", "Fecha", "Tratamiento", "Estado" }));
        cmbCampoCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbCampoCitActionPerformed(evt);
            }
        });

        txtBuscarCit.setColumns(18);

        tablaCitas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Paciente", "Fecha", "Hora", "Tratamiento", "Estado", "Notas"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrollCitas.setViewportView(tablaCitas);

        btnNuevaCit.setText("Nueva");
        btnNuevaCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaCitActionPerformed(evt);
            }
        });

        btnModCit.setText("Modificar");
        btnModCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModCitActionPerformed(evt);
            }
        });

        btnElimCit.setText("Eliminar");
        btnElimCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnElimCitActionPerformed(evt);
            }
        });

        org.jdesktop.layout.GroupLayout panelCitasLayout = new org.jdesktop.layout.GroupLayout(panelCitas);
        panelCitas.setLayout(panelCitasLayout);
        panelCitasLayout.setHorizontalGroup(
            panelCitasLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(panelCitasLayout.createSequentialGroup()
                .add(10, 10, 10)
                .add(panelCitasLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(panelCitasLayout.createSequentialGroup()
                        .add(lblBuscarCit)
                        .add(6, 6, 6)
                        .add(cmbCampoCit, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                        .add(6, 6, 6)
                        .add(txtBuscarCit, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                    .add(scrollCitas, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 417, Short.MAX_VALUE))
                .add(8, 8, 8)
                .add(panelCitasLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING, false)
                    .add(btnNuevaCit, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(btnModCit, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .add(btnElimCit, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .add(10, 10, 10))
        );
        panelCitasLayout.setVerticalGroup(
            panelCitasLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(panelCitasLayout.createSequentialGroup()
                .add(10, 10, 10)
                .add(panelCitasLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(lblBuscarCit)
                    .add(cmbCampoCit, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(txtBuscarCit, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE))
                .add(8, 8, 8)
                .add(panelCitasLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
                    .add(scrollCitas, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, 149, Short.MAX_VALUE)
                    .add(panelCitasLayout.createSequentialGroup()
                        .add(btnNuevaCit)
                        .add(6, 6, 6)
                        .add(btnModCit)
                        .add(6, 6, 6)
                        .add(btnElimCit)))
                .add(10, 10, 10))
        );

        tabs.addTab("Citas", panelCitas);

        getContentPane().add(tabs, java.awt.BorderLayout.CENTER);

        lblEstado.setText("Listo.");

        barra.setStringPainted(true);

        btnCancelarImport.setText("Cancelar");
        btnCancelarImport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarImportActionPerformed(evt);
            }
        });

        lblProxima.setText(" ");

        lblReloj.setText("--");

        org.jdesktop.layout.GroupLayout panelEstadoLayout = new org.jdesktop.layout.GroupLayout(panelEstado);
        panelEstado.setLayout(panelEstadoLayout);
        panelEstadoLayout.setHorizontalGroup(
            panelEstadoLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(panelEstadoLayout.createSequentialGroup()
                .add(8, 8, 8)
                .add(lblEstado)
                .add(8, 8, 8)
                .add(barra, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                .add(6, 6, 6)
                .add(btnCancelarImport)
                .add(0, 439, Short.MAX_VALUE)
                .add(lblProxima)
                .add(16, 16, 16)
                .add(lblReloj)
                .add(8, 8, 8))
        );
        panelEstadoLayout.setVerticalGroup(
            panelEstadoLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.LEADING)
            .add(panelEstadoLayout.createSequentialGroup()
                .add(4, 4, 4)
                .add(panelEstadoLayout.createParallelGroup(org.jdesktop.layout.GroupLayout.BASELINE)
                    .add(lblEstado)
                    .add(barra, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE, org.jdesktop.layout.GroupLayout.DEFAULT_SIZE, org.jdesktop.layout.GroupLayout.PREFERRED_SIZE)
                    .add(btnCancelarImport)
                    .add(lblProxima)
                    .add(lblReloj))
                .add(4, 4, 4))
        );

        getContentPane().add(panelEstado, java.awt.BorderLayout.PAGE_END);

        menuArchivo.setText("Archivo");

        itemExportarReporte.setText("Exportar reporte (.txt)...");
        itemExportarReporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemExportarReporteActionPerformed(evt);
            }
        });
        menuArchivo.add(itemExportarReporte);

        itemExportarCsv.setText("Exportar pacientes (.csv)...");
        itemExportarCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemExportarCsvActionPerformed(evt);
            }
        });
        menuArchivo.add(itemExportarCsv);

        itemImportar.setText("Importar pacientes (.csv)...");
        itemImportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemImportarActionPerformed(evt);
            }
        });
        menuArchivo.add(itemImportar);
        menuArchivo.add(separadorArchivo1);

        itemRespaldar.setText("Respaldar datos...");
        itemRespaldar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemRespaldarActionPerformed(evt);
            }
        });
        menuArchivo.add(itemRespaldar);

        itemRestaurar.setText("Restaurar respaldo...");
        itemRestaurar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemRestaurarActionPerformed(evt);
            }
        });
        menuArchivo.add(itemRestaurar);
        menuArchivo.add(separadorArchivo2);

        menuAdmin.setText("Administrar archivos");

        itemCrearCarpeta.setText("Crear carpeta...");
        itemCrearCarpeta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemCrearCarpetaActionPerformed(evt);
            }
        });
        menuAdmin.add(itemCrearCarpeta);

        itemCopiarArchivo.setText("Copiar archivo...");
        itemCopiarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemCopiarArchivoActionPerformed(evt);
            }
        });
        menuAdmin.add(itemCopiarArchivo);

        itemMoverArchivo.setText("Mover archivo...");
        itemMoverArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemMoverArchivoActionPerformed(evt);
            }
        });
        menuAdmin.add(itemMoverArchivo);

        itemEliminarArchivo.setText("Eliminar archivo...");
        itemEliminarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemEliminarArchivoActionPerformed(evt);
            }
        });
        menuAdmin.add(itemEliminarArchivo);

        menuArchivo.add(menuAdmin);
        menuArchivo.add(separadorArchivo3);

        itemSalir.setText("Salir");
        itemSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemSalirActionPerformed(evt);
            }
        });
        menuArchivo.add(itemSalir);

        menuBar.add(menuArchivo);

        menuPacientes.setText("Pacientes");

        itemNuevoPac.setText("Nuevo paciente...");
        itemNuevoPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemNuevoPacActionPerformed(evt);
            }
        });
        menuPacientes.add(itemNuevoPac);

        itemModPac.setText("Modificar paciente...");
        itemModPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemModPacActionPerformed(evt);
            }
        });
        menuPacientes.add(itemModPac);

        itemElimPac.setText("Eliminar paciente");
        itemElimPac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemElimPacActionPerformed(evt);
            }
        });
        menuPacientes.add(itemElimPac);

        menuBar.add(menuPacientes);

        menuCitas.setText("Citas");

        itemNuevaCit.setText("Nueva cita...");
        itemNuevaCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemNuevaCitActionPerformed(evt);
            }
        });
        menuCitas.add(itemNuevaCit);

        itemModCit.setText("Modificar cita...");
        itemModCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemModCitActionPerformed(evt);
            }
        });
        menuCitas.add(itemModCit);

        itemElimCit.setText("Eliminar cita");
        itemElimCit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemElimCitActionPerformed(evt);
            }
        });
        menuCitas.add(itemElimCit);

        menuBar.add(menuCitas);

        menuHerramientas.setText("Herramientas");

        itemBuscarReemplazar.setText("Buscar y reemplazar en notas...");
        itemBuscarReemplazar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemBuscarReemplazarActionPerformed(evt);
            }
        });
        menuHerramientas.add(itemBuscarReemplazar);
        menuHerramientas.add(separadorHerramientas);

        chkAuto.setText("Respaldo automático");
        chkAuto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkAutoActionPerformed(evt);
            }
        });
        menuHerramientas.add(chkAuto);

        chkPausa.setText("Pausar respaldo automático");
        chkPausa.setEnabled(false);
        chkPausa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkPausaActionPerformed(evt);
            }
        });
        menuHerramientas.add(chkPausa);

        menuBar.add(menuHerramientas);

        menuAyuda.setText("Ayuda");

        itemAcerca.setText("Acerca de...");
        itemAcerca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                itemAcercaActionPerformed(evt);
            }
        });
        menuAyuda.add(itemAcerca);

        menuBar.add(menuAyuda);

        setJMenuBar(menuBar);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void formWindowClosing(java.awt.event.WindowEvent evt) {//GEN-FIRST:event_formWindowClosing
        salir();
    }//GEN-LAST:event_formWindowClosing

    private void itemCrearCarpetaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemCrearCarpetaActionPerformed
        crearCarpeta();
    }//GEN-LAST:event_itemCrearCarpetaActionPerformed

    private void itemCopiarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemCopiarArchivoActionPerformed
        copiarArchivo();
    }//GEN-LAST:event_itemCopiarArchivoActionPerformed

    private void itemMoverArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemMoverArchivoActionPerformed
        moverArchivo();
    }//GEN-LAST:event_itemMoverArchivoActionPerformed

    private void itemEliminarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemEliminarArchivoActionPerformed
        eliminarArchivo();
    }//GEN-LAST:event_itemEliminarArchivoActionPerformed

    private void itemExportarReporteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemExportarReporteActionPerformed
        exportarReporte();
    }//GEN-LAST:event_itemExportarReporteActionPerformed

    private void itemExportarCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemExportarCsvActionPerformed
        exportarCsv();
    }//GEN-LAST:event_itemExportarCsvActionPerformed

    private void itemImportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemImportarActionPerformed
        importarPacientes();
    }//GEN-LAST:event_itemImportarActionPerformed

    private void itemRespaldarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemRespaldarActionPerformed
        respaldar();
    }//GEN-LAST:event_itemRespaldarActionPerformed

    private void itemRestaurarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemRestaurarActionPerformed
        restaurar();
    }//GEN-LAST:event_itemRestaurarActionPerformed

    private void itemSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemSalirActionPerformed
        salir();
    }//GEN-LAST:event_itemSalirActionPerformed

    private void itemNuevoPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemNuevoPacActionPerformed
        nuevoPaciente();
    }//GEN-LAST:event_itemNuevoPacActionPerformed

    private void itemModPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemModPacActionPerformed
        modificarPaciente();
    }//GEN-LAST:event_itemModPacActionPerformed

    private void itemElimPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemElimPacActionPerformed
        eliminarPaciente();
    }//GEN-LAST:event_itemElimPacActionPerformed

    private void itemNuevaCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemNuevaCitActionPerformed
        nuevaCita();
    }//GEN-LAST:event_itemNuevaCitActionPerformed

    private void itemModCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemModCitActionPerformed
        modificarCita();
    }//GEN-LAST:event_itemModCitActionPerformed

    private void itemElimCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemElimCitActionPerformed
        eliminarCita();
    }//GEN-LAST:event_itemElimCitActionPerformed

    private void itemBuscarReemplazarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemBuscarReemplazarActionPerformed
        buscarReemplazar();
    }//GEN-LAST:event_itemBuscarReemplazarActionPerformed

    private void chkAutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkAutoActionPerformed
        alternarAutoRespaldo(chkAuto.isSelected());
    }//GEN-LAST:event_chkAutoActionPerformed

    private void chkPausaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkPausaActionPerformed
        if (autoRespaldo != null) {
            if (chkPausa.isSelected()) {
                autoRespaldo.pausar();
                mostrarEstado("Respaldo automático en pausa.");
            } else {
                autoRespaldo.reanudar();
                mostrarEstado("Respaldo automático reanudado.");
            }
        }
    }//GEN-LAST:event_chkPausaActionPerformed

    private void itemAcercaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_itemAcercaActionPerformed
        UiUtil.exito(this,
                "Consultorio Dental bien pro\nProyecto Final -Sentimientos Programacionales III\n" + AUTORES);
    }//GEN-LAST:event_itemAcercaActionPerformed

    private void cmbCampoPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCampoPacActionPerformed
        refrescarTablas();
    }//GEN-LAST:event_cmbCampoPacActionPerformed

    private void cmbCampoCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbCampoCitActionPerformed
        refrescarTablas();
    }//GEN-LAST:event_cmbCampoCitActionPerformed

    private void btnNuevoPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoPacActionPerformed
        nuevoPaciente();
    }//GEN-LAST:event_btnNuevoPacActionPerformed

    private void btnModPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModPacActionPerformed
        modificarPaciente();
    }//GEN-LAST:event_btnModPacActionPerformed

    private void btnElimPacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnElimPacActionPerformed
        eliminarPaciente();
    }//GEN-LAST:event_btnElimPacActionPerformed

    private void btnNuevaCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaCitActionPerformed
        nuevaCita();
    }//GEN-LAST:event_btnNuevaCitActionPerformed

    private void btnModCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModCitActionPerformed
        modificarCita();
    }//GEN-LAST:event_btnModCitActionPerformed

    private void btnElimCitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnElimCitActionPerformed
        eliminarCita();
    }//GEN-LAST:event_btnElimCitActionPerformed

    private void btnCancelarImportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarImportActionPerformed
        if (importador != null) {
            importador.cancelar();
        }
    }//GEN-LAST:event_btnCancelarImportActionPerformed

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
                UiUtil.mostrarTexto(VentanaPrincipal1.this, "Resultado de la importación",
                        sb.toString(), rechazados == 0 ? JOptionPane.INFORMATION_MESSAGE
                                : JOptionPane.WARNING_MESSAGE);
            }

            @Override
            public void fallo(String mensaje) {
                terminarImportacion();
                refrescarTablas();
                UiUtil.error(VentanaPrincipal1.this, mensaje);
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JProgressBar barra;
    private javax.swing.JButton btnCancelarImport;
    private javax.swing.JButton btnElimCit;
    private javax.swing.JButton btnElimPac;
    private javax.swing.JButton btnModCit;
    private javax.swing.JButton btnModPac;
    private javax.swing.JButton btnNuevaCit;
    private javax.swing.JButton btnNuevoPac;
    private javax.swing.JCheckBoxMenuItem chkAuto;
    private javax.swing.JCheckBoxMenuItem chkPausa;
    private javax.swing.JComboBox<String> cmbCampoCit;
    private javax.swing.JComboBox<String> cmbCampoPac;
    private javax.swing.JMenuItem itemAcerca;
    private javax.swing.JMenuItem itemBuscarReemplazar;
    private javax.swing.JMenuItem itemCopiarArchivo;
    private javax.swing.JMenuItem itemCrearCarpeta;
    private javax.swing.JMenuItem itemElimCit;
    private javax.swing.JMenuItem itemElimPac;
    private javax.swing.JMenuItem itemEliminarArchivo;
    private javax.swing.JMenuItem itemExportarCsv;
    private javax.swing.JMenuItem itemExportarReporte;
    private javax.swing.JMenuItem itemImportar;
    private javax.swing.JMenuItem itemModCit;
    private javax.swing.JMenuItem itemModPac;
    private javax.swing.JMenuItem itemMoverArchivo;
    private javax.swing.JMenuItem itemNuevaCit;
    private javax.swing.JMenuItem itemNuevoPac;
    private javax.swing.JMenuItem itemRespaldar;
    private javax.swing.JMenuItem itemRestaurar;
    private javax.swing.JMenuItem itemSalir;
    private javax.swing.JLabel lblBuscarCit;
    private javax.swing.JLabel lblBuscarPac;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblProxima;
    private javax.swing.JLabel lblReloj;
    private javax.swing.JMenu menuAdmin;
    private javax.swing.JMenu menuArchivo;
    private javax.swing.JMenu menuAyuda;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenu menuCitas;
    private javax.swing.JMenu menuHerramientas;
    private javax.swing.JMenu menuPacientes;
    private javax.swing.JPanel panelCitas;
    private javax.swing.JPanel panelEstado;
    private javax.swing.JPanel panelPacientes;
    private javax.swing.JScrollPane scrollCitas;
    private javax.swing.JScrollPane scrollPacientes;
    private javax.swing.JPopupMenu.Separator separadorArchivo1;
    private javax.swing.JPopupMenu.Separator separadorArchivo2;
    private javax.swing.JPopupMenu.Separator separadorArchivo3;
    private javax.swing.JPopupMenu.Separator separadorHerramientas;
    private javax.swing.JTable tablaCitas;
    private javax.swing.JTable tablaPacientes;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTextField txtBuscarCit;
    private javax.swing.JTextField txtBuscarPac;
    // End of variables declaration//GEN-END:variables
}
