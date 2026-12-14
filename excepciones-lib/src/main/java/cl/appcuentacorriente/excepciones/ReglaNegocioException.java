package cl.appcuentacorriente.excepciones;

/**
 * Excepción base de la aplicación para representar una regla de negocio incumplida.
 * Al extender RuntimeException no obliga a declarar "throws" en cada método,
 * pero sigue siendo una excepción que puede capturarse con try/catch.
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }

    public ReglaNegocioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
