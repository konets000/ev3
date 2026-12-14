package cl.appcuentacorriente.validacion;

import cl.appcuentacorriente.excepciones.CantidadNegativaException;

/** Aplica la regla compartida de que los abonos y cargos no admiten negativos. */
public final class ValidadorCantidad {

    private ValidadorCantidad() {
        // Clase de utilidades: no requiere instancias.
    }

    public static void validarCantidadNoNegativa(int cantidad) {
        if (cantidad < 0) {
            throw new CantidadNegativaException(
                    "La cantidad debe ser cero o positiva. Operación rechazada."
            );
        }
    }
}
