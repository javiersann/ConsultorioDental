package consultorio.ui;

import consultorio.modelo.Paciente;
import consultorio.validacion.DatoInvalidoException;
import consultorio.validacion.Validador;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;


public class PacienteDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JTextField txtNombre = new JTextField(26);
    private final JTextField txtCurp = new JTextField(26);
    private final JTextField txtTelefono = new JTextField(26);
    private final JTextField txtCorreo = new JTextField(26);
    private final JTextField txtFecha = new JTextField(26);
    private final JTextArea txtNotas = new JTextArea(3, 26);
    private final JLabel lblContador = new JLabel("0/" + Paciente.LON_NOTAS);
    private final Paciente original;
    private Paciente resultado;

 
    public PacienteDialog(Frame owner, Paciente original) {
        super(owner, original == null ? "Nuevo paciente" : "Modificar paciente", true);
        this.original = original;
        txtNotas.setLineWrap(true);
        txtNotas.setWrapStyleWord(true);

        JPanel form = new JPanel(new java.awt.GridBagLayout());
        form.setBorder(new EmptyBorder(10, 10, 4, 10));
        UiUtil.agregarFila(form, 0, "Nombre completo:", txtNombre);
        UiUtil.agregarFila(form, 1, "CURP:", txtCurp);
        UiUtil.agregarFila(form, 2, "Teléfono (10 dígitos):", txtTelefono);
        UiUtil.agregarFila(form, 3, "Correo:", txtCorreo);
        UiUtil.agregarFila(form, 4, "Nacimiento (dd/MM/aaaa):", txtFecha);
        UiUtil.agregarFila(form, 5, "Notas clínicas:", new JScrollPane(txtNotas));
        UiUtil.agregarFila(form, 6, "", lblContador);

        
        txtNotas.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarContador();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarContador();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarContador();
            }
        });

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

        if (original != null) {
            txtNombre.setText(original.getNombre());
            txtCurp.setText(original.getCurp());
            txtTelefono.setText(original.getTelefono());
            txtCorreo.setText(original.getCorreo());
            txtFecha.setText(original.getFechaNacimiento());
            txtNotas.setText(original.getNotas());
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private void actualizarContador() {
        lblContador.setText(txtNotas.getText().length() + "/" + Paciente.LON_NOTAS);
    }

    private void guardar() {
        try {
            Paciente p = new Paciente(
                    Validador.nombre(txtNombre.getText()),
                    Validador.curp(txtCurp.getText()),
                    Validador.telefono(txtTelefono.getText()),
                    Validador.correo(txtCorreo.getText()),
                    Validador.fechaNacimiento(txtFecha.getText()),
                    Validador.notas(txtNotas.getText(), Paciente.LON_NOTAS));
            if (original != null) {
                p.setId(original.getId());
            }
            resultado = p;
            dispose();
        } catch (DatoInvalidoException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    public Paciente getResultado() {
        return resultado;
    }
    
    //AKZELINI
}
