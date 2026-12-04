package consultorio.validacion;

public class DatoInvalidoException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String campo;

    public DatoInvalidoException(String campo, String mensaje) {
        super("Campo '" + campo + "': " + mensaje);
        this.campo = campo;
    }

    public String getCampo() {
        return campo;
    }
}
