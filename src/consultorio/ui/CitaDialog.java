package consultorio.ui;

import consultorio.modelo.Cita;
import consultorio.modelo.Paciente;
import consultorio.validacion.DatoInvalidoException;
import consultorio.validacion.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;


public class CitaDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Paciente> cmbPaciente;
    private final JTextField txtFecha = new JTextField(20);
    private final JTextField txtHora = new JTextField(20);
    private final JComboBox<String> cmbTratamiento = new JComboBox<>(Cita.TRATAMIENTOS);
    private final JRadioButton[] opcionesEstado = new JRadioButton[Cita.ESTADOS.length];
    private final JTextArea txtNotas = new JTextArea(3, 20);
    private final Cita original;
    private Cita resultado;

 
    public CitaDialog(Frame owner, List<Paciente> pacientes, Cita original) {
        super(owner, original == null ? "Nueva cita" : "Modificar cita", true);
        this.original = original;
        cmbPaciente = new JComboBox<>(pacientes.toArray(new Paciente[0]));
        txtNotas.setLineWrap(true);
        txtNotas.setWrapStyleWord(true);

        JPanel estado = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        ButtonGroup grupo = new ButtonGroup();
        for (int i = 0; i < Cita.ESTADOS.length; i++) {
            opcionesEstado[i] = new JRadioButton(Cita.ESTADOS[i], i == 0);
            grupo.add(opcionesEstado[i]);
            estado.add(opcionesEstado[i]);
        }

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 4, 10));
        UiUtil.agregarFila(form, 0, "Paciente:", cmbPaciente);
        UiUtil.agregarFila(form, 1, "Fecha (dd/MM/aaaa):", txtFecha);
        UiUtil.agregarFila(form, 2, "Hora (HH:mm):", txtHora);
        UiUtil.agregarFila(form, 3, "Tratamiento:", cmbTratamiento);
        UiUtil.agregarFila(form, 4, "Estado:", estado);
        UiUtil.agregarFila(form, 5, "Notas:", new JScrollPane(txtNotas));

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(btnGuardar);
        botones.add(btnCancelar);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnGuardar);

        if (original == null) {
            txtFecha.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        } else {
            for (Paciente p : pacientes) {
                if (p.getId() == original.getIdPaciente()) {
                    cmbPaciente.setSelectedItem(p);
                }
            }
            txtFecha.setText(original.getFecha());
            txtHora.setText(original.getHora());
            cmbTratamiento.setSelectedItem(original.getTratamiento());
            for (JRadioButton rb : opcionesEstado) {
                rb.setSelected(rb.getText().equals(original.getEstado()));
            }
            txtNotas.setText(original.getNotas());
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private String estadoElegido() {
        for (JRadioButton rb : opcionesEstado) {
            if (rb.isSelected()) {
                return rb.getText();
            }
        }
        return Cita.PENDIENTE;
    }

    private void guardar() {
        try {
            Paciente p = (Paciente) cmbPaciente.getSelectedItem();
            if (p == null) {
                throw new DatoInvalidoException("Paciente", "elige un paciente.");
            }
            Cita c = new Cita(p.getId(),
                    Validador.fechaCita(txtFecha.getText()),
                    Validador.hora(txtHora.getText()),
                    (String) cmbTratamiento.getSelectedItem(),
                    Validador.estado(estadoElegido()),
                    Validador.notas(txtNotas.getText(), Cita.LON_NOTAS));
            if (original != null) {
                c.setId(original.getId());
            }
            resultado = c;
            dispose();
        } catch (DatoInvalidoException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    public Cita getResultado() {
        return resultado;
    }
}
