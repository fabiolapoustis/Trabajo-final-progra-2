package cine.modelo;

import java.math.BigDecimal;

public enum TipoEntrada {
    GENERAL("General"),
    ESTUDIANTE("Estudiante");

    private final String descripcion;

    TipoEntrada(String descripcion) {
        this.descripcion = descripcion;
    }

    public Entrada crearEntrada(Butaca butaca, BigDecimal precioBase) {
        return switch (this) {
            case GENERAL -> new EntradaGeneral(butaca, precioBase);
            case ESTUDIANTE -> new EntradaEstudiante(butaca, precioBase);
        };
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
