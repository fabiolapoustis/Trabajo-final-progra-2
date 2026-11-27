package cine.modelo;

import cine.excepciones.NegocioException;
import java.io.Serializable;
import java.util.Objects;
import java.util.regex.Pattern;

public class Cliente implements Identificable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private static final Pattern PATRON_DNI = Pattern.compile("\\d{7,8}");

    private final String dni;
    private String nombre;

    public Cliente(String dni, String nombre) throws NegocioException {
        this.dni = normalizarDni(dni);
        actualizarNombre(nombre);
    }

    public static String normalizarDni(String dni) throws NegocioException {
        if (dni == null || dni.isBlank()) {
            throw new NegocioException("El DNI del cliente es obligatorio.");
        }
        String limpio = dni.replace(".", "").replace(" ", "").trim();
        if (!PATRON_DNI.matcher(limpio).matches()) {
            throw new NegocioException("El DNI debe tener 7 u 8 dígitos (sin letras).");
        }
        return limpio;
    }

    public final void actualizarNombre(String nombre) throws NegocioException {
        if (nombre == null || nombre.isBlank()) {
            throw new NegocioException("El nombre del cliente es obligatorio.");
        }
        if (nombre.trim().length() < 2) {
            throw new NegocioException("El nombre del cliente es demasiado corto.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public String getId() {
        return dni;
    }

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Cliente c && dni.equals(c.dni));
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni);
    }

    @Override
    public String toString() {
        return nombre + " (DNI " + dni + ")";
    }
}
