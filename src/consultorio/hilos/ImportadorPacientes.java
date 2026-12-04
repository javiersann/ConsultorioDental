package consultorio.hilos;

import consultorio.modelo.Paciente;
import consultorio.persistencia.ArchivoPacientes;
import consultorio.validacion.DatoInvalidoException;
import consultorio.validacion.Validador;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;


public class ImportadorPacientes implements Runnable {

 
    private static final int RETARDO_MS = 40;

    
    public interface Listener {

         
        void progreso(int porcentaje, String mensaje);

 
        void terminado(int importados, int rechazados, List<String> errores);


        void fallo(String mensaje);
    }

    private final File origen;
    private final ArchivoPacientes pacientes;
    private final Listener listener;
    private volatile boolean cancelado = false;


    public ImportadorPacientes(File origen, ArchivoPacientes pacientes, Listener listener) {
        this.origen = origen;
        this.pacientes = pacientes;
        this.listener = listener;
    }

    public void cancelar() {
        cancelado = true;
    }

    @Override
    public void run() {
        List<String> lineas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(origen))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() -> listener.fallo("No se pudo leer el archivo: " + e.getMessage()));
            return;
        }

        int importados = 0;
        List<String> errores = new ArrayList<>();
        for (int i = 0; i < lineas.size() && !cancelado; i++) {
            String linea = lineas.get(i).trim();
            boolean encabezado = i == 0 && linea.toLowerCase().startsWith("nombre");
            if (!linea.isEmpty() && !encabezado) {
                String error = null;
                String[] c = linea.split("\\s*,\\s*", -1);
                if (c.length != 6) {
                    error = "se esperaban 6 columnas y hay " + c.length + ".";
                } else {
                    try {
                        Paciente p = new Paciente(Validador.nombre(c[0]), Validador.curp(c[1]),
                                Validador.telefono(c[2]), Validador.correo(c[3]),
                                Validador.fechaNacimiento(c[4]),
                                Validador.notas(c[5], Paciente.LON_NOTAS));
                        if (pacientes.guardar(p)) {
                            importados++;
                        } else {
                            error = "la CURP " + p.getCurp() + " ya está registrada.";
                        }
                    } catch (DatoInvalidoException e) {
                        error = e.getMessage();
                    } catch (IOException e) {
                        final String mensaje = "Error al guardar: " + e.getMessage();
                        SwingUtilities.invokeLater(() -> listener.fallo(mensaje));
                        return;
                    }
                }
                if (error != null) {
                    errores.add("Línea " + (i + 1) + ": " + error);
                }
            }
            final int porcentaje = (i + 1) * 100 / lineas.size();
            final String mensaje = "Importando línea " + (i + 1) + " de " + lineas.size() + "...";
            SwingUtilities.invokeLater(() -> listener.progreso(porcentaje, mensaje));
            try {
                Thread.sleep(RETARDO_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                cancelado = true;
            }
        }
        final int total = importados;
        final int rechazados = errores.size();
        SwingUtilities.invokeLater(() -> listener.terminado(total, rechazados, errores));
    }
    
    
}
