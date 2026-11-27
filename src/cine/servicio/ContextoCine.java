package cine.servicio;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.persistencia.AlmacenEstado;
import cine.persistencia.EstadoCine;
import cine.persistencia.Serializacion;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Objects;

public class ContextoCine {
    private EstadoCine estado;
    private final AlmacenEstado almacen;
    private final Clock reloj;

    public ContextoCine(EstadoCine estado, AlmacenEstado almacen, Clock reloj) {
        this.estado = Objects.requireNonNull(estado);
        this.almacen = Objects.requireNonNull(almacen);
        this.reloj = Objects.requireNonNull(reloj);
    }

    public <R> R ejecutarYGuardar(OperacionCine<R> operacion) throws NegocioException, PersistenciaException {
        byte[] respaldo = Serializacion.aBytes(estado);
        R resultado;
        try {
            resultado = operacion.ejecutar(estado);
        } catch (NegocioException | RuntimeException e) {
            estado = Serializacion.desdeBytes(respaldo);
            throw e;
        }
        try {
            almacen.guardar(estado);
        } catch (PersistenciaException e) {
            estado = Serializacion.desdeBytes(respaldo);
            throw e;
        }
        return resultado;
    }

    public void reemplazarEstado(EstadoCine nuevo) throws PersistenciaException {
        almacen.guardar(nuevo);
        estado = nuevo;
    }

    public EstadoCine getEstado() {
        return estado;
    }

    public AlmacenEstado getAlmacen() {
        return almacen;
    }

    public LocalDateTime ahora() {
        return LocalDateTime.now(reloj).withSecond(0).withNano(0);
    }
}
