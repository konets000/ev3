package cl.appcuentacorriente.app;

import cl.appcuentacorriente.cuentas.CuentaCorriente;
import cl.appcuentacorriente.app.excepciones.OpcionMenuInvalidaException;
import cl.appcuentacorriente.excepciones.CantidadNegativaException;
import cl.appcuentacorriente.excepciones.DatoObligatorioException;
import cl.appcuentacorriente.excepciones.FechaInvalidaException;
import cl.appcuentacorriente.excepciones.ReglaNegocioException;
import cl.appcuentacorriente.movimientos.Movimiento;
import cl.appcuentacorriente.validacion.ValidadorFecha;
import cl.appcuentacorriente.validacion.ValidadorArreglo;
import cl.appcuentacorriente.validacion.ValidadorCantidad;
import java.time.LocalDate;
import java.util.Scanner;

/** Punto de entrada: incluye pruebas automáticas y un menú interactivo. */
public class Main {

    /*
     * EJEMPLOS DOCUMENTADOS DE ERRORES (no se ejecutan):
     *
     * Error sintáctico: int saldo = 100
     * Falta el punto y coma; el compilador rechaza el programa y no genera el .class.
     *
     * Error lógico: if (cantidad < saldo) saldo = 0;
     * El código compila y se ejecuta, pero vaciaría la cuenta cuando hay fondos suficientes.
     * La regla correcta aplicada en CuentaCorriente es Math.max(0, saldo - cantidad).
     */

    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("       APP CUENTA CORRIENTE - U3");
        System.out.println("========================================");

        ejecutarDemostraciones();

        // Permite ejecutar las pruebas automáticas sin abrir el menú interactivo.
        if (args.length > 0 && "--demo-only".equals(args[0])) {
            return;
        }

        iniciarMenu();
    }

    /** Pruebas reproducibles de reglas de negocio, validaciones y excepciones. */
    private static void ejecutarDemostraciones() {
        System.out.println("\n--- DEMOSTRACIONES AUTOMÁTICAS ---");
        LocalDate fecha = ValidadorFecha.parsearFecha("13/12/2026");

        CuentaCorriente cuenta = new CuentaCorriente("001-2026", "Cuenta de demostración", 100_000);
        System.out.println("Cuenta inicial: " + cuenta);

        cuenta.abonar(25_000, fecha);
        cuenta.cargar(10_000, fecha);
        System.out.println("Después de abonar $25.000 y cargar $10.000: $" + cuenta.getSaldo());

        cuenta.cargar(500_000, fecha);
        System.out.println("Después de intentar cargar $500.000, el saldo queda en: $" + cuenta.getSaldo());

        int saldoAnterior = cuenta.getSaldo();
        try {
            cuenta.abonar(-5_000, fecha);
        } catch (CantidadNegativaException excepcion) {
            System.out.println("Excepción de negocio (negativo): " + excepcion.getMessage());
        } finally {
            System.out.println("finally: terminó la prueba del abono negativo.");
        }
        System.out.println("El saldo no cambió: " + (saldoAnterior == cuenta.getSaldo()));

        // El cargo negativo también debe rechazarse y conservar el saldo.
        int saldoAntesDelCargoNegativo = cuenta.getSaldo();
        try {
            cuenta.cargar(-2_500, fecha);
        } catch (CantidadNegativaException excepcion) {
            System.out.println("Excepción de negocio (cargo negativo): " + excepcion.getMessage());
        } finally {
            System.out.println("finally: terminó la prueba del cargo negativo.");
        }
        System.out.println("El saldo tampoco cambió tras el cargo negativo: "
                + (saldoAntesDelCargoNegativo == cuenta.getSaldo()));

        // El constructor también protege la regla de que el saldo inicial no sea negativo.
        try {
            new CuentaCorriente("003-2026", "Prueba de saldo inicial", -1);
        } catch (ReglaNegocioException excepcion) {
            System.out.println("Saldo inicial negativo rechazado: " + excepcion.getMessage());
        }

        demostrarValidacionDeDatos();
        demostrarHistorialYIndice(cuenta);
        demostrarExcepcionEspecificaYGenerica();
        demostrarNullPointerExceptionDeArreglo();
        demostrarExcepcionDeAplicacion();
        demostrarErrorLogicoYCorreccion();

        System.out.println("--- FIN DE LAS DEMOSTRACIONES ---\n");
    }

    /** Prueba fechas reales, formato incorrecto y campos obligatorios. */
    private static void demostrarValidacionDeDatos() {
        System.out.println("\nPruebas de validación de datos:");

        // Fecha imposible: febrero no tiene 30 días.
        probarFechaInvalida("30/02/2026", "fecha inexistente");
        // Fecha con separadores incorrectos: debe usar DD/MM/YYYY.
        probarFechaInvalida("13-12-2026", "formato incorrecto");

        // Se utiliza el mismo conversor que emplea leerEntero() en el menú interactivo.
        try {
            convertirEntero("dos-mil");
        } catch (NumberFormatException excepcion) {
            System.out.println("Excepción de conversión controlada por la misma rutina del menú: NumberFormatException.");
        }

        // Dato obligatorio: demuestra una excepción personalizada de negocio.
        try {
            new CuentaCorriente("   ", "Titular de prueba");
        } catch (DatoObligatorioException excepcion) {
            System.out.println("Excepción de negocio (dato obligatorio): " + excepcion.getMessage());
        }
    }

    private static void probarFechaInvalida(String texto, String descripcion) {
        try {
            ValidadorFecha.parsearFecha(texto);
            System.out.println("ERROR: se aceptó una fecha que debía rechazarse: " + texto);
        } catch (FechaInvalidaException excepcion) {
            System.out.println("Fecha rechazada (" + descripcion + "): " + texto);
        }
    }

    /** Verifica el arreglo real de la cuenta y el límite de acceso de su método de negocio. */
    private static void demostrarHistorialYIndice(CuentaCorriente cuenta) {
        System.out.println("\nPruebas del arreglo de movimientos:");

        Movimiento[] historial = cuenta.getMovimientos();
        System.out.println("¿El historial de la cuenta está inicializado?: " + (historial != null));
        System.out.println("Movimientos disponibles: " + historial.length);

        // El acceso se realiza mediante la operación pública de CuentaCorriente,
        // no solamente mediante un arreglo de prueba ajeno al objeto.
        try {
            cuenta.obtenerMovimiento(cuenta.getCantidadMovimientos());
        } catch (IndexOutOfBoundsException excepcion) {
            System.out.println("Índice de negocio rechazado por CuentaCorriente: " + excepcion.getMessage());
        }

        CuentaCorriente cuentaHistorial = new CuentaCorriente("002-2026", "Prueba de historial");
        for (int i = 1; i <= 12; i++) {
            cuentaHistorial.abonar(i, LocalDate.of(2026, 12, 13));
        }
        System.out.println("Historial solicitado: 12 movimientos.");
        System.out.println("Historial almacenado: " + cuentaHistorial.getCantidadMovimientos()
                + " (máximo permitido: 10).");
        System.out.println("Primer movimiento conservado: " + cuentaHistorial.obtenerMovimiento(0));
    }

    /** Compara una excepción específica con su captura mediante la superclase Exception. */
    private static void demostrarExcepcionEspecificaYGenerica() {
        int[] arreglo = new int[2];

        System.out.println("\nComparación de excepción específica y genérica:");
        try {
            System.out.println(arreglo[2]); // Índices válidos: 0 y 1.
        } catch (ArrayIndexOutOfBoundsException excepcion) {
            System.out.println("Captura específica: " + excepcion.getClass().getSimpleName());
        } catch (Exception excepcion) {
            // Respaldo general para excepciones no previstas.
            System.out.println("Captura genérica: " + excepcion.getClass().getSimpleName());
        } finally {
            System.out.println("finally: finalizó la prueba de índice, con o sin excepción.");
        }

        System.out.println("Prueba del mismo error con captura genérica:");
        try {
            System.out.println(arreglo[2]); // Se repite exactamente el acceso inválido.
        } catch (Exception excepcion) {
            System.out.println("Exception capturó el error: " + excepcion.getClass().getSimpleName());
        }

        /*
         * IMPORTANTE: si catch (Exception) se coloca antes de
         * catch (ArrayIndexOutOfBoundsException), Java informa un error de
         * compilación: la excepción específica ya fue capturada por el catch
         * anterior. Por eso las excepciones específicas se escriben primero.
         */
    }

    /**
     * Prueba la misma validación de arreglo que utiliza CuentaCorriente.
     * El atributo interno es final y se inicializa en el constructor, por lo que
     * no debe forzarse a null desde fuera: se prueba el validador compartido con
     * una referencia nula para verificar que se detiene antes de consultar length.
     */
    private static void demostrarNullPointerExceptionDeArreglo() {
        Movimiento[] movimientosNoInicializados = null;

        try {
            ValidadorArreglo.validarInicializado(movimientosNoInicializados);
            System.out.println("Cantidad de movimientos: " + movimientosNoInicializados.length);
        } catch (IllegalStateException excepcion) {
            System.out.println("Validación preventiva del arreglo nulo: " + excepcion.getMessage());
        }

        // Demostración del error del sistema que se evita en el flujo normal.
        try {
            System.out.println(movimientosNoInicializados.length);
        } catch (NullPointerException excepcion) {
            System.out.println("Excepción del sistema controlada: NullPointerException.");
            System.out.println("La validación compartida evita que CuentaCorriente llegue a este acceso inseguro.");
        }
    }

    /** Ejemplo ejecutable de excepción propia de la capa de aplicación. */
    private static void demostrarExcepcionDeAplicacion() {
        try {
            validarOpcionMenu(99);
        } catch (OpcionMenuInvalidaException excepcion) {
            System.out.println("Excepción propia de aplicación controlada: " + excepcion.getMessage());
        } finally {
            System.out.println("finally: terminó la prueba de validación del menú.");
        }
    }

    /** Evita que una opción numérica, pero inexistente, avance al flujo del menú. */
    private static void validarOpcionMenu(int opcion) {
        if (opcion < 0 || opcion > 4) {
            throw new OpcionMenuInvalidaException("La opción debe estar entre 0 y 4.");
        }
    }

    /**
     * Ejemplo ejecutable: el primer cálculo contiene un error lógico (compila,
     * pero entrega un saldo equivocado); el segundo aplica la regla correcta.
     */
    private static void demostrarErrorLogicoYCorreccion() {
        int saldoInicial = 100;
        int cargo = 30;
        int resultadoIncorrecto = calcularSaldoConErrorLogico(saldoInicial, cargo);
        int resultadoCorrecto = calcularSaldoCorrecto(saldoInicial, cargo);

        System.out.println("\nDemostración de error lógico y corrección:");
        System.out.println("Saldo inicial: $" + saldoInicial + ", cargo: $" + cargo);
        System.out.println("Resultado del cálculo defectuoso: $" + resultadoIncorrecto
                + " (el código compila, pero el resultado es incorrecto). ");
        System.out.println("Resultado corregido: $" + resultadoCorrecto);
    }

    /** Implementación deliberadamente defectuosa, solo para demostrar un error lógico. */
    private static int calcularSaldoConErrorLogico(int saldo, int cantidad) {
        if (cantidad < saldo) {
            return 0; // Error: vacía la cuenta aunque el saldo alcance para el cargo.
        }
        return saldo - cantidad;
    }

    /** Regla correcta: un cargo nunca puede dejar el saldo por debajo de cero. */
    private static int calcularSaldoCorrecto(int saldo, int cantidad) {
        return Math.max(0, saldo - cantidad);
    }

    /** Menú para probar las operaciones con datos ingresados por el usuario. */
    private static void iniciarMenu() {
        System.out.println("\n--- MODO INTERACTIVO ---");
        String numeroCuenta = leerTextoObligatorio("Ingrese el número de cuenta: ");
        String titular = leerTextoObligatorio("Ingrese el nombre del titular: ");

        CuentaCorriente cuenta;
        try {
            cuenta = new CuentaCorriente(numeroCuenta, titular);
        } catch (ReglaNegocioException excepcion) {
            System.out.println("No se pudo crear la cuenta: " + excepcion.getMessage());
            return;
        }

        boolean continuar = true;
        while (continuar) {
            System.out.println("\n" + cuenta);
            System.out.println("1. Abonar");
            System.out.println("2. Cargar");
            System.out.println("3. Ver historial");
            System.out.println("4. Consultar saldo");
            System.out.println("0. Salir");

            int opcion = leerEntero("Seleccione una opción: ");
            try {
                validarOpcionMenu(opcion);
            } catch (OpcionMenuInvalidaException excepcion) {
                System.out.println("Opción no válida: " + excepcion.getMessage());
                continue;
            }

            switch (opcion) {
                case 1 -> realizarAbono(cuenta);
                case 2 -> realizarCargo(cuenta);
                case 3 -> mostrarHistorial(cuenta);
                case 4 -> System.out.println("Saldo disponible: $" + cuenta.getSaldo());
                case 0 -> continuar = false;
                default -> throw new IllegalStateException("Opción validada sin operación asociada.");
            }
        }

        System.out.println("Programa finalizado. Cuenta: " + cuenta);
        SCANNER.close();
    }

    /** Operación crítica: finally registra el cierre del proceso incluso si falla. */
    private static void realizarAbono(CuentaCorriente cuenta) {
        try {
            int cantidad = leerEntero("Cantidad que desea abonar: ");
            // Se rechazan negativos antes de pedir datos adicionales, como la fecha.
            ValidadorCantidad.validarCantidadNoNegativa(cantidad);
            LocalDate fecha = leerFecha("Fecha del abono (DD/MM/YYYY): ");
            cuenta.abonar(cantidad, fecha);
            System.out.println("Abono registrado. Nuevo saldo: $" + cuenta.getSaldo());
        } catch (ReglaNegocioException excepcion) {
            System.out.println("No se pudo realizar el abono: " + excepcion.getMessage());
        } finally {
            System.out.println("Proceso de abono finalizado.");
        }
    }

    /** Operación crítica: finally registra el cierre del proceso incluso si falla. */
    private static void realizarCargo(CuentaCorriente cuenta) {
        try {
            int cantidad = leerEntero("Cantidad que desea cargar: ");
            // Se rechazan negativos antes de pedir datos adicionales, como la fecha.
            ValidadorCantidad.validarCantidadNoNegativa(cantidad);
            LocalDate fecha = leerFecha("Fecha del cargo (DD/MM/YYYY): ");
            cuenta.cargar(cantidad, fecha);
            System.out.println("Cargo registrado. Nuevo saldo: $" + cuenta.getSaldo());
        } catch (ReglaNegocioException excepcion) {
            System.out.println("No se pudo realizar el cargo: " + excepcion.getMessage());
        } finally {
            System.out.println("Proceso de cargo finalizado.");
        }
    }

    private static void mostrarHistorial(CuentaCorriente cuenta) {
        System.out.println("\n" + cuenta.toString(true));

        // Ejemplo de polimorfismo: cada elemento puede ser Abono o Cargo.
        Movimiento[] historial = cuenta.getMovimientos();
        for (Movimiento movimiento : historial) {
            System.out.println("Tipo almacenado: " + movimiento.getTipo());
        }
    }

    private static String leerTextoObligatorio(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = SCANNER.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("El campo es obligatorio.");
        }
    }

    /** Lee una cadena y la convierte; NumberFormatException se captura y recupera. */
    private static int leerEntero(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = SCANNER.nextLine().trim();
            try {
                return convertirEntero(entrada);
            } catch (NumberFormatException excepcion) {
                System.out.println("Entrada inválida: ingrese solamente números enteros.");
            }
        }
    }

    /**
     * Conversión numérica compartida por el menú interactivo y las demostraciones.
     * Mantiene NumberFormatException como señal para que cada contexto la gestione.
     */
    private static int convertirEntero(String entrada) {
        return Integer.parseInt(entrada.trim());
    }

    /** Repite la lectura hasta recibir una fecha real con formato DD/MM/YYYY. */
    private static LocalDate leerFecha(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String entrada = SCANNER.nextLine();
            try {
                return ValidadorFecha.parsearFecha(entrada);
            } catch (FechaInvalidaException excepcion) {
                System.out.println(excepcion.getMessage());
            }
        }
    }
}
