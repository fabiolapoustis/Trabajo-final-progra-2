package cine.servicio;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.persistencia.EstadoCine;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class ServicioPeliculas extends ServicioBase {
    public ServicioPeliculas(ContextoCine contexto) {
        super(contexto);
    }

    public List<Pelicula> listar(boolean incluirInactivas) {
        List<Pelicula> lista = incluirInactivas
                ? estado().getPeliculas().listar()
                : estado().getPeliculas().filtrar(Pelicula::isActivo);
        lista.sort(Comparator.comparing(Pelicula::getTitulo, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    public Pelicula registrar(String titulo, int duracionMinutos, String genero)
            throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> {
            validarTituloUnico(estado, titulo, null);
            Pelicula p = new Pelicula(estado.siguienteIdPelicula(), titulo, duracionMinutos, genero);
            estado.getPeliculas().agregar(p);
            return p;
        });
    }

    public Pelicula modificar(int id, String titulo, int duracionMinutos, String genero)
            throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> {
            Pelicula p = estado.getPeliculas().obtener(id);
            validarTituloUnico(estado, titulo, p);
            if (duracionMinutos != p.getDuracionMinutos()) {
                validarNuevaDuracionSinSuperposiciones(estado, p, duracionMinutos);
            }
            p.actualizarDatos(titulo, duracionMinutos, genero);
            return p;
        });
    }

    public void desactivar(int id) throws NegocioException, PersistenciaException {
        contexto.ejecutarYGuardar(estado -> {
            Pelicula p = estado.getPeliculas().obtener(id);
            if (!p.isActivo()) {
                throw new NegocioException("La película ya está dada de baja.");
            }
            LocalDateTime ahora = ahora();
            long futuras = estado.getFunciones().filtrar(f -> f.isActivo() && f.getPelicula().equals(p)
                    && !f.yaComenzo(ahora)).size();
            if (futuras > 0) {
                throw new NegocioException("No se puede dar de baja \"" + p.getTitulo() + "\": tiene " + futuras
                        + " función(es) programada(s). Primero hay que dar de baja esas funciones.");
            }
            p.desactivar();
            return null;
        });
    }

    public void reactivar(int id) throws NegocioException, PersistenciaException {
        contexto.ejecutarYGuardar(estado -> {
            Pelicula p = estado.getPeliculas().obtener(id);
            if (p.isActivo()) {
                throw new NegocioException("La película ya está dada de alta.");
            }
            validarTituloUnico(estado, p.getTitulo(), p);
            p.reactivar();
            return null;
        });
    }

    private void validarTituloUnico(EstadoCine estado, String titulo, Pelicula excluida) throws NegocioException {
        if (titulo == null) {
            return;
        }
        String buscado = titulo.trim();
        boolean repetido = !estado.getPeliculas().filtrar(p -> p.isActivo() && !p.equals(excluida)
                && p.getTitulo().equalsIgnoreCase(buscado)).isEmpty();
        if (repetido) {
            throw new NegocioException("Ya existe una película activa con el título \"" + buscado + "\".");
        }
    }

    private void validarNuevaDuracionSinSuperposiciones(EstadoCine estado, Pelicula p, int nuevaDuracion)
            throws NegocioException {
        List<Funcion> activas = estado.getFunciones().filtrar(Funcion::isActivo);
        for (Funcion f : activas) {
            if (!f.getPelicula().equals(p)) {
                continue;
            }
            LocalDateTime nuevoFin = f.getInicio().plusMinutes(nuevaDuracion);
            for (Funcion otra : activas) {
                if (otra.equals(f) || !otra.getSala().equals(f.getSala())) {
                    continue;
                }
                LocalDateTime finOtra = otra.getPelicula().equals(p)
                        ? otra.getInicio().plusMinutes(nuevaDuracion) : otra.getFin();
                if (Funcion.intervalosSeSuperponen(f.getInicio(), nuevoFin, otra.getInicio(), finOtra)) {
                    throw new NegocioException("Con " + nuevaDuracion + " minutos, la función #" + f.getId()
                            + " se superpondría con la función #" + otra.getId() + " en "
                            + f.getSala().getNombre() + ".");
                }
            }
        }
    }
}
