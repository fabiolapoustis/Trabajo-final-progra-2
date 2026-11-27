package cine.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public abstract class Entrada implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Butaca butaca;
    private final BigDecimal precioBase;

    protected Entrada(Butaca butaca, BigDecimal precioBase) {
        this.butaca = Objects.requireNonNull(butaca, "butaca");
        this.precioBase = Objects.requireNonNull(precioBase, "precioBase").setScale(2, RoundingMode.HALF_UP);
    }

    protected abstract BigDecimal aplicarRegla(BigDecimal base);

    public abstract TipoEntrada getTipo();

    public final BigDecimal getPrecio() {
        return aplicarRegla(precioBase).setScale(2, RoundingMode.HALF_UP);
    }

    public Butaca getButaca() {
        return butaca;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    @Override
    public String toString() {
        return butaca.getCodigo() + " - " + getTipo() + " - " + Formatos.moneda(getPrecio());
    }
}
