package cine.modelo;

import cine.excepciones.NegocioException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Sala implements Identificable<Integer>, Desactivable, Serializable {
    private static final long serialVersionUID = 1L;

    public static final int MAX_FILAS = 26;
    public static final int MAX_BUTACAS_POR_FILA = 30;

    private final int id;
    private String nombre;
    private final int cantidadFilas;
    private final int butacasPorFila;
    private final Map<String, Butaca> butacas = new LinkedHashMap<>();
    private boolean activo = true;

    public Sala(int id, String nombre, int cantidadFilas, int butacasPorFila) throws NegocioException {
        if (cantidadFilas < 1 || cantidadFilas > MAX_FILAS) {
            throw new NegocioException("La cantidad de filas debe estar entre 1 y " + MAX_FILAS + ".");
        }
        if (butacasPorFila < 1 || butacasPorFila > MAX_BUTACAS_POR_FILA) {
            throw new NegocioException("Las butacas por fila deben estar entre 1 y " + MAX_BUTACAS_POR_FILA + ".");
        }
        this.id = id;
        renombrar(nombre);
        this.cantidadFilas = cantidadFilas;
        this.butacasPorFila = butacasPorFila;
        for (int f = 1; f <= cantidadFilas; f++) {
            for (int n = 1; n <= butacasPorFila; n++) {
                Butaca b = new Butaca(id, f, n);
                butacas.put(b.getCodigo(), b);
            }
        }
    }

    public final void renombrar(String nuevoNombre) throws NegocioException {
        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new NegocioException("El nombre de la sala es obligatorio.");
        }
        this.nombre = nuevoNombre.trim();
    }

    public Optional<Butaca> getButaca(String codigo) {
        return Optional.ofNullable(codigo == null ? null : butacas.get(codigo.trim().toUpperCase()));
    }

    public Optional<Butaca> getButaca(int fila, int numero) {
        return getButaca(Butaca.letraDeFila(fila) + numero);
    }

    public boolean contiene(Butaca butaca) {
        return butaca != null && butaca.equals(butacas.get(butaca.getCodigo()));
    }

    public Collection<Butaca> getButacas() {
        return Collections.unmodifiableCollection(butacas.values());
    }

    public List<Butaca> getButacasDeFila(int fila) {
        List<Butaca> resultado = new ArrayList<>();
        for (int n = 1; n <= butacasPorFila; n++) {
            getButaca(fila, n).ifPresent(resultado::add);
        }
        return resultado;
    }

    public int getCapacidad() {
        return butacas.size();
    }

    @Override
    public Integer getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCantidadFilas() {
        return cantidadFilas;
    }

    public int getButacasPorFila() {
        return butacasPorFila;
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
        return this == o || (o instanceof Sala otra && id == otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre + " (" + getCapacidad() + " butacas)";
    }
}
