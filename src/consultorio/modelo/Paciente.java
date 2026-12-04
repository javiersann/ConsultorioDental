package consultorio.modelo;

/**
 * Modelo que representa un paciente registrado dentro del sistema del consultorio dental.
 * 
 * <p>Implementa la interfaz {@link Registro} para estandarizar su persistencia en
 * archivos de acceso aleatorio ({@code RandomAccessFile}) mediante registros de longitud fija,
 * utilizando constantes de tamaño máximo para cada campo de texto.</p>
 * 
 * <p>Encapsula los datos personales y de contacto del paciente (nombre, CURP, teléfono,
 * correo electrónico, fecha de nacimiento y notas clínicas), además de su identificador único
 * y estado de actividad para el manejo de bajas lógicas.</p>
 * 
 * @author Javier
 */

public class Paciente implements Registro {

    public static final int LON_NOMBRE = 30;
  
    public static final int LON_CURP = 18;
   
    public static final int LON_TELEFONO = 10;
  
    public static final int LON_CORREO = 40;

    public static final int LON_FECHA = 10;

    public static final int LON_NOTAS = 60;

    private int id;
    private boolean activo = true;
    private String nombre = "";
    private String curp = "";
    private String telefono = "";
    private String correo = "";
    private String fechaNacimiento = "";
    private String notas = "";

  
    public Paciente() {
    }


   
    public Paciente(String nombre, String curp, String telefono, String correo,
            String fechaNacimiento, String notas) {
        this.nombre = nombre;
        this.curp = curp;
        this.telefono = telefono;
        this.correo = correo;
        this.fechaNacimiento = fechaNacimiento;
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


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

 
    public String getCurp() {
        return curp;
    }

    public void setCurp(String curp) {
        this.curp = curp;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }


    public String getCorreo() {
        return correo;
    }

 
    public void setCorreo(String correo) {
        this.correo = correo;
    }

   
    public String getFechaNacimiento() {
        return fechaNacimiento;
    }

  
    public void setFechaNacimiento(String fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

 
    public String getNotas() {
        return notas;
    }

  
    public void setNotas(String notas) {
        this.notas = notas;
    }

    @Override
    public String toString() {
        return id + " - " + nombre;
    }
}
