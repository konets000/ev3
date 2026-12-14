package cl.appcuentacorriente.excepciones;

/** Se produce cuando se intenta registrar un abono o cargo con valor negativo. */
public class CantidadNegativaException extends ReglaNegocioException {

    private static final long serialVersionUID = 1L;

    public CantidadNegativaException(String mensaje) {
        super(mensaje);
    }
}
