package cine.servicio;

import cine.excepciones.NegocioException;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public final class Validaciones {
    private Validaciones() {
    }

    public static int parsearEntero(String texto, String campo) throws NegocioException {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("El campo \"" + campo + "\" es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new NegocioException("El campo \"" + campo + "\" debe ser un número entero.");
        }
    }

    public static BigDecimal parsearPrecio(String texto) throws NegocioException {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("El precio es obligatorio.");
        }
        String t = texto.trim().replace("$", "").replace(" ", "");
        if (t.contains(",")) {
            t = t.replace(".", "").replace(',', '.');
        }
        try {
            BigDecimal precio = new BigDecimal(t);
            if (precio.signum() <= 0) {
                throw new NegocioException("El precio debe ser mayor a cero.");
            }
            return precio;
        } catch (NumberFormatException e) {
            throw new NegocioException("El precio debe ser un número (por ejemplo 9500 o 9500,50).");
        }
    }

    public static LocalTime parsearHora(String texto) throws NegocioException {
        if (texto == null || texto.isBlank()) {
            throw new NegocioException("La hora es obligatoria (formato HH:mm).");
        }
        String t = texto.trim();
        if (t.matches("\\d:\\d{2}")) {
            t = "0" + t;
        }
        try {
            return LocalTime.parse(t);
        } catch (DateTimeParseException e) {
            throw new NegocioException("La hora debe tener el formato HH:mm, por ejemplo 20:30.");
        }
    }
}
