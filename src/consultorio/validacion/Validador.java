package consultorio.validacion;

import consultorio.modelo.Cita;
import consultorio.modelo.Paciente;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public final class Validador {

    private static final Pattern NOMBRE = Pattern.compile("^\\p{L}+(?: \\p{L}+)*$");
    private static final Pattern CURP =
            Pattern.compile("^[A-Z]{4}\\d{6}[HM][A-Z]{2}[B-DF-HJ-NP-TV-Z]{3}[A-Z\\d]\\d$");
    private static final Pattern TELEFONO = Pattern.compile("^\\d{10}$");
    private static final Pattern CORREO = Pattern.compile("^[\\w.+-]+@[\\w-]+(?:\\.[\\w-]+)+$");
    private static final Pattern FECHA = Pattern.compile("^(\\d{2})/(\\d{2})/(\\d{4})$");
    private static final Pattern HORA = Pattern.compile("^([01]\\d|2[0-3]):([0-5]\\d)$");

    private Validador() {
    }

   
    public static String nombre(String valor) throws DatoInvalidoException {
        String limpio = valor.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            throw new DatoInvalidoException("Nombre", "es obligatorio.");
        }
        if (limpio.length() > Paciente.LON_NOMBRE) {
            throw new DatoInvalidoException("Nombre", "máximo " + Paciente.LON_NOMBRE + " caracteres.");
        }
        if (!NOMBRE.matcher(limpio).matches()) {
            throw new DatoInvalidoException("Nombre", "solo puede llevar letras y espacios.");
        }
        return limpio;
    }

  
    public static String curp(String valor) throws DatoInvalidoException {
        String limpio = valor.trim().toUpperCase();
        if (!CURP.matcher(limpio).matches()) {
            throw new DatoInvalidoException("CURP",
                    "debe tener 18 caracteres con el formato oficial (ej. GAPJ900512HSRRLN09).");
        }
        return limpio;
    }

  
    public static String telefono(String valor) throws DatoInvalidoException {
        String limpio = valor.replaceAll("[\\s-]", "");
        if (!TELEFONO.matcher(limpio).matches()) {
            throw new DatoInvalidoException("Teléfono", "deben ser 10 dígitos (ej. 622 123 4567).");
        }
        return limpio;
    }


    public static String correo(String valor) throws DatoInvalidoException {
        String limpio = valor.trim();
        if (limpio.length() > Paciente.LON_CORREO || !CORREO.matcher(limpio).matches()) {
            throw new DatoInvalidoException("Correo",
                    "formato inválido (ej. nombre@correo.com, máximo " + Paciente.LON_CORREO + " caracteres).");
        }
        return limpio;
    }

 
    public static String fechaNacimiento(String valor) throws DatoInvalidoException {
        String limpio = valor.trim();
        LocalDate fecha = convertirFecha("Fecha de nacimiento", limpio);
        if (fecha.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("Fecha de nacimiento", "no puede ser futura.");
        }
        return limpio;
    }

   
    public static String fechaCita(String valor) throws DatoInvalidoException {
        String limpio = valor.trim();
        convertirFecha("Fecha", limpio);
        return limpio;
    }


    public static String hora(String valor) throws DatoInvalidoException {
        String limpio = valor.trim();
        Matcher m = HORA.matcher(limpio);
        if (!m.matches()) {
            throw new DatoInvalidoException("Hora", "usa formato de 24 horas HH:mm (ej. 09:30).");
        }
        return limpio;
    }

 
    public static String notas(String valor, int maximo) throws DatoInvalidoException {
        String limpio = valor.trim().replaceAll("\\s*[\\r\\n]+\\s*", " ");
        if (limpio.length() > maximo) {
            throw new DatoInvalidoException("Notas", "máximo " + maximo + " caracteres (tiene "
                    + limpio.length() + ").");
        }
        return limpio;
    }

    private static LocalDate convertirFecha(String campo, String texto) throws DatoInvalidoException {
        Matcher m = FECHA.matcher(texto);
        if (!m.matches()) {
            throw new DatoInvalidoException(campo, "usa el formato dd/MM/aaaa (ej. 25/12/1990).");
        }
        try {
            return LocalDate.of(Integer.parseInt(m.group(3)), Integer.parseInt(m.group(2)),
                    Integer.parseInt(m.group(1)));
        } catch (DateTimeException e) {
            throw new DatoInvalidoException(campo, "esa fecha no existe en el calendario.");
        }
    }

    public static String estado(String valor) throws DatoInvalidoException {
        for (String e : Cita.ESTADOS) {
            if (e.equals(valor)) {
                return valor;
            }
        }
        throw new DatoInvalidoException("Estado", "elige Pendiente, Realizada o Cancelada.");
    }
}
