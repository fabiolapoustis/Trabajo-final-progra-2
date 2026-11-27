package cine.persistencia;

import cine.excepciones.PersistenciaException;

public interface AlmacenEstado {
    boolean existe();

    EstadoCine cargar() throws PersistenciaException;

    void guardar(EstadoCine estado) throws PersistenciaException;

    String descripcion();
}
