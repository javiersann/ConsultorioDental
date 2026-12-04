package consultorio.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;


public final class UiUtil {

    private UiUtil() {
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void exito(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Listo", JOptionPane.INFORMATION_MESSAGE);
    }

   
    public static void aviso(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Aviso", JOptionPane.WARNING_MESSAGE);
    }

    public static boolean confirmar(Component padre, String mensaje) {
        return JOptionPane.showConfirmDialog(padre, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }


    public static void mostrarTexto(Component padre, String titulo, String texto, int tipo) {
        JTextArea area = new JTextArea(texto, 12, 50);
        area.setEditable(false);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(520, 240));
        JOptionPane.showMessageDialog(padre, scroll, titulo, tipo);
    }


    public static void agregarFila(JPanel panel, int fila, String etiqueta, JComponent campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = fila;
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.NORTHWEST;
        c.gridx = 0;
        panel.add(new JLabel(etiqueta), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, c);
    }


    public static File elegirArchivoGuardar(Component padre, File carpeta, String sugerido,
            String descripcion, String extension) {
        JFileChooser fc = new JFileChooser(carpeta);
        fc.setSelectedFile(new File(carpeta, sugerido));
        if (extension != null) {
            fc.setFileFilter(new FileNameExtensionFilter(descripcion, extension));
        }
        if (fc.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        if (extension != null && !f.getName().toLowerCase().endsWith("." + extension)) {
            f = new File(f.getParentFile(), f.getName() + "." + extension);
        }
        if (f.exists() && !confirmar(padre, "El archivo " + f.getName() + " ya existe. ¿Reemplazarlo?")) {
            return null;
        }
        return f;
    }


    public static File elegirArchivoAbrir(Component padre, File carpeta, String descripcion,
            String... extensiones) {
        JFileChooser fc = new JFileChooser(carpeta);
        if (extensiones.length > 0) {
            fc.setFileFilter(new FileNameExtensionFilter(descripcion, extensiones));
        }
        if (fc.showOpenDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return fc.getSelectedFile();
    }
}
