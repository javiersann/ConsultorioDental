package consultorio.persistencia;

import consultorio.modelo.Registro;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public abstract class ArchivoRegistros<T extends Registro> {

   
    private static final int ENCABEZADO = 5;

    private final File archivo;

 
    protected ArchivoRegistros(File archivo) throws IOException {
        this.archivo = archivo;
        File padre = archivo.getAbsoluteFile().getParentFile();
        if (padre != null && !padre.exists()) {
            Files.createDirectories(padre.toPath());
        }
        if (!archivo.exists()) {
            Files.createFile(archivo.toPath());
        }
    }

    protected abstract int getTamanoCampos();

  
    protected abstract void escribirCampos(RandomAccessFile raf, T registro) throws IOException;

 
    protected abstract T leerCampos(RandomAccessFile raf) throws IOException;


    public final int getTamanoRegistro() {
        return ENCABEZADO + getTamanoCampos();
    }

    public File getArchivo() {
        return archivo;
    }

    /**
     * Registra un nuevo elemento al final del archivo binario de acceso aleatorio.
     *
     * <p>Calcula de forma automática el identificador consecutivo dividiendo la longitud
     * actual del archivo en bytes entre el tamaño fijo de cada registro
     * ({@link #getTamanoRegistro()}) más uno. Posteriormente marca el registro como
     * activo ({@code true}), posiciona el puntero en el desplazamiento correspondiente
     * mediante {@code seek} y escribe los bytes en disco.</p>
     *
     * <p>El método está declarado como {@code synchronized} para garantizar la exclusión
     * mutua y evitar condiciones de carrera cuando hilos en segundo plano acceden al
     * mismo archivo.</p>
     *
     * @param registro Instancia con los datos a almacenar; su atributo {@code id} y
     *                 estado activo se asignan automáticamente antes de escribirse.
     * @throws IOException Si ocurre un error de entrada/salida al abrir, posicionar o
     *                     escribir en el archivo.
     */
    public synchronized void alta(T registro) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            int id = (int) (raf.length() / getTamanoRegistro()) + 1;
            registro.setId(id);
            registro.setActivo(true);
            raf.seek(posicion(id));
            escribirRegistro(raf, registro);
        }
    }
    
    /**
     * Busca y recupera un registro activo del archivo binario a partir de su identificador único.
     *
     * <p>Abre el archivo en modo de solo lectura ({@code "r"}) y valida previamente mediante
     * {@link #existe(RandomAccessFile, int)} que el identificador se encuentre dentro del rango
     * válido del archivo. Si existe, calcula su desplazamiento en bytes con {@link #posicion(int)},
     * mueve el puntero con {@code seek} y reconstruye el objeto mediante {@link #leerRegistro(RandomAccessFile)}.</p>
     *
     * <p>Aplica el filtro de baja lógica verificando {@code isActivo()}: si el registro fue
     * eliminado lógicamente previamente, el método descarta su lectura y retorna {@code null}.</p>
     *
     * @param id Identificador numérico consecutivo (base 1) del registro a consultar.
     * @return La instancia de tipo {@code T} encontrada si existe y está activa;
     *         {@code null} si el identificador no existe o corresponde a una baja lógica.
     * @throws IOException Si ocurre un error de entrada/salida al abrir o leer el archivo.
     */
    public synchronized T consultar(int id) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            if (!existe(raf, id)) {
                return null;
            }
            raf.seek(posicion(id));
            T registro = leerRegistro(raf);
            return registro.isActivo() ? registro : null;
        }
    }
    
    /**
     * Actualiza los datos de un registro activo existente dentro del archivo binario.
     *
     * <p>Abre el archivo en modo lectura/escritura ({@code "rw"}) y verifica mediante
     * {@link #estaActivo(RandomAccessFile, int)} que el identificador del registro exista
     * y no haya sido dado de baja lógicamente. Si cumple ambas condiciones, asegura su
     * bandera activa en {@code true}, ubica el puntero directamente en su posición fija
     * mediante {@code seek} y sobrescribe sus bytes en disco con {@link #escribirRegistro(RandomAccessFile, Registro)}.</p>
     *
     * <p>El método está sincronizado ({@code synchronized}) para evitar corrupción de datos
     * cuando múltiples hilos intentan escribir sobre el mismo registro de forma concurrente.</p>
     *
     * @param registro Instancia actualizada con el identificador original del registro a modificar.
     * @return {@code true} si el registro existía, estaba activo y se sobrescribió correctamente;
     *         {@code false} si el registro no existe o se encuentra marcado como baja lógica.
     * @throws IOException Si ocurre un error de entrada/salida al acceder o escribir en el archivo.
     */
    public synchronized boolean modificar(T registro) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            if (!estaActivo(raf, registro.getId())) {
                return false;
            }
            registro.setActivo(true);
            raf.seek(posicion(registro.getId()));
            escribirRegistro(raf, registro);
            return true;
        }
    }

   /**
     * Realiza la baja lógica de un registro activo sin eliminar físicamente sus bytes del archivo.
     *
     * <p>Abre el archivo en modo lectura/escritura ({@code "rw"}) y verifica mediante
     * {@link #estaActivo(RandomAccessFile, int)} que el registro exista y siga activo.
     * En lugar de truncar o desplazar el archivo, posiciona el puntero directamente en el
     * byte de estado ({@code posicion(id) + 4}, saltando los 4 bytes del entero {@code id})
     * y sobrescribe el indicador booleano en {@code false} con {@code writeBoolean(false)}.</p>
     *
     * <p>Esta estrategia conserva intactos los desplazamientos fijos de todos los registros
     * posteriores y mantiene la integridad referencial. El método está sincronizado
     * ({@code synchronized}) para evitar conflictos de acceso concurrente entre hilos.</p>
     *
     * @param id Identificador numérico consecutivo (base 1) del registro a dar de baja.
     * @return {@code true} si el registro estaba activo y se marcó como inactivo correctamente;
     *         {@code false} si el registro no existe o ya había sido dado de baja previamente.
     * @throws IOException Si ocurre un error de entrada/salida al posicionar o escribir en disco.
     */
    public synchronized boolean baja(int id) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "rw")) {
            if (!estaActivo(raf, id)) {
                return false;
            }
            raf.seek(posicion(id) + 4);
            raf.writeBoolean(false);
            return true;
        }
    }


    public synchronized List<T> listar() throws IOException {
        List<T> lista = new ArrayList<>();
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            long total = raf.length() / getTamanoRegistro();
            for (long i = 0; i < total; i++) {
                raf.seek(i * getTamanoRegistro());
                T registro = leerRegistro(raf);
                if (registro.isActivo()) {
                    lista.add(registro);
                }
            }
        }
        return lista;
    }

    public synchronized byte[] leerBytes() throws IOException {
        byte[] datos = new byte[(int) archivo.length()];
        try (DataInputStream in = new DataInputStream(new FileInputStream(archivo))) {
            in.readFully(datos);
        }
        return datos;
    }


    public synchronized void reemplazarBytes(byte[] datos) throws IOException {
        if (datos.length % getTamanoRegistro() != 0) {
            throw new IOException("El respaldo está dañado: su tamaño no corresponde a "
                    + archivo.getName());
        }
        try (FileOutputStream out = new FileOutputStream(archivo)) {
            out.write(datos);
        }
    }

    protected static void escribirCadena(RandomAccessFile raf, String texto, int longitud)
            throws IOException {
        StringBuilder sb = new StringBuilder(texto == null ? "" : texto);
        sb.setLength(longitud);
        raf.writeChars(sb.toString());
    }

    protected static String leerCadena(RandomAccessFile raf, int longitud) throws IOException {
        char[] letras = new char[longitud];
        for (int i = 0; i < longitud; i++) {
            letras[i] = raf.readChar();
        }
        return new String(letras).replace("\0", "");
    }

    private long posicion(int id) {
        return (long) (id - 1) * getTamanoRegistro();
    }

    private boolean existe(RandomAccessFile raf, int id) throws IOException {
        return id >= 1 && posicion(id) + getTamanoRegistro() <= raf.length();
    }

    private boolean estaActivo(RandomAccessFile raf, int id) throws IOException {
        if (!existe(raf, id)) {
            return false;
        }
        raf.seek(posicion(id) + 4);
        return raf.readBoolean();
    }

    private void escribirRegistro(RandomAccessFile raf, T registro) throws IOException {
        raf.writeInt(registro.getId());
        raf.writeBoolean(registro.isActivo());
        escribirCampos(raf, registro);
    }

    private T leerRegistro(RandomAccessFile raf) throws IOException {
        int id = raf.readInt();
        boolean activo = raf.readBoolean();
        T registro = leerCampos(raf);
        registro.setId(id);
        registro.setActivo(activo);
        return registro;
    }
}
