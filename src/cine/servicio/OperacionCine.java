package cine.servicio;

import cine.excepciones.NegocioException;
import cine.persistencia.EstadoCine;

@FunctionalInterface
public interface OperacionCine<R> {
    R ejecutar(EstadoCine estado) throws NegocioException;
}
