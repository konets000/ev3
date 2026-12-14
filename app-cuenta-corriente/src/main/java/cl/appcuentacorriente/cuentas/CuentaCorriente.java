package cl.appcuentacorriente.cuentas;

import cl.appcuentacorriente.excepciones.DatoObligatorioException;
import cl.appcuentacorriente.excepciones.FechaInvalidaException;
import cl.appcuentacorriente.excepciones.ReglaNegocioException;
import cl.appcuentacorriente.movimientos.Abono;
import cl.appcuentacorriente.movimientos.Cargo;
import cl.appcuentacorriente.movimientos.Movimiento;
import cl.appcuentacorriente.validacion.ValidadorArreglo;
import cl.appcuentacorriente.validacion.ValidadorCantidad;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Objects;

/** Representa una cuenta corriente y mantiene sus diez movimientos más recientes. */
public class CuentaCorriente {

    private static final int MAX_MOVIMIENTOS = 10;

    // Encapsulamiento: los atributos no pueden modificarse directamente desde Main.
    private final String numeroCuenta;
    private String titular;
    private Integer saldo;
    private final Movimiento[] movimientos;
    private int cantidadMovimientos;

    /** Constructor con saldo opcional: cuando se omite, se inicializa en cero. */
    public CuentaCorriente(String numeroCuenta, String titular) {
        this(numeroCuenta, titular, 0);
    }

    /** Constructor completo: numeroCuenta y titular son obligatorios. */
    public CuentaCorriente(String numeroCuenta, String titular, Integer saldoInicial) {
        this.numeroCuenta = validarTextoObligatorio(numeroCuenta, "El número de cuenta");
        this.titular = validarTextoObligatorio(titular, "El titular");

        if (saldoInicial == null) {
            this.saldo = 0;
        } else if (saldoInicial < 0) {
            throw new ReglaNegocioException("El saldo inicial no puede ser negativo.");
        } else {
            this.saldo = saldoInicial;
        }

        // El arreglo siempre se crea al construir la cuenta; no queda sin inicializar.
        this.movimientos = new Movimiento[MAX_MOVIMIENTOS];
        this.cantidadMovimientos = 0;
    }

    private static String validarTextoObligatorio(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new DatoObligatorioException(nombreCampo + " es obligatorio.");
        }
        return valor.trim();
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getTitular() {
        return titular;
    }

    public void setTitular(String titular) {
        this.titular = validarTextoObligatorio(titular, "El titular");
    }

    public Integer getSaldo() {
        return saldo;
    }

    /** El setter protege la regla de negocio y evita asignar saldos negativos. */
    public void setSaldo(Integer saldo) {
        if (saldo == null) {
            this.saldo = 0;
        } else if (saldo < 0) {
            throw new ReglaNegocioException("El saldo no puede ser negativo.");
        } else {
            this.saldo = saldo;
        }
    }

    /**
     * Sobrecarga 1: abona usando la fecha actual.
     * La cantidad negativa genera una excepción y no altera el saldo.
     */
    public void abonar(int cantidad) {
        abonar(cantidad, LocalDate.now());
    }

    /** Sobrecarga 2: permite indicar la fecha del abono. */
    public void abonar(int cantidad, LocalDate fecha) {
        ValidadorCantidad.validarCantidadNoNegativa(cantidad);
        validarFecha(fecha);

        if (cantidad == 0) {
            return;
        }

        final int nuevoSaldo;
        try {
            nuevoSaldo = Math.addExact(saldo, cantidad);
        } catch (ArithmeticException excepcion) {
            throw new ReglaNegocioException("El abono supera el saldo máximo permitido.", excepcion);
        }

        // Se crea y registra el movimiento antes de cambiar el saldo.
        Movimiento movimiento = new Abono(fecha, cantidad);
        registrarMovimiento(movimiento);
        this.saldo = nuevoSaldo;
    }

    /** Sobrecarga 1: carga usando la fecha actual. */
    public void cargar(int cantidad) {
        cargar(cantidad, LocalDate.now());
    }

    /**
     * Sobrecarga 2: permite indicar la fecha del cargo.
     * Si el cargo supera el saldo disponible, el saldo queda en cero.
     */
    public void cargar(int cantidad, LocalDate fecha) {
        ValidadorCantidad.validarCantidadNoNegativa(cantidad);
        validarFecha(fecha);

        if (cantidad == 0) {
            return;
        }

        // Se conserva el monto solicitado en el historial, aunque el saldo llegue a cero.
        Movimiento movimiento = new Cargo(fecha, cantidad);
        registrarMovimiento(movimiento);
        this.saldo = Math.max(0, saldo - cantidad);
    }

    private void validarFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new FechaInvalidaException("La fecha del movimiento es obligatoria.");
        }
    }

    /** Mantiene el arreglo limitado a los diez movimientos más recientes. */
    private void registrarMovimiento(Movimiento movimiento) {
        // Protección defensiva centralizada; el constructor inicializa este atributo.
        ValidadorArreglo.validarInicializado(movimientos);
        if (cantidadMovimientos < 0 || cantidadMovimientos > movimientos.length) {
            throw new IllegalStateException("El contador de movimientos está fuera de rango.");
        }

        if (cantidadMovimientos < movimientos.length) {
            movimientos[cantidadMovimientos] = Objects.requireNonNull(movimiento);
            cantidadMovimientos++;
        } else {
            // Cuando está lleno, se elimina el más antiguo y se agrega el nuevo al final.
            System.arraycopy(movimientos, 1, movimientos, 0, movimientos.length - 1);
            movimientos[movimientos.length - 1] = Objects.requireNonNull(movimiento);
        }
    }

    /** Devuelve una copia para impedir que otra clase modifique el arreglo interno. */
    public Movimiento[] getMovimientos() {
        ValidadorArreglo.validarInicializado(movimientos);
        return Arrays.copyOf(movimientos, cantidadMovimientos);
    }

    public int getCantidadMovimientos() {
        return cantidadMovimientos;
    }

    /** Obtiene un movimiento y valida el índice antes de acceder al arreglo. */
    public Movimiento obtenerMovimiento(int indice) {
        ValidadorArreglo.validarIndice(movimientos, indice, cantidadMovimientos);
        return movimientos[indice];
    }

    /** Representación estándar del objeto: sobrescribe Object.toString(). */
    @Override
    public String toString() {
        return "CuentaCorriente{" +
                "numeroCuenta='" + numeroCuenta + '\'' +
                ", titular='" + titular + '\'' +
                ", saldo=$" + saldo +
                '}';
    }

    /** Sobrecarga de toString: permite incluir opcionalmente el historial. */
    public String toString(boolean incluirHistorial) {
        if (!incluirHistorial) {
            return toString();
        }

        StringBuilder resultado = new StringBuilder(toString());
        resultado.append(System.lineSeparator()).append("Historial (máximo ")
                .append(MAX_MOVIMIENTOS).append(" movimientos):");

        if (cantidadMovimientos == 0) {
            resultado.append(System.lineSeparator()).append("Sin movimientos registrados.");
        } else {
            for (Movimiento movimiento : getMovimientos()) {
                // Polimorfismo: se invoca el método de Abono o Cargo según el objeto real.
                resultado.append(System.lineSeparator()).append(" - ").append(movimiento.describir());
            }
        }
        return resultado.toString();
    }
}
