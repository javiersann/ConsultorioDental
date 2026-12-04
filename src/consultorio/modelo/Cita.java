package consultorio.modelo;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Modelo que representa una cita dental agendada dentro del sistema del consultorio.
 * 
 * <p>Implementa la interfaz {@link Registro} para estandarizar su persistencia en
 * archivos de acceso aleatorio ({@code RandomAccessFile}) mediante registros de longitud fija.
 * Para garantizar un tamaño constante en bytes en disco, define constantes de longitud
 * máxima ({@code LON_*}) para cada atributo de texto.</p>
 * 
 * <p>Además, encapsula los estados válidos del ciclo de vida de una cita
 * ({@link #PENDIENTE}, {@link #REALIZADA} y {@link #CANCELADA}) y permite gestionar
 * su fecha, hora, tratamiento, notas clínicas y costo.</p>
 * 
 * @author Javier
 * 
 * AKZELINI
 */

public class Cita implements Registro {

  
    public static final int LON_FECHA = 10;
 
    public static final int LON_HORA = 5;
 
    public static final int LON_TRATAMIENTO = 20;
  
    public static final int LON_ESTADO = 12;

    public static final int LON_NOTAS = 60;

 
    public static final String PENDIENTE = "Pendiente";

    public static final String REALIZADA = "Realizada";

    public static final String CANCELADA = "Cancelada";

 
    public static final String[] ESTADOS = {PENDIENTE, REALIZADA, CANCELADA};

    public static final String[] TRATAMIENTOS = {"Limpieza", "Revisión", "Resina",
        "Extracción", "Endodoncia", "Ortodoncia", "Blanqueamiento", "Otro"};

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private boolean activo = true;
    private int idPaciente;
    private String fecha = "";
    private String hora = "";
    private String tratamiento = "";
    private String estado = PENDIENTE;
    private String notas = "";

    public Cita() {
    }

    public Cita(int idPaciente, String fecha, String hora, String tratamiento,
            String estado, String notas) {
        this.idPaciente = idPaciente;
        this.fecha = fecha;
        this.hora = hora;
        this.tratamiento = tratamiento;
        this.estado = estado;
        this.notas = notas;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    @Override
    public boolean isActivo() {
        return activo;
    }

    @Override
    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public int getIdPaciente() {
        return idPaciente;
    }

    public void setIdPaciente(int idPaciente) {
        this.idPaciente = idPaciente;
    }
    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }


    public void setHora(String hora) {
        this.hora = hora;
    }

    
    public String getTratamiento() {
        return tratamiento;
    }


    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNotas() {
        return notas;
    }

 
    public void setNotas(String notas) {
        this.notas = notas;
    }

   
    public LocalDateTime getFechaHora() {
        try {
            return LocalDateTime.parse(fecha + " " + hora, FORMATO);
        } catch (DateTimeException e) {
            return LocalDateTime.MIN;
        }
    }
}
