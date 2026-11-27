package cine.servicio;

import cine.persistencia.EstadoCine;
import java.time.LocalDateTime;

public abstract class ServicioBase {
    protected final ContextoCine contexto;

    protected ServicioBase(ContextoCine contexto) {
        this.contexto = contexto;
    }

    protected EstadoCine estado() {
        return contexto.getEstado();
    }

    protected LocalDateTime ahora() {
        return contexto.ahora();
    }
}
