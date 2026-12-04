package consultorio.hilos;

import consultorio.persistencia.ArchivoCitas;
import consultorio.persistencia.ArchivoPacientes;
import consultorio.persistencia.ServicioArchivos;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;



public class AutoRespaldo extends Thread {

    private static final int RESPALDOS_A_CONSERVAR = 5;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private final ArchivoPacientes pacientes;
    private final ArchivoCitas citas;
    private final ServicioArchivos servicio;
    private final File carpeta;
    private final int segundos;
    private final Consumer<String> aviso;
    private final Object candado = new Object();
    private boolean pausado = false;


    public AutoRespaldo(ArchivoPacientes pacientes, ArchivoCitas citas, ServicioArchivos servicio,
            File carpeta, int segundos, Consumer<String> aviso) {
        super("AutoRespaldo");
        this.pacientes = pacientes;
        this.citas = citas;
        this.servicio = servicio;
        this.carpeta = carpeta;
        this.segundos = segundos;
        this.aviso = aviso;
    }

   
    public void pausar() {
        synchronized (candado) {
            pausado = true;
        }
    }

  
    public void reanudar() {
        synchronized (candado) {
            pausado = false;
            candado.notifyAll();
        }
    }

   
    public void detener() {
        interrupt();
    }

    @Override
    public void run() {
        try {
            while (!isInterrupted()) {
                esperarSiPausado();
                Thread.sleep(segundos * 1000L);
                esperarSiPausado();
                hacerRespaldo();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        notificar("Respaldo automático detenido.");
    }

    private void esperarSiPausado() throws InterruptedException {
        synchronized (candado) {
            while (pausado) {
                candado.wait();
            }
        }
    }

    private void hacerRespaldo() {
        File destino = new File(carpeta, "auto_" + LocalDateTime.now().format(FORMATO) + ".bak");
        try {
            servicio.respaldar(destino, pacientes, citas);
            servicio.limpiarRespaldosAntiguos(carpeta, RESPALDOS_A_CONSERVAR);
            notificar("Respaldo automático guardado: " + destino.getName());
        } catch (IOException e) {
            notificar("Error en el respaldo automático: " + e.getMessage());
        }
    }

    private void notificar(String mensaje) {
       
        boolean interrumpido = Thread.interrupted();
        SwingUtilities.invokeLater(() -> aviso.accept(mensaje));
        if (interrumpido) {
            Thread.currentThread().interrupt();
        }
    }
}
