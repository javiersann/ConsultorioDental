package consultorio.hilos;

import consultorio.modelo.Cita;
import consultorio.modelo.Paciente;
import consultorio.persistencia.ArchivoCitas;
import consultorio.persistencia.ArchivoPacientes;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;



public class RelojConsultorio implements Runnable {

    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("EEE dd/MM/yyyy HH:mm:ss", new Locale("es", "MX"));

    private final JLabel lblReloj;
    private final JLabel lblProxima;
    private final ArchivoPacientes pacientes;
    private final ArchivoCitas citas;
    private volatile boolean activo = true;

    public RelojConsultorio(JLabel lblReloj, JLabel lblProxima, ArchivoPacientes pacientes,
            ArchivoCitas citas) {
        this.lblReloj = lblReloj;
        this.lblProxima = lblProxima;
        this.pacientes = pacientes;
        this.citas = citas;
    }

    
    public void detener() {
        activo = false;
    }

    @Override
    public void run() {
        int ciclos = 0;
        while (activo && !Thread.currentThread().isInterrupted()) {
            final String hora = LocalDateTime.now().format(FORMATO);
            SwingUtilities.invokeLater(() -> lblReloj.setText(hora));
            if (ciclos % 30 == 0) {
                final String proxima = calcularProxima();
                SwingUtilities.invokeLater(() -> lblProxima.setText(proxima));
            }
            ciclos++;
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    private String calcularProxima() {
        try {
            LocalDate hoy = LocalDate.now();
            LocalTime ahora = LocalTime.now();
            Cita mejor = null;
            for (Cita c : citas.listar()) {
                LocalDateTime fh = c.getFechaHora();
                if (Cita.PENDIENTE.equals(c.getEstado()) && fh.toLocalDate().equals(hoy)
                        && !fh.toLocalTime().isBefore(ahora)
                        && (mejor == null || fh.isBefore(mejor.getFechaHora()))) {
                    mejor = c;
                }
            }
            if (mejor == null) {
                return "Sin citas pendientes hoy";
            }
            Paciente p = pacientes.consultar(mejor.getIdPaciente());
            return "Próxima cita: " + mejor.getHora() + " - "
                    + (p == null ? "paciente #" + mejor.getIdPaciente() : p.getNombre());
        } catch (IOException e) {
            return "No se pudieron leer las citas: " + e.getMessage();
        }
    }
}
