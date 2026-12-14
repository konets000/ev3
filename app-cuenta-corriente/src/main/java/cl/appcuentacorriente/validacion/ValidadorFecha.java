package cl.appcuentacorriente.validacion;

import cl.appcuentacorriente.excepciones.FechaInvalidaException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

/** Valida fechas reales y estrictas en formato DD/MM/YYYY. */
public final class ValidadorFecha {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter
            .ofPattern("dd/MM/uuuu", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    private ValidadorFecha() {
        // Clase de utilidades: no necesita instancias.
    }

    public static LocalDate parsearFecha(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new FechaInvalidaException("Debe ingresar una fecha.");
        }

        try {
            return LocalDate.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException excepcion) {
            throw new FechaInvalidaException(
                    "Fecha inválida. Use DD/MM/YYYY y una fecha del calendario real.",
                    excepcion
            );
        }
    }
}
