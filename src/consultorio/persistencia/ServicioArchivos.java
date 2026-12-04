package consultorio.persistencia;

import consultorio.modelo.Cita;
import consultorio.modelo.Paciente;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;


public class ServicioArchivos {

    private static final String MAGIA = "DENTAL-BAK-1";
    private static final Pattern NOMBRE_CARPETA = Pattern.compile("[\\w .-]{1,40}");

   
    public ServicioArchivos() {
    }

 
    public void asegurarCarpetas(File... carpetas) throws IOException {
        for (File carpeta : carpetas) {
            Files.createDirectories(carpeta.toPath());
        }
    }

    public void exportarReporte(File destino, List<Paciente> pacientes, List<Cita> citas)
            throws IOException {
        Map<Integer, String> nombres = new HashMap<>();
        for (Paciente p : pacientes) {
            nombres.put(p.getId(), p.getNombre());
        }
        try (BufferedWriter w = new BufferedWriter(new FileWriter(destino))) {
            w.write("REPORTE DEL CONSULTORIO DENTAL");
            w.newLine();
            w.write("Generado: " + LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            w.newLine();
            w.write(linea('=', 90));
            w.newLine();
            w.write("PACIENTES (" + pacientes.size() + ")");
            w.newLine();
            w.write(String.format("%-4s %-30s %-18s %-10s %-10s", "ID", "Nombre", "CURP",
                    "Teléfono", "Nacimiento"));
            w.newLine();
            for (Paciente p : pacientes) {
                w.write(String.format("%-4d %-30s %-18s %-10s %-10s", p.getId(), p.getNombre(),
                        p.getCurp(), p.getTelefono(), p.getFechaNacimiento()));
                w.newLine();
            }
            w.newLine();
            w.write("CITAS (" + citas.size() + ")");
            w.newLine();
            w.write(String.format("%-4s %-30s %-10s %-5s %-16s %-10s", "ID", "Paciente", "Fecha",
                    "Hora", "Tratamiento", "Estado"));
            w.newLine();
            for (Cita c : citas) {
                String nombre = nombres.getOrDefault(c.getIdPaciente(), "(paciente eliminado)");
                w.write(String.format("%-4d %-30s %-10s %-5s %-16s %-10s", c.getId(), nombre,
                        c.getFecha(), c.getHora(), c.getTratamiento(), c.getEstado()));
                w.newLine();
            }
        }
    }

    public void exportarCsv(File destino, List<Paciente> pacientes) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(destino))) {
            w.write("nombre,curp,telefono,correo,fechaNacimiento,notas");
            w.newLine();
            for (Paciente p : pacientes) {
                String notas = p.getNotas().replace(',', ';').replaceAll("[\\r\\n]+", " ");
                w.write(String.join(",", p.getNombre(), p.getCurp(), p.getTelefono(),
                        p.getCorreo(), p.getFechaNacimiento(), notas));
                w.newLine();
            }
        }
    }

    public void respaldar(File destino, ArchivoPacientes pacientes, ArchivoCitas citas)
            throws IOException {
        byte[] datosP = pacientes.leerBytes();
        byte[] datosC = citas.leerBytes();
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(destino)))) {
            out.writeUTF(MAGIA);
            out.writeInt(datosP.length);
            out.write(datosP);
            out.writeInt(datosC.length);
            out.write(datosC);
        }
    }


    public void restaurar(File origen, ArchivoPacientes pacientes, ArchivoCitas citas)
            throws IOException {
        byte[] datosP;
        byte[] datosC;
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(origen)))) {
            if (!MAGIA.equals(in.readUTF())) {
                throw new IOException("El archivo no es un respaldo válido del consultorio.");
            }
            datosP = leerBloque(in, pacientes.getTamanoRegistro());
            datosC = leerBloque(in, citas.getTamanoRegistro());
        } catch (EOFException e) {
            throw new IOException("El archivo no es un respaldo válido o está incompleto.");
        }
        pacientes.reemplazarBytes(datosP);
        citas.reemplazarBytes(datosC);
    }

    private byte[] leerBloque(DataInputStream in, int tamanoRegistro) throws IOException {
        int longitud = in.readInt();
        if (longitud < 0 || longitud > 100_000_000 || longitud % tamanoRegistro != 0) {
            throw new IOException("El respaldo está dañado.");
        }
        byte[] datos = new byte[longitud];
        in.readFully(datos);
        return datos;
    }

    public File crearCarpeta(File padre, String nombre) throws IOException {
        if (!NOMBRE_CARPETA.matcher(nombre).matches()) {
            throw new IllegalArgumentException(
                    "Nombre no válido: usa letras, números, espacio, punto o guion (máximo 40).");
        }
        File nueva = new File(padre, nombre);
        if (nueva.exists()) {
            throw new IOException("Ya existe una carpeta con ese nombre.");
        }
        Files.createDirectory(nueva.toPath());
        return nueva;
    }

    public void copiar(File origen, File destino) throws IOException {
        Files.copy(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    public void mover(File origen, File destino) throws IOException {
        Files.move(origen.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

   
    public void eliminar(File archivo) throws IOException {
        Files.delete(archivo.toPath());
    }

    public int limpiarRespaldosAntiguos(File carpeta, int conservar) throws IOException {
        File[] archivos = carpeta.listFiles((dir, nombre) ->
                nombre.startsWith("auto_") && nombre.endsWith(".bak"));
        if (archivos == null || archivos.length <= conservar) {
            return 0;
        }
        Arrays.sort(archivos); 
        List<File> sobrantes = new ArrayList<>(Arrays.asList(archivos).subList(0, archivos.length - conservar));
        for (File f : sobrantes) {
            Files.deleteIfExists(f.toPath());
        }
        return sobrantes.size();
    }

    private static String linea(char caracter, int longitud) {
        char[] letras = new char[longitud];
        Arrays.fill(letras, caracter);
        return new String(letras);
    }
}
