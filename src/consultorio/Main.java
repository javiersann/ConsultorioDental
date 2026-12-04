package consultorio;

import consultorio.persistencia.ArchivoCitas;
import consultorio.persistencia.ArchivoPacientes;
import consultorio.persistencia.ServicioArchivos;
import consultorio.ui.VentanaPrincipal;
import java.io.File;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;


public final class Main {

    private Main() {
    }

    /**
     * Inicia la aplicación.
     *
     * @param args argumentos de línea de comandos (no se usan)
     * 
     * AKZELINI
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ex) {
               
            }
            try {
                File datos = new File("datos");
                new ServicioArchivos().asegurarCarpetas(datos, new File("reportes"),
                        new File("respaldos"));
                ArchivoPacientes pacientes = new ArchivoPacientes(new File(datos, "pacientes.dat"));
                ArchivoCitas citas = new ArchivoCitas(new File(datos, "citas.dat"));
                new VentanaPrincipal(pacientes, citas).setVisible(true);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "No se pudieron abrir los archivos de datos: "
                        + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}

  /**

- Akzel Omar Perez Castro
- Fabiola Alejandra Elguezabal Valencia
- Jesús Javier Fernández Sánchez
- Aaron Alejandor Lopez Cervantes

Profesor: Jorge Alberto Norzagaray Mora
* */
