package cine.servicio;

public class Servicios {
    private final ContextoCine contexto;
    private final ServicioPeliculas peliculas;
    private final ServicioSalas salas;
    private final ServicioFunciones funciones;
    private final ServicioReservas reservas;
    private final ServicioAcceso acceso = new ServicioAcceso();

    public Servicios(ContextoCine contexto) {
        this.contexto = contexto;
        this.peliculas = new ServicioPeliculas(contexto);
        this.salas = new ServicioSalas(contexto);
        this.funciones = new ServicioFunciones(contexto);
        this.reservas = new ServicioReservas(contexto);
    }

    public ContextoCine contexto() {
        return contexto;
    }

    public ServicioPeliculas peliculas() {
        return peliculas;
    }

    public ServicioSalas salas() {
        return salas;
    }

    public ServicioFunciones funciones() {
        return funciones;
    }

    public ServicioReservas reservas() {
        return reservas;
    }

    public ServicioAcceso acceso() {
        return acceso;
    }
}
