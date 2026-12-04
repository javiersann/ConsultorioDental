package consultorio.ui;

import consultorio.modelo.Cita;
import consultorio.modelo.Paciente;
import consultorio.persistencia.ArchivoCitas;
import consultorio.persistencia.ArchivoPacientes;
import consultorio.validacion.BuscadorRegex;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.io.IOException;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public class BuscarReemplazarDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    
    private static final class Ejemplo {

        private final String etiqueta;
        private final String patron;
        private final String reemplazo;

        Ejemplo(String etiqueta, String patron, String reemplazo) {
            this.etiqueta = etiqueta;
            this.patron = patron;
            this.reemplazo = reemplazo;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final ArchivoPacientes pacientes;
    private final ArchivoCitas citas;
    private final Runnable alCambiar;
    private final JTextField txtPatron = new JTextField(30);
    private final JTextField txtReemplazo = new JTextField(30);
    private final JCheckBox chkIgnorar = new JCheckBox("Ignorar mayúsculas y minúsculas", true);
    private final JRadioButton rbPacientes = new JRadioButton("Notas de pacientes", true);
    private final JRadioButton rbCitas = new JRadioButton("Notas de citas");
    private final JComboBox<Ejemplo> cmbEjemplos = new JComboBox<>(new Ejemplo[]{
        new Ejemplo("Elige un ejemplo...", "", ""),
        new Ejemplo("Palabras repetidas (grupo + referencia \\1)", "\\b(\\p{L}+)\\s+\\1\\b", "$1"),
        new Ejemplo("Espacios dobles", "\\s{2,}", " "),
        new Ejemplo("Teléfonos de 10 dígitos", "\\b\\d{10}\\b", "[teléfono]"),
        new Ejemplo("Fechas dd/mm/aaaa a aaaa-mm-dd", "(\\d{2})/(\\d{2})/(\\d{4})", "$3-$2-$1")
    });
    private final JTextArea txtResultados = new JTextArea(12, 50);


    public BuscarReemplazarDialog(Frame owner, ArchivoPacientes pacientes, ArchivoCitas citas,
            Runnable alCambiar) {
        super(owner, "Buscar y reemplazar (expresiones regulares)", true);
        this.pacientes = pacientes;
        this.citas = citas;
        this.alCambiar = alCambiar;

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbPacientes);
        grupo.add(rbCitas);
        JPanel donde = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        donde.add(rbPacientes);
        donde.add(rbCitas);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(8, 8, 4, 8));
        UiUtil.agregarFila(form, 0, "Ejemplos:", cmbEjemplos);
        UiUtil.agregarFila(form, 1, "Buscar (regex):", txtPatron);
        UiUtil.agregarFila(form, 2, "Reemplazar por:", txtReemplazo);
        UiUtil.agregarFila(form, 3, "Buscar en:", donde);
        UiUtil.agregarFila(form, 4, "", chkIgnorar);

        cmbEjemplos.addActionListener(e -> {
            Ejemplo ej = (Ejemplo) cmbEjemplos.getSelectedItem();
            if (ej != null && !ej.patron.isEmpty()) {
                txtPatron.setText(ej.patron);
                txtReemplazo.setText(ej.reemplazo);
            }
        });

        txtResultados.setEditable(false);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnReemplazar = new JButton("Reemplazar todo");
        JButton btnCerrar = new JButton("Cerrar");
        btnBuscar.addActionListener(e -> buscar());
        btnReemplazar.addActionListener(e -> reemplazar());
        btnCerrar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnBuscar);
        botones.add(btnReemplazar);
        botones.add(btnCerrar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(new EmptyBorder(0, 8, 0, 8));
        centro.add(new JScrollPane(txtResultados), BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private Pattern compilarPatron() {
        if (txtPatron.getText().isEmpty()) {
            UiUtil.error(this, "Escribe la expresión regular que quieres buscar.");
            return null;
        }
        try {
            return BuscadorRegex.compilar(txtPatron.getText(), chkIgnorar.isSelected());
        } catch (PatternSyntaxException ex) {
            UiUtil.error(this, "Expresión regular inválida: " + ex.getDescription());
            return null;
        }
    }

    private void buscar() {
        Pattern patron = compilarPatron();
        if (patron == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        int total = 0;
        try {
            if (rbPacientes.isSelected()) {
                for (Paciente p : pacientes.listar()) {
                    total += agregarCoincidencias(sb, "Paciente #" + p.getId() + " " + p.getNombre(),
                            p.getNotas(), patron);
                }
            } else {
                for (Cita c : citas.listar()) {
                    total += agregarCoincidencias(sb, "Cita #" + c.getId() + " (" + c.getFecha()
                            + " " + c.getHora() + ")", c.getNotas(), patron);
                }
            }
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudieron leer los datos: " + ex.getMessage());
            return;
        }
        sb.insert(0, total + " coincidencia(s) encontrada(s).\n\n");
        txtResultados.setText(sb.toString());
        txtResultados.setCaretPosition(0);
    }

    private int agregarCoincidencias(StringBuilder sb, String titulo, String texto, Pattern patron) {
        List<MatchResult> resultados = BuscadorRegex.buscar(texto, patron);
        for (MatchResult m : resultados) {
            sb.append(titulo).append(": \"").append(m.group()).append("\" (posición ")
                    .append(m.start()).append("-").append(m.end()).append(")\n");
        }
        return resultados.size();
    }

    private void reemplazar() {
        Pattern patron = compilarPatron();
        if (patron == null
                || !UiUtil.confirmar(this, "¿Reemplazar en todas las notas que coincidan? Esta acción modifica los datos.")) {
            return;
        }
        String reemplazo = txtReemplazo.getText();
        int cambiados = 0;
        int omitidos = 0;
        try {
            if (rbPacientes.isSelected()) {
                for (Paciente p : pacientes.listar()) {
                    String nuevo = BuscadorRegex.reemplazar(p.getNotas(), patron, reemplazo);
                    if (!nuevo.equals(p.getNotas())) {
                        if (nuevo.length() > Paciente.LON_NOTAS) {
                            omitidos++;
                        } else {
                            p.setNotas(nuevo);
                            pacientes.modificar(p);
                            cambiados++;
                        }
                    }
                }
            } else {
                for (Cita c : citas.listar()) {
                    String nuevo = BuscadorRegex.reemplazar(c.getNotas(), patron, reemplazo);
                    if (!nuevo.equals(c.getNotas())) {
                        if (nuevo.length() > Cita.LON_NOTAS) {
                            omitidos++;
                        } else {
                            c.setNotas(nuevo);
                            citas.modificar(c);
                            cambiados++;
                        }
                    }
                }
            }
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudieron guardar los cambios: " + ex.getMessage());
            return;
        } catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
            UiUtil.error(this, "El texto de reemplazo no es válido: " + ex.getMessage());
            return;
        }
        alCambiar.run();
        String mensaje = cambiados + " nota(s) modificada(s).";
        if (omitidos > 0) {
            mensaje += "\n" + omitidos + " nota(s) se omitieron porque el resultado excedía el límite de caracteres.";
        }
        UiUtil.exito(this, mensaje);
        txtResultados.setText(mensaje);
    }
}
