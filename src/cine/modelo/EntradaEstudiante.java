package cine.modelo;

import java.math.BigDecimal;

public class EntradaEstudiante extends Entrada {
    private static final long serialVersionUID = 1L;

    public static final BigDecimal PORCENTAJE_DESCUENTO = new BigDecimal("30");

    public EntradaEstudiante(Butaca butaca, BigDecimal precioBase) {
        super(butaca, precioBase);
    }

    @Override
    protected BigDecimal aplicarRegla(BigDecimal base) {
        BigDecimal factor = BigDecimal.valueOf(100).subtract(PORCENTAJE_DESCUENTO).movePointLeft(2);
        return base.multiply(factor);
    }

    @Override
    public TipoEntrada getTipo() {
        return TipoEntrada.ESTUDIANTE;
    }
}
