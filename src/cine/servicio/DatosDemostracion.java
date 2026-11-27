package cine.servicio;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.modelo.Sala;
import cine.modelo.TipoEntrada;
import cine.persistencia.AlmacenEnMemoria;
import cine.persistencia.EstadoCine;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public final class DatosDemostracion {
    private DatosDemostracion() {
    }

    public static EstadoCine crear(Clock reloj) {
        try {
            Servicios s = new Servicios(new ContextoCine(new EstadoCine(), new AlmacenEnMemoria(), reloj));

            Sala sala1 = s.salas().registrar("Sala 1", 6, 6);
            Sala sala2 = s.salas().registrar("Sala 2", 6, 6);
            Sala sala3 = s.salas().registrar("Sala 3", 6, 6);

            Pelicula faro = s.peliculas().registrar("El último faro", 110, "Drama");
            Pelicula galaxia = s.peliculas().registrar("Galaxia Sur", 128, "Ciencia ficción");
            Pelicula subte = s.peliculas().registrar("Risas en el subte", 95, "Comedia");
            Pelicula bosque = s.peliculas().registrar("La casa del bosque", 102, "Terror");
            Pelicula archivo = s.peliculas().registrar("Clásico de archivo", 90, "Clásico");
            s.peliculas().desactivar(archivo.getId());

            LocalDate manana = LocalDate.now(reloj).plusDays(1);
            LocalDate pasado = manana.plusDays(1);
            BigDecimal comun = new BigDecimal("9000");
            BigDecimal premium = new BigDecimal("12500");

            Funcion f1 = programar(s, galaxia, sala1, manana, "15:00", comun);
            programar(s, faro, sala1, manana, "18:00", comun);
            Funcion f3 = programar(s, bosque, sala1, manana, "21:00", comun);
            Funcion f4 = programar(s, subte, sala2, manana, "16:00", comun);
            programar(s, galaxia, sala2, manana, "18:30", comun);
            programar(s, subte, sala2, manana, "21:30", comun);
            Funcion f7 = programar(s, faro, sala3, manana, "20:00", premium);
            programar(s, galaxia, sala1, pasado, "15:00", comun);
            programar(s, subte, sala1, pasado, "18:00", comun);
            programar(s, bosque, sala2, pasado, "22:00", comun);
            programar(s, faro, sala3, pasado, "17:00", premium);
            programar(s, galaxia, sala3, pasado, "20:30", premium);

            ServicioReservas r = s.reservas();
            r.confirmar(f1.getId(), "30123456", "Ana Gómez", List.of(
                    new SeleccionButaca("D3", TipoEntrada.GENERAL),
                    new SeleccionButaca("D4", TipoEntrada.GENERAL),
                    new SeleccionButaca("D5", TipoEntrada.ESTUDIANTE)));
            r.confirmar(f1.getId(), "40111222", "Lucas Pérez", List.of(
                    new SeleccionButaca("A1", TipoEntrada.ESTUDIANTE),
                    new SeleccionButaca("A2", TipoEntrada.ESTUDIANTE)));
            r.confirmar(f3.getId(), "30123456", "Ana Gómez", List.of(
                    new SeleccionButaca("D5", TipoEntrada.GENERAL)));
            r.confirmar(f4.getId(), "28999000", "Marta Ruiz", List.of(
                    new SeleccionButaca("C3", TipoEntrada.GENERAL),
                    new SeleccionButaca("C4", TipoEntrada.GENERAL)));
            String cancelada = r.confirmar(f7.getId(), "35555666", "Diego Sosa", List.of(
                    new SeleccionButaca("B4", TipoEntrada.GENERAL))).getCodigo();
            r.cancelar(cancelada);

            return s.contexto().getEstado();
        } catch (NegocioException | PersistenciaException e) {
            throw new IllegalStateException("Los datos de demostración no son válidos: " + e.getMessage(), e);
        }
    }

    private static Funcion programar(Servicios s, Pelicula p, Sala sala, LocalDate dia, String hora,
                                     BigDecimal precio) throws NegocioException, PersistenciaException {
        return s.funciones().programar(p.getId(), sala.getId(), dia.atTime(LocalTime.parse(hora)), precio);
    }
}
