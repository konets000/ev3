package cl.appcuentacorriente.excepciones;

/** Se produce cuando falta un dato obligatorio para crear o modificar una cuenta. */
public class DatoObligatorioException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public DatoObligatorioException(String mensaje) {
        super(mensaje);
    }
}
