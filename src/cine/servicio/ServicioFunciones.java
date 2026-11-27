package cine.servicio;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.modelo.Sala;
import cine.persistencia.EstadoCine;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ServicioFunciones extends ServicioBase {
    public ServicioFunciones(ContextoCine contexto) {
        super(contexto);
    }

    public List<Funcion> listar(boolean incluirInactivas) {
        List<Funcion> lista = incluirInactivas
                ? estado().getFunciones().listar()
                : estado().getFunciones().filtrar(Funcion::isActivo);
        lista.sort(Comparator.comparing(Funcion::getInicio));
        return lista;
    }

    public List<Funcion> listarReservables() {
        LocalDateTime ahora = ahora();
        List<Funcion> lista = estado().getFunciones().filtrar(f -> f.isActivo() && !f.yaComenzo(ahora));
        lista.sort(Comparator.comparing(Funcion::getInicio));
        return lista;
    }

    public List<Funcion> buscarCartelera(String textoPelicula, LocalDate fecha, boolean incluirPasadas) {
        LocalDateTime ahora = ahora();
        String texto = textoPelicula == null ? "" : textoPelicula.trim().toLowerCase(Locale.ROOT);
        List<Funcion> lista = estado().getFunciones().filtrar(f -> f.isActivo()
                && (incluirPasadas || !f.yaComenzo(ahora))
                && (texto.isEmpty() || f.getPelicula().getTitulo().toLowerCase(Locale.ROOT).contains(texto))
                && (fecha == null || f.getInicio().toLocalDate().equals(fecha)));
        lista.sort(Comparator.comparing(Funcion::getInicio));
        return lista;
    }

    public List<Pelicula> peliculasEnCartelera(String textoPelicula, LocalDate fecha) {
        Map<Integer, Pelicula> peliculas = new LinkedHashMap<>();
        for (Funcion f : buscarCartelera(textoPelicula, fecha, false)) {
            peliculas.putIfAbsent(f.getPelicula().getId(), f.getPelicula());
        }
        List<Pelicula> lista = new ArrayList<>(peliculas.values());
        lista.sort(Comparator.comparing(Pelicula::getTitulo, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    public List<Funcion> funcionesDePelicula(int peliculaId, LocalDate fecha) {
        LocalDateTime ahora = ahora();
        List<Funcion> lista = estado().getFunciones().filtrar(f -> f.isActivo() && !f.yaComenzo(ahora)
                && f.getPelicula().getId() == peliculaId
                && (fecha == null || f.getInicio().toLocalDate().equals(fecha)));
        lista.sort(Comparator.comparing(Funcion::getInicio));
        return lista;
    }

    public Funcion programar(int peliculaId, int salaId, LocalDateTime inicio, BigDecimal precio)
            throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> programarEn(estado, estado.getPeliculas().obtener(peliculaId),
                estado.getSalas().obtener(salaId), inicio, precio));
    }

    private Funcion programarEn(EstadoCine estado, Pelicula pelicula, Sala sala, LocalDateTime inicio,
                                BigDecimal precio) throws NegocioException {
        if (!pelicula.isActivo()) {
            throw new NegocioException("La película \"" + pelicula.getTitulo() + "\" está dada de baja.");
        }
        if (!sala.isActivo()) {
            throw new NegocioException(sala.getNombre() + " está dada de baja.");
        }
        if (inicio == null) {
            throw new NegocioException("La fecha y la hora son obligatorias.");
        }
        if (!inicio.isAfter(ahora())) {
            throw new NegocioException("La función debe programarse para una fecha y hora futuras.");
        }
        LocalDateTime fin = inicio.plusMinutes(pelicula.getDuracionMinutos());
        for (Funcion otra : estado.getFunciones().listar()) {
            if (otra.seSuperponeCon(sala, inicio, fin)) {
                throw new NegocioException("La sala ya tiene una función entre las " + Formatos.HORA.format(otra.getInicio())
                        + " y las " + Formatos.HORA.format(otra.getFin()) + " (\"" + otra.getPelicula().getTitulo()
                        + "\", " + Formatos.FECHA.format(otra.getInicio()) + ").");
            }
        }
        Funcion f = new Funcion(estado.siguienteIdFuncion(), pelicula, sala, inicio, precio);
        estado.getFunciones().agregar(f);
        return f;
    }

    public Funcion modificarPrecio(int funcionId, BigDecimal nuevoPrecio) throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> {
            Funcion f = estado.getFunciones().obtener(funcionId);
            if (!f.isActivo()) {
                throw new NegocioException("La función está dada de baja.");
            }
            f.cambiarPrecio(nuevoPrecio);
            return f;
        });
    }

    public void desactivar(int funcionId) throws NegocioException, PersistenciaException {
        contexto.ejecutarYGuardar(estado -> {
            Funcion f = estado.getFunciones().obtener(funcionId);
            if (!f.isActivo()) {
                throw new NegocioException("La función ya está dada de baja.");
            }
            int activas = estado.getReservas().filtrar(r -> r.isActiva() && r.getFuncion().equals(f)).size();
            if (activas > 0 && !f.yaComenzo(ahora())) {
                throw new NegocioException("La función tiene " + activas
                        + " reserva(s) confirmada(s). Hay que cancelarlas antes de darla de baja.");
            }
            f.desactivar();
            return null;
        });
    }

    public void reactivar(int funcionId) throws NegocioException, PersistenciaException {
        contexto.ejecutarYGuardar(estado -> {
            Funcion f = estado.getFunciones().obtener(funcionId);
            if (f.isActivo()) {
                throw new NegocioException("La función ya está dada de alta.");
            }
            if (f.yaComenzo(ahora())) {
                throw new NegocioException("La función ya pasó: no se puede dar de alta.");
            }
            if (!f.getPelicula().isActivo()) {
                throw new NegocioException("La película \"" + f.getPelicula().getTitulo()
                        + "\" está dada de baja. Primero hay que darla de alta en Películas.");
            }
            if (!f.getSala().isActivo()) {
                throw new NegocioException(f.getSala().getNombre() + " está dada de baja. Primero hay que darla de alta en Salas.");
            }
            for (Funcion otra : estado.getFunciones().listar()) {
                if (!otra.equals(f) && otra.seSuperponeCon(f.getSala(), f.getInicio(), f.getFin())) {
                    throw new NegocioException("No se puede dar de alta: la sala ya tiene una función entre las "
                            + Formatos.HORA.format(otra.getInicio()) + " y las " + Formatos.HORA.format(otra.getFin())
                            + " (\"" + otra.getPelicula().getTitulo() + "\").");
                }
            }
            f.reactivar();
            return null;
        });
    }

    public List<Funcion> listarParaAdministrar() {
        LocalDateTime ahora = ahora();
        List<Funcion> lista = estado().getFunciones().filtrar(f -> !f.yaComenzo(ahora));
        lista.sort(Comparator.comparing(Funcion::getInicio));
        return lista;
    }
}
