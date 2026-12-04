package consultorio.persistencia;

import consultorio.modelo.Cita;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

public class ArchivoCitas extends ArchivoRegistros<Cita> {

 
    public ArchivoCitas(File archivo) throws IOException {
        super(archivo);
    }

    @Override
    protected int getTamanoCampos() {
        return 4 + 2 * (Cita.LON_FECHA + Cita.LON_HORA + Cita.LON_TRATAMIENTO
                + Cita.LON_ESTADO + Cita.LON_NOTAS);
    }

    @Override
    protected void escribirCampos(RandomAccessFile raf, Cita c) throws IOException {
        raf.writeInt(c.getIdPaciente());
        escribirCadena(raf, c.getFecha(), Cita.LON_FECHA);
        escribirCadena(raf, c.getHora(), Cita.LON_HORA);
        escribirCadena(raf, c.getTratamiento(), Cita.LON_TRATAMIENTO);
        escribirCadena(raf, c.getEstado(), Cita.LON_ESTADO);
        escribirCadena(raf, c.getNotas(), Cita.LON_NOTAS);
    }

    @Override
    protected Cita leerCampos(RandomAccessFile raf) throws IOException {
        Cita c = new Cita();
        c.setIdPaciente(raf.readInt());
        c.setFecha(leerCadena(raf, Cita.LON_FECHA));
        c.setHora(leerCadena(raf, Cita.LON_HORA));
        c.setTratamiento(leerCadena(raf, Cita.LON_TRATAMIENTO));
        c.setEstado(leerCadena(raf, Cita.LON_ESTADO));
        c.setNotas(leerCadena(raf, Cita.LON_NOTAS));
        return c;
    }
    public synchronized boolean hayConflicto(String fecha, String hora, int excluirId)
            throws IOException {
        for (Cita c : listar()) {
            if (c.getId() != excluirId && Cita.PENDIENTE.equals(c.getEstado())
                    && c.getFecha().equals(fecha) && c.getHora().equals(hora)) {
                return true;
            }
        }
        return false;
    }

 
    public synchronized boolean guardar(Cita c) throws IOException {
        if (Cita.PENDIENTE.equals(c.getEstado()) && hayConflicto(c.getFecha(), c.getHora(), c.getId())) {
            return false;
        }
        if (c.getId() == 0) {
                alta(c);
            return true;
        }
        if (!modificar(c)) {
            throw new IOException("La cita #" + c.getId() + " ya no existe.");
        }
        return true;
    }

 
    public synchronized int bajaPorPaciente(int idPaciente) throws IOException {
        int total = 0;
        for (Cita c : listar()) {
            if (c.getIdPaciente() == idPaciente && baja(c.getId())) {
                total++;
            }
        }
        return total;
    }
}
