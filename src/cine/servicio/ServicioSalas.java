package cine.servicio;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Sala;
import cine.persistencia.EstadoCine;
import java.time.LocalDateTime;
import java.util.List;

public class ServicioSalas extends ServicioBase {
    public ServicioSalas(ContextoCine contexto) {
        super(contexto);
    }

    public List<Sala> listar(boolean incluirInactivas) {
        return incluirInactivas ? estado().getSalas().listar() : estado().getSalas().filtrar(Sala::isActivo);
    }

    public Sala registrar(String nombre, int filas, int butacasPorFila) throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> {
            validarNombreUnico(estado, nombre, null);
            Sala s = new Sala(estado.siguienteIdSala(), nombre, filas, butacasPorFila);
            estado.getSalas().agregar(s);
            return s;
        });
    }

    public Sala renombrar(int id, String nombre) throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> {
            Sala s = estado.getSalas().obtener(id);
            validarNombreUnico(estado, nombre, s);
            s.renombrar(nombre);
            return s;
        });
    }

    public void desactivar(int id) throws NegocioException, PersistenciaException {
        contexto.ejecutarYGuardar(estado -> {
            Sala s = estado.getSalas().obtener(id);
            if (!s.isActivo()) {
                throw new NegocioException("La sala ya está dada de baja.");
            }
            LocalDateTime ahora = ahora();
            int futuras = estado.getFunciones().filtrar(f -> f.isActivo() && f.getSala().equals(s)
                    && !f.yaComenzo(ahora)).size();
            if (futuras > 0) {
                throw new NegocioException("No se puede dar de baja " + s.getNombre() + ": tiene " + futuras
                        + " función(es) programada(s). Primero hay que dar de baja esas funciones.");
            }
            s.desactivar();
            return null;
        });
    }

    public void reactivar(int id) throws NegocioException, PersistenciaException {
        contexto.ejecutarYGuardar(estado -> {
            Sala s = estado.getSalas().obtener(id);
            if (s.isActivo()) {
                throw new NegocioException("La sala ya está dada de alta.");
            }
            s.reactivar();
            return null;
        });
    }

    private void validarNombreUnico(EstadoCine estado, String nombre, Sala excluida) throws NegocioException {
        if (nombre == null) {
            return;
        }
        String buscado = nombre.trim();
        boolean repetido = !estado.getSalas().filtrar(s -> !s.equals(excluida)
                && s.getNombre().equalsIgnoreCase(buscado)).isEmpty();
        if (repetido) {
            throw new NegocioException("Ya existe una sala llamada \"" + buscado + "\".");
        }
    }
}
