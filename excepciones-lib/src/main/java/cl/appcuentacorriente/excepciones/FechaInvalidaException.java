package cl.appcuentacorriente.excepciones;

/** Se produce cuando una fecha no existe o no respeta el formato DD/MM/YYYY. */
public class FechaInvalidaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public FechaInvalidaException(String mensaje) {
        super(mensaje);
    }

    public FechaInvalidaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
