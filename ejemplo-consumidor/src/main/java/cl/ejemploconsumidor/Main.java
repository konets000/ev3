package cl.ejemploconsumidor;

import cl.appcuentacorriente.excepciones.CantidadNegativaException;
import cl.appcuentacorriente.excepciones.ReglaNegocioException;

/**
 * Aplicación independiente de ejemplo. Demuestra que excepciones-lib puede
 * utilizarse sin importar CuentaCorriente ni las clases de la aplicación original.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== EJEMPLO DE REUTILIZACIÓN DE excepciones-lib ===");

        try {
            registrarPago(-1500);
        } catch (CantidadNegativaException excepcionEspecifica) {
            System.out.println("Captura específica: " + excepcionEspecifica.getMessage());
        } catch (ReglaNegocioException excepcionGeneral) {
            System.out.println("Captura general de reglas de negocio: " + excepcionGeneral.getMessage());
        }
    }

    /** Regla ficticia de un segundo sistema: un pago no puede ser negativo. */
    private static void registrarPago(int monto) {
        if (monto < 0) {
            throw new CantidadNegativaException(
                    "El sistema externo tampoco permite registrar pagos negativos."
            );
        }
        System.out.println("Pago aceptado: " + monto);
    }
}
