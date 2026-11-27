package cine.modelo;

import cine.excepciones.NegocioException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Objects;

public class Funcion implements Identificable<Integer>, Desactivable, Serializable {
    private static final long serialVersionUID = 1L;

    public static final BigDecimal PRECIO_MAXIMO = new BigDecimal("1000000");

    private final int id;
    private final Pelicula pelicula;
    private final Sala sala;
    private final LocalDateTime inicio;
    private BigDecimal precio;
    private boolean activo = true;

    public Funcion(int id, Pelicula pelicula, Sala sala, LocalDateTime inicio, BigDecimal precio)
            throws NegocioException {
        if (pelicula == null) {
            throw new NegocioException("La función debe tener una película.");
        }
        if (sala == null) {
            throw new NegocioException("La función debe tener una sala.");
        }
        if (inicio == null) {
            throw new NegocioException("La fecha y hora de la función son obligatorias.");
        }
        this.id = id;
        this.pelicula = pelicula;
        this.sala = sala;
        this.inicio = inicio.withSecond(0).withNano(0);
        cambiarPrecio(precio);
    }

    public final void cambiarPrecio(BigDecimal nuevoPrecio) throws NegocioException {
        if (nuevoPrecio == null || nuevoPrecio.signum() <= 0) {
            throw new NegocioException("El precio debe ser mayor a cero.");
        }
        if (nuevoPrecio.compareTo(PRECIO_MAXIMO) > 0) {
            throw new NegocioException("El precio no puede superar $" + PRECIO_MAXIMO + ".");
        }
        this.precio = nuevoPrecio.setScale(2, RoundingMode.HALF_UP);
    }

    public LocalDateTime getFin() {
        return inicio.plusMinutes(pelicula.getDuracionMinutos());
    }

    public boolean yaComenzo(LocalDateTime ahora) {
        return !ahora.isBefore(inicio);
    }

    public static boolean intervalosSeSuperponen(LocalDateTime inicioA, LocalDateTime finA,
                                                 LocalDateTime inicioB, LocalDateTime finB) {
        return inicioA.isBefore(finB) && inicioB.isBefore(finA);
    }

    public boolean seSuperponeCon(Sala otraSala, LocalDateTime otroInicio, LocalDateTime otroFin) {
        return activo && sala.equals(otraSala)
                && intervalosSeSuperponen(inicio, getFin(), otroInicio, otroFin);
    }

    @Override
    public Integer getId() {
        return id;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }

    public Sala getSala() {
        return sala;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    @Override
    public boolean isActivo() {
        return activo;
    }

    @Override
    public void desactivar() {
        activo = false;
    }

    @Override
    public void reactivar() {
        activo = true;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Funcion otra && id == otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return Formatos.FECHA_HORA.format(inicio) + " · " + pelicula.getTitulo() + " · " + sala.getNombre();
    }
}
