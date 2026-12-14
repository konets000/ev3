package cl.appcuentacorriente.movimientos;

import java.time.LocalDate;

/** Movimiento concreto que representa dinero ingresado a la cuenta. */
public class Abono extends Movimiento {

    public Abono(LocalDate fecha, int cantidad) {
        super(TipoMovimiento.ABONO, fecha, cantidad);
    }

    @Override
    public String describir() {
        return "ABONO | " + fechaFormateada() + " | +$" + getCantidad();
    }
}
