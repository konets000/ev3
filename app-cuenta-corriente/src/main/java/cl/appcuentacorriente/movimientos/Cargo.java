package cl.appcuentacorriente.movimientos;

import java.time.LocalDate;

/** Movimiento concreto que representa dinero descontado de la cuenta. */
public class Cargo extends Movimiento {

    public Cargo(LocalDate fecha, int cantidad) {
        super(TipoMovimiento.CARGO, fecha, cantidad);
    }

    @Override
    public String describir() {
        return "CARGO | " + fechaFormateada() + " | -$" + getCantidad();
    }
}
