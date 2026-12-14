package cl.appcuentacorriente.validacion;

import cl.appcuentacorriente.movimientos.Movimiento;

/**
 * Centraliza las comprobaciones defensivas del arreglo de movimientos.
 * Se utiliza desde CuentaCorriente y también se prueba desde Main.
 */
public final class ValidadorArreglo {

    private ValidadorArreglo() {
        // Clase de utilidades: no requiere instancias.
    }

    /** Impide que el código consulte length o una posición de una referencia null. */
    public static void validarInicializado(Movimiento[] movimientos) {
        if (movimientos == null) {
            throw new IllegalStateException(
                    "El arreglo de movimientos no está inicializado."
            );
        }
    }

    /** Valida tanto la inicialización como el rango antes de acceder al arreglo. */
    public static void validarIndice(Movimiento[] movimientos, int indice, int cantidadMovimientos) {
        validarInicializado(movimientos);
        if (cantidadMovimientos < 0 || cantidadMovimientos > movimientos.length) {
            throw new IllegalStateException("La cantidad de movimientos está fuera del rango del arreglo.");
        }
        if (indice < 0 || indice >= cantidadMovimientos) {
            throw new IndexOutOfBoundsException(
                    "Índice " + indice + " inválido. Movimientos disponibles: " + cantidadMovimientos
            );
        }
    }
}
