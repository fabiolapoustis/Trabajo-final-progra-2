package cine.persistencia;

import cine.excepciones.NegocioException;
import cine.modelo.Identificable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class Repositorio<K, T extends Identificable<K>> implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nombreEntidad;
    private final Map<K, T> elementos = new LinkedHashMap<>();

    public Repositorio(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
    }

    public void agregar(T elemento) throws NegocioException {
        if (elementos.containsKey(elemento.getId())) {
            throw new NegocioException("Ya existe " + nombreEntidad + " con identificador " + elemento.getId() + ".");
        }
        elementos.put(elemento.getId(), elemento);
    }

    public Optional<T> buscar(K id) {
        return Optional.ofNullable(id == null ? null : elementos.get(id));
    }

    public T obtener(K id) throws NegocioException {
        T elemento = id == null ? null : elementos.get(id);
        if (elemento == null) {
            throw new NegocioException("No existe " + nombreEntidad + " con identificador " + id + ".");
        }
        return elemento;
    }

    public boolean existe(K id) {
        return elementos.containsKey(id);
    }

    public List<T> listar() {
        return new ArrayList<>(elementos.values());
    }

    public List<T> filtrar(Predicate<? super T> condicion) {
        List<T> resultado = new ArrayList<>();
        for (T e : elementos.values()) {
            if (condicion.test(e)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public int cantidad() {
        return elementos.size();
    }
}
