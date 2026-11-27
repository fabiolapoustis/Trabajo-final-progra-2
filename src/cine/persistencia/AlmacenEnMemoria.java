package cine.persistencia;

import cine.excepciones.PersistenciaException;

public class AlmacenEnMemoria implements AlmacenEstado {
    private byte[] copia;

    @Override
    public boolean existe() {
        return copia != null;
    }

    @Override
    public EstadoCine cargar() throws PersistenciaException {
        if (copia == null) {
            throw new PersistenciaException("No hay datos guardados en memoria.");
        }
        return Serializacion.desdeBytes(copia);
    }

    @Override
    public void guardar(EstadoCine estado) throws PersistenciaException {
        copia = Serializacion.aBytes(estado);
    }

    @Override
    public String descripcion() {
        return "memoria (sin archivo)";
    }
}
