package cine.verificacion;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Entrada;
import cine.modelo.EntradaEstudiante;
import cine.modelo.EntradaGeneral;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.modelo.Reserva;
import cine.modelo.Sala;
import cine.modelo.TipoEntrada;
import cine.persistencia.AlmacenArchivoSerializado;
import cine.persistencia.AlmacenEnMemoria;
import cine.persistencia.EstadoCine;
import cine.servicio.ContextoCine;
import cine.servicio.DatosDemostracion;
import cine.servicio.Rol;
import cine.servicio.SeleccionButaca;
import cine.servicio.ServicioAcceso;
import cine.servicio.Servicios;
import cine.servicio.Validaciones;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

public class VerificacionCasos {
    private static final ZoneId ZONA = ZoneId.of("America/Argentina/Buenos_Aires");
    private int aprobados;
    private int fallidos;

    public static void main(String[] args) throws Exception {
        VerificacionCasos v = new VerificacionCasos();
        v.ejecutarTodo();
        System.exit(v.fallidos == 0 ? 0 : 1);
    }

    private void ejecutarTodo() throws Exception {
        Path carpeta = Files.createTempDirectory("cine-verificacion");
        Path archivo = carpeta.resolve("cine.dat");
        Clock reloj = Clock.fixed(Instant.parse("2026-12-01T13:00:00Z"), ZONA);
        LocalDate hoy = LocalDate.now(reloj);

        System.out.println("=== VERIFICACIÓN DEL SISTEMA DE RESERVAS ===");
        System.out.println("Fecha simulada: " + LocalDateTime.now(reloj));
        System.out.println("Archivo temporal: " + archivo);
        System.out.println();

        AlmacenArchivoSerializado almacen = new AlmacenArchivoSerializado(archivo);
        ContextoCine ctx = new ContextoCine(DatosDemostracion.crear(reloj), almacen, reloj);
        ctx.reemplazarEstado(ctx.getEstado());
        Servicios s = new Servicios(ctx);

        Funcion f1 = s.funciones().listarReservables().get(0);
        Funcion otraMismaSala = s.funciones().listarReservables().stream()
                .filter(f -> f.getSala().equals(f1.getSala()) && !f.equals(f1)).findFirst().orElseThrow();

        caso("1. Reserva de varias butacas", () -> {
            Reserva r = s.reservas().confirmar(f1.getId(), "33444555", "Carla Díaz", List.of(
                    new SeleccionButaca("F1", TipoEntrada.GENERAL),
                    new SeleccionButaca("F2", TipoEntrada.GENERAL),
                    new SeleccionButaca("F3", TipoEntrada.ESTUDIANTE)));
            verificar(r.getEntradas().size() == 3, "debería tener 3 entradas");
            verificar(s.reservas().butacasOcupadas(f1.getId()).containsAll(r.getButacas()), "las 3 deberían quedar ocupadas");
            return "Reserva " + r.getCodigo() + " con butacas " + r.getCodigosButacas() + ", total "
                    + r.getImporteTotal();
        });

        caso("2. Rechazo de una butaca ocupada", () -> {
            int antes = s.reservas().listar().size();
            String msg = esperarError(() -> s.reservas().confirmar(f1.getId(), "22333444", "Otro Cliente",
                    List.of(new SeleccionButaca("F1", TipoEntrada.GENERAL))));
            verificar(s.reservas().listar().size() == antes, "no debería crearse la reserva");
            return "Rechazada: " + msg;
        });

        caso("3. Misma ubicación en otra función", () -> {
            Reserva r = s.reservas().confirmar(otraMismaSala.getId(), "22333444", "Otro Cliente",
                    List.of(new SeleccionButaca("F1", TipoEntrada.GENERAL)));
            return "F1 reservada también para la función #" + otraMismaSala.getId() + " (" + r.getCodigo() + ")";
        });

        caso("4. Cancelación y reutilización de butacas", () -> {
            Reserva r = s.reservas().confirmar(f1.getId(), "11222333", "Juan Paz",
                    List.of(new SeleccionButaca("F6", TipoEntrada.GENERAL)));
            s.reservas().cancelar(r.getCodigo());
            verificar(!s.reservas().butacasOcupadas(f1.getId()).contains(
                    f1.getSala().getButaca("F6").orElseThrow()), "F6 debería quedar libre");
            String msgDoble = esperarError(() -> s.reservas().cancelar(r.getCodigo()));
            Reserva nueva = s.reservas().confirmar(f1.getId(), "44555666", "Sofía Luna",
                    List.of(new SeleccionButaca("F6", TipoEntrada.ESTUDIANTE)));
            Reserva historica = s.reservas().buscarPorCodigo(r.getCodigo()).orElseThrow();
            verificar(historica.getEntradas().size() == 1, "la cancelada conserva su historial");
            return r.getCodigo() + " cancelada (conserva historial; segunda cancelación rechazada: \"" + msgDoble
                    + "\"); H12 reutilizada en " + nueva.getCodigo();
        });

        caso("5. Rechazo de funciones superpuestas", () -> {
            LocalDateTime pisa = f1.getInicio().plusMinutes(60);
            String msg = esperarError(() -> s.funciones().programar(f1.getPelicula().getId(), f1.getSala().getId(),
                    pisa, new BigDecimal("9000")));
            Funcion ok = s.funciones().programar(f1.getPelicula().getId(), f1.getSala().getId(),
                    hoy.plusDays(5).atTime(15, 0), new BigDecimal("9000"));
            return "Rechazada: " + msg + " | Aceptada sin superposición: #" + ok.getId();
        });

        caso("6. Precios por polimorfismo", () -> {
            List<Entrada> entradas = s.reservas().cotizar(f1.getId(), List.of(
                    new SeleccionButaca("C1", TipoEntrada.GENERAL),
                    new SeleccionButaca("C2", TipoEntrada.ESTUDIANTE)));
            verificar(entradas.get(0) instanceof EntradaGeneral, "debería crear EntradaGeneral");
            verificar(entradas.get(1) instanceof EntradaEstudiante, "debería crear EntradaEstudiante");
            verificar(entradas.get(0).getPrecio().compareTo(new BigDecimal("9000")) == 0, "general = 9000");
            verificar(entradas.get(1).getPrecio().compareTo(new BigDecimal("6300")) == 0, "estudiante = 6300 (-30%)");
            verificar(Reserva.calcularTotal(entradas).compareTo(new BigDecimal("15300")) == 0, "total = 15300");
            return "General $" + entradas.get(0).getPrecio() + ", Estudiante $" + entradas.get(1).getPrecio()
                    + " (30% desc.), total $" + Reserva.calcularTotal(entradas);
        });

        caso("7. Importe confirmado se conserva si cambia el precio", () -> {
            Reserva r = s.reservas().confirmar(f1.getId(), "55666777", "Pablo Ríos",
                    List.of(new SeleccionButaca("E1", TipoEntrada.GENERAL)));
            s.funciones().modificarPrecio(f1.getId(), new BigDecimal("15000"));
            Reserva leida = s.reservas().buscarPorCodigo(r.getCodigo()).orElseThrow();
            verificar(leida.getImporteTotal().compareTo(new BigDecimal("9000")) == 0, "debería seguir en 9000");
            return "Función ahora a $15000; la reserva " + r.getCodigo() + " sigue en $" + leida.getImporteTotal();
        });

        caso("8. Exportación a CSV", () -> {
            int ocupadasAntes = s.reservas().butacasOcupadas(f1.getId()).size();
            Path csv = carpeta.resolve("reservas.csv");
            s.reservas().exportarCsv(s.reservas().listar(), csv);
            List<String> lineas = Files.readAllLines(csv, StandardCharsets.UTF_8);
            verificar(lineas.get(0).contains("codigo;estado"), "debería tener encabezado");
            verificar(lineas.size() == s.reservas().listar().size() + 1, "una línea por reserva");
            verificar(s.reservas().butacasOcupadas(f1.getId()).size() == ocupadasAntes, "no modifica disponibilidad");
            return csv.getFileName() + " con " + (lineas.size() - 1) + " reservas. Encabezado: "
                    + lineas.get(0).replace("﻿", "");
        });

        caso("9. Guardado y recuperación del estado completo (reinicio)", () -> {
            EstadoCine antes = ctx.getEstado();
            EstadoCine recuperado = new AlmacenArchivoSerializado(archivo).cargar();
            verificar(recuperado.getPeliculas().cantidad() == antes.getPeliculas().cantidad(), "películas");
            verificar(recuperado.getSalas().cantidad() == antes.getSalas().cantidad(), "salas");
            verificar(recuperado.getFunciones().cantidad() == antes.getFunciones().cantidad(), "funciones");
            verificar(recuperado.getClientes().cantidad() == antes.getClientes().cantidad(), "clientes");
            verificar(recuperado.getReservas().cantidad() == antes.getReservas().cantidad(), "reservas");
            Reserva r = recuperado.getReservas().listar().get(0);
            verificar(r.getFuncion() == recuperado.getFunciones().obtener(r.getFuncion().getId()),
                    "la reserva debe apuntar al mismo objeto Funcion del repositorio (relaciones recuperadas)");
            Servicios s2 = new Servicios(new ContextoCine(recuperado, new AlmacenArchivoSerializado(archivo), reloj));
            verificar(s2.reservas().butacasOcupadas(f1.getId()).equals(s.reservas().butacasOcupadas(f1.getId())),
                    "misma disponibilidad tras reiniciar");
            return "Recuperado: " + recuperado.getPeliculas().cantidad() + " películas, "
                    + recuperado.getSalas().cantidad() + " salas, " + recuperado.getFunciones().cantidad()
                    + " funciones, " + recuperado.getClientes().cantidad() + " clientes, "
                    + recuperado.getReservas().cantidad() + " reservas; relaciones y disponibilidad intactas";
        });

        caso("10. Datos incompletos o incorrectos (sin cierre)", () -> {
            int reservas = s.reservas().listar().size();
            StringBuilder sb = new StringBuilder();
            sb.append("\n      - DNI inválido: ").append(esperarError(() -> s.reservas().confirmar(f1.getId(), "12ab",
                    "Nombre", List.of(new SeleccionButaca("C5", TipoEntrada.GENERAL)))));
            sb.append("\n      - Sin butacas: ").append(esperarError(() -> s.reservas().confirmar(f1.getId(), "30111222",
                    "Nombre", List.of())));
            sb.append("\n      - Nombre vacío: ").append(esperarError(() -> s.reservas().confirmar(f1.getId(), "30111222",
                    " ", List.of(new SeleccionButaca("C5", TipoEntrada.GENERAL)))));
            sb.append("\n      - Butaca inexistente: ").append(esperarError(() -> s.reservas().confirmar(f1.getId(),
                    "30111222", "Nombre", List.of(new SeleccionButaca("Z99", TipoEntrada.GENERAL)))));
            sb.append("\n      - Duración 0: ").append(esperarError(() -> s.peliculas().registrar("Corto", 0, "")));
            sb.append("\n      - Título vacío: ").append(esperarError(() -> s.peliculas().registrar("", 90, "")));
            sb.append("\n      - Precio negativo: ").append(esperarError(() -> Validaciones.parsearPrecio("-5")));
            sb.append("\n      - Hora inválida: ").append(esperarError(() -> Validaciones.parsearHora("25:99")));
            sb.append("\n      - Función en el pasado: ").append(esperarError(() -> s.funciones().programar(
                    f1.getPelicula().getId(), f1.getSala().getId(), hoy.minusDays(1).atTime(20, 0), BigDecimal.TEN)));
            verificar(s.reservas().listar().size() == reservas, "no debería crearse ninguna reserva");
            return "Todos rechazados con mensaje claro y sin perder el estado:" + sb;
        });

        caso("Extra: no se reservan funciones que ya comenzaron", () -> {
            Clock despues = Clock.offset(reloj, Duration.ofDays(10));
            Servicios s3 = new Servicios(new ContextoCine(ctx.getEstado(), new AlmacenEnMemoria(), despues));
            return "Rechazada: " + esperarError(() -> s3.reservas().confirmar(f1.getId(), "30111222", "Nombre",
                    List.of(new SeleccionButaca("C6", TipoEntrada.GENERAL))));
        });

        caso("Extra: ingreso de usuario y de administrador", () -> {
            ServicioAcceso acceso = s.acceso();
            verificar(acceso.ingresar(Rol.USUARIO, "") == Rol.USUARIO, "usuario sin clave");
            verificar(acceso.ingresar(Rol.ADMINISTRADOR, "admin") == Rol.ADMINISTRADOR,
                    "admin con clave correcta");
            return "Usuario entra sin clave; admin con \"admin\"; clave incorrecta: "
                    + esperarError(() -> acceso.ingresar(Rol.ADMINISTRADOR, "1234"));
        });

        caso("Extra: dar de baja y de alta una función", () -> {
            Funcion f = s.funciones().programar(f1.getPelicula().getId(), f1.getSala().getId(),
                    hoy.plusDays(8).atTime(18, 0), new BigDecimal("8000"));
            s.funciones().desactivar(f.getId());
            verificar(s.funciones().listarReservables().stream().noneMatch(x -> x.equals(f)), "dada de baja no se reserva");
            s.funciones().reactivar(f.getId());
            verificar(s.funciones().listarReservables().stream().anyMatch(x -> x.equals(f)), "dada de alta vuelve");
            s.funciones().desactivar(f.getId());
            s.funciones().programar(f.getPelicula().getId(), f.getSala().getId(), f.getInicio(), new BigDecimal("8000"));
            String msg = esperarError(() -> s.funciones().reactivar(f.getId()));
            return "Baja y alta OK; alta rechazada si otra función ocupa el horario: " + msg;
        });

        caso("Extra: baja lógica protegida", () -> {
            Pelicula p = f1.getPelicula();
            Sala sala = f1.getSala();
            return "Película: " + esperarError(() -> s.peliculas().desactivar(p.getId()))
                    + " | Sala: " + esperarError(() -> s.salas().desactivar(sala.getId()))
                    + " | Función: " + esperarError(() -> s.funciones().desactivar(f1.getId()));
        });

        caso("Extra: si falla la escritura, no se anuncia el guardado y se deshace", () -> {
            Path bloqueo = carpeta.resolve("no-es-carpeta");
            Files.writeString(bloqueo, "x");
            Servicios sFalla = new Servicios(new ContextoCine(ctx.getEstado(),
                    new AlmacenArchivoSerializado(bloqueo.resolve("cine.dat")), reloj));
            int antes = sFalla.peliculas().listar(true).size();
            try {
                sFalla.peliculas().registrar("Película que no se guarda", 100, "Drama");
                throw new AssertionError("debería haber fallado la escritura");
            } catch (PersistenciaException e) {
                verificar(sFalla.peliculas().listar(true).size() == antes, "el alta debe deshacerse");
                return "PersistenciaException (no NegocioException): " + e.getMessage().split(":")[0] + "...";
            }
        });

        caso("Extra: archivo dañado se informa sin sobrescribirlo", () -> {
            Path danado = carpeta.resolve("danado.dat");
            Files.writeString(danado, "esto no es un objeto serializado");
            try {
                new AlmacenArchivoSerializado(danado).cargar();
                throw new AssertionError("debería fallar la lectura");
            } catch (PersistenciaException e) {
                verificar(Files.readString(danado).startsWith("esto no"), "el archivo no debe modificarse");
                return "PersistenciaException: archivo conservado intacto";
            }
        });

        System.out.println();
        System.out.println("=== RESULTADO: " + aprobados + " aprobados, " + fallidos + " fallidos ===");
    }

    @FunctionalInterface
    private interface Caso {
        String ejecutar() throws Exception;
    }

    @FunctionalInterface
    private interface Accion {
        void ejecutar() throws Exception;
    }

    private void caso(String nombre, Caso caso) {
        try {
            String detalle = caso.ejecutar();
            aprobados++;
            System.out.println("[OK]    " + nombre);
            System.out.println("        " + detalle);
        } catch (Throwable t) {
            fallidos++;
            System.out.println("[FALLA] " + nombre + " -> " + t);
        }
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static String esperarError(Accion accion) throws Exception {
        try {
            accion.ejecutar();
        } catch (NegocioException e) {
            return e.getMessage();
        }
        throw new AssertionError("se esperaba un error de negocio");
    }
}
