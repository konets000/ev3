package cl.appcuentacorriente.app.excepciones;

/**
 * Excepción propia de la capa de presentación cuando el usuario selecciona
 * una opción numérica que no existe en el menú de la aplicación.
 */
public class OpcionMenuInvalidaException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public OpcionMenuInvalidaException(String mensaje) {
        super(mensaje);
    }
}
