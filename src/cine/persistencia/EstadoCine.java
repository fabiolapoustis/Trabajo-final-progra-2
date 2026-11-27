package cine.persistencia;

import cine.modelo.Cliente;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.modelo.Reserva;
import cine.modelo.Sala;
import java.io.Serializable;

public class EstadoCine implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Repositorio<Integer, Pelicula> peliculas = new Repositorio<>("una película");
    private final Repositorio<Integer, Sala> salas = new Repositorio<>("una sala");
    private final Repositorio<Integer, Funcion> funciones = new Repositorio<>("una función");
    private final Repositorio<String, Cliente> clientes = new Repositorio<>("un cliente");
    private final Repositorio<String, Reserva> reservas = new Repositorio<>("una reserva");

    private int ultimoIdPelicula;
    private int ultimoIdSala;
    private int ultimoIdFuncion;
    private int ultimoNumeroReserva;

    public Repositorio<Integer, Pelicula> getPeliculas() {
        return peliculas;
    }

    public Repositorio<Integer, Sala> getSalas() {
        return salas;
    }

    public Repositorio<Integer, Funcion> getFunciones() {
        return funciones;
    }

    public Repositorio<String, Cliente> getClientes() {
        return clientes;
    }

    public Repositorio<String, Reserva> getReservas() {
        return reservas;
    }

    public int siguienteIdPelicula() {
        return ++ultimoIdPelicula;
    }

    public int siguienteIdSala() {
        return ++ultimoIdSala;
    }

    public int siguienteIdFuncion() {
        return ++ultimoIdFuncion;
    }

    public String siguienteCodigoReserva() {
        return String.format("R-%05d", ++ultimoNumeroReserva);
    }
}
