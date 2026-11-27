package cine.modelo;

import cine.excepciones.NegocioException;
import java.io.Serializable;
import java.util.Objects;

public class Pelicula implements Identificable<Integer>, Desactivable, Serializable {
    private static final long serialVersionUID = 1L;

    public static final int DURACION_MINIMA = 1;
    public static final int DURACION_MAXIMA = 600;
    public static final int LARGO_MAXIMO_TITULO = 100;

    private final int id;
    private String titulo;
    private int duracionMinutos;
    private String genero;
    private boolean activo = true;

    public Pelicula(int id, String titulo, int duracionMinutos, String genero) throws NegocioException {
        this.id = id;
        actualizarDatos(titulo, duracionMinutos, genero);
    }

    public final void actualizarDatos(String titulo, int duracionMinutos, String genero) throws NegocioException {
        if (titulo == null || titulo.isBlank()) {
            throw new NegocioException("El título de la película es obligatorio.");
        }
        if (titulo.trim().length() > LARGO_MAXIMO_TITULO) {
            throw new NegocioException("El título no puede superar los " + LARGO_MAXIMO_TITULO + " caracteres.");
        }
        if (duracionMinutos < DURACION_MINIMA || duracionMinutos > DURACION_MAXIMA) {
            throw new NegocioException("La duración debe estar entre " + DURACION_MINIMA + " y "
                    + DURACION_MAXIMA + " minutos.");
        }
        this.titulo = titulo.trim();
        this.duracionMinutos = duracionMinutos;
        this.genero = (genero == null || genero.isBlank()) ? "Sin especificar" : genero.trim();
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public String getGenero() {
        return genero;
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
        return this == o || (o instanceof Pelicula otra && id == otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return titulo + " (" + duracionMinutos + " min)";
    }
}
