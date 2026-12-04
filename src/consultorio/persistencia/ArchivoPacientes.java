package consultorio.persistencia;

import consultorio.modelo.Paciente;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;


public class ArchivoPacientes extends ArchivoRegistros<Paciente> {


    public ArchivoPacientes(File archivo) throws IOException {
        super(archivo);
    }


    @Override
    protected int getTamanoCampos() {
        return 2 * (Paciente.LON_NOMBRE + Paciente.LON_CURP + Paciente.LON_TELEFONO
                + Paciente.LON_CORREO + Paciente.LON_FECHA + Paciente.LON_NOTAS);
    }

    @Override
    protected void escribirCampos(RandomAccessFile raf, Paciente p) throws IOException {
        escribirCadena(raf, p.getNombre(), Paciente.LON_NOMBRE);
        escribirCadena(raf, p.getCurp(), Paciente.LON_CURP);
        escribirCadena(raf, p.getTelefono(), Paciente.LON_TELEFONO);
        escribirCadena(raf, p.getCorreo(), Paciente.LON_CORREO);
        escribirCadena(raf, p.getFechaNacimiento(), Paciente.LON_FECHA);
        escribirCadena(raf, p.getNotas(), Paciente.LON_NOTAS);
    }

    @Override
    protected Paciente leerCampos(RandomAccessFile raf) throws IOException {
        Paciente p = new Paciente();
        p.setNombre(leerCadena(raf, Paciente.LON_NOMBRE));
        p.setCurp(leerCadena(raf, Paciente.LON_CURP));
        p.setTelefono(leerCadena(raf, Paciente.LON_TELEFONO));
        p.setCorreo(leerCadena(raf, Paciente.LON_CORREO));
        p.setFechaNacimiento(leerCadena(raf, Paciente.LON_FECHA));
        p.setNotas(leerCadena(raf, Paciente.LON_NOTAS));
        return p;
    }
    public synchronized boolean curpDuplicada(String curp, int excluirId) throws IOException {
        for (Paciente p : listar()) {
            if (p.getId() != excluirId && p.getCurp().equalsIgnoreCase(curp)) {
                return true;
            }
        }
        return false;
    }

    public synchronized boolean guardar(Paciente p) throws IOException {
        if (curpDuplicada(p.getCurp(), p.getId())) {
            return false;
        }
        if (p.getId() == 0) {
            alta(p);
            return true;
        }
        if (!modificar(p)) {
            throw new IOException("El paciente #" + p.getId() + " ya no existe.");
        }
        return true;
    }
}
