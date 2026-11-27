package cine.modelo;

import java.math.BigDecimal;

public class EntradaGeneral extends Entrada {
    private static final long serialVersionUID = 1L;

    public EntradaGeneral(Butaca butaca, BigDecimal precioBase) {
        super(butaca, precioBase);
    }

    @Override
    protected BigDecimal aplicarRegla(BigDecimal base) {
        return base;
    }

    @Override
    public TipoEntrada getTipo() {
        return TipoEntrada.GENERAL;
    }
}
