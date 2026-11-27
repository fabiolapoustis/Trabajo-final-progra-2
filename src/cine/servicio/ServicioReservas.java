package cine.servicio;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Butaca;
import cine.modelo.Cliente;
import cine.modelo.Entrada;
import cine.modelo.Funcion;
import cine.modelo.Reserva;
import cine.persistencia.EstadoCine;
import cine.persistencia.ExportadorCsv;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class ServicioReservas extends ServicioBase {
    public ServicioReservas(ContextoCine contexto) {
        super(contexto);
    }

    public Set<Butaca> butacasOcupadas(int funcionId) {
        return butacasOcupadas(estado(), funcionId);
    }

    private Set<Butaca> butacasOcupadas(EstadoCine estado, int funcionId) {
        Set<Butaca> ocupadas = new HashSet<>();
        for (Reserva r : estado.getReservas().filtrar(res -> res.isActiva() && res.getFuncion().getId() == funcionId)) {
            ocupadas.addAll(r.getButacas());
        }
        return ocupadas;
    }

    public int contarDisponibles(Funcion f) {
        return f.getSala().getCapacidad() - butacasOcupadas(f.getId()).size();
    }

    public Funcion obtenerFuncion(int funcionId) throws NegocioException {
        return estado().getFunciones().obtener(funcionId);
    }

    public List<Entrada> cotizar(int funcionId, List<SeleccionButaca> selecciones) throws NegocioException {
        Funcion f = estado().getFunciones().obtener(funcionId);
        return crearEntradas(f, selecciones, Set.of());
    }

    public Reserva confirmar(int funcionId, String dni, String nombre, List<SeleccionButaca> selecciones)
            throws NegocioException, PersistenciaException {
        return contexto.ejecutarYGuardar(estado -> {
            Funcion f = estado.getFunciones().obtener(funcionId);
            if (!f.isActivo()) {
                throw new NegocioException("La función seleccionada fue dada de baja.");
            }
            if (f.yaComenzo(ahora())) {
                throw new NegocioException("La función ya comenzó: no admite reservas.");
            }
            List<Entrada> entradas = crearEntradas(f, selecciones, butacasOcupadas(estado, funcionId));
            Cliente cliente = registrarOActualizarCliente(estado, dni, nombre);
            Reserva r = new Reserva(estado.siguienteCodigoReserva(), cliente, f, entradas, ahora());
            estado.getReservas().agregar(r);
            return r;
        });
    }

    public Reserva cancelar(String codigo) throws NegocioException, PersistenciaException {
        String normalizado = normalizarCodigo(codigo);
        return contexto.ejecutarYGuardar(estado -> {
            Reserva r = estado.getReservas().obtener(normalizado);
            r.cancelar(ahora());
            return r;
        });
    }

    public Optional<Reserva> buscarPorCodigo(String codigo) throws NegocioException {
        return estado().getReservas().buscar(normalizarCodigo(codigo));
    }

    public List<Reserva> buscarPorCliente(String dni) throws NegocioException {
        String limpio = Cliente.normalizarDni(dni);
        List<Reserva> lista = estado().getReservas().filtrar(r -> r.getCliente().getDni().equals(limpio));
        lista.sort(Comparator.comparing(Reserva::getCodigo).reversed());
        return lista;
    }

    public void validarDatosCliente(String dni, String nombre) throws NegocioException {
        new Cliente(dni, nombre);
    }

    public Optional<Cliente> buscarCliente(String dni) {
        try {
            return estado().getClientes().buscar(Cliente.normalizarDni(dni));
        } catch (NegocioException e) {
            return Optional.empty();
        }
    }

    public List<Reserva> listar() {
        List<Reserva> lista = estado().getReservas().listar();
        lista.sort(Comparator.comparing(Reserva::getCodigo).reversed());
        return lista;
    }

    public void exportarCsv(List<Reserva> reservas, Path destino) throws PersistenciaException {
        new ExportadorCsv().exportar(reservas, destino);
    }

    public static String normalizarCodigo(String codigo) throws NegocioException {
        if (codigo == null || codigo.isBlank()) {
            throw new NegocioException("Ingrese el código de la reserva.");
        }
        String t = codigo.trim().toUpperCase();
        String numero = t.startsWith("R-") ? t.substring(2) : (t.startsWith("R") ? t.substring(1) : t);
        if (!numero.matches("\\d{1,9}")) {
            throw new NegocioException("El código de reserva tiene el formato R-00001.");
        }
        return String.format("R-%05d", Integer.parseInt(numero));
    }

    private List<Entrada> crearEntradas(Funcion f, List<SeleccionButaca> selecciones, Set<Butaca> ocupadas)
            throws NegocioException {
        if (selecciones == null || selecciones.isEmpty()) {
            throw new NegocioException("Seleccione al menos una butaca.");
        }
        List<Entrada> entradas = new ArrayList<>();
        Set<Butaca> elegidas = new HashSet<>();
        for (SeleccionButaca s : selecciones) {
            if (s.tipo() == null) {
                throw new NegocioException("Indique el tipo de entrada de la butaca " + s.codigoButaca() + ".");
            }
            Butaca b = f.getSala().getButaca(s.codigoButaca()).orElseThrow(() -> new NegocioException(
                    "La butaca " + s.codigoButaca() + " no existe en " + f.getSala().getNombre() + "."));
            if (!elegidas.add(b)) {
                throw new NegocioException("La butaca " + b.getCodigo() + " está seleccionada dos veces.");
            }
            if (ocupadas.contains(b)) {
                throw new NegocioException("La butaca " + b.getCodigo() + " ya está reservada para esta función.");
            }
            entradas.add(s.tipo().crearEntrada(b, f.getPrecio()));
        }
        return entradas;
    }

    private Cliente registrarOActualizarCliente(EstadoCine estado, String dni, String nombre)
            throws NegocioException {
        Cliente datos = new Cliente(dni, nombre);
        Optional<Cliente> existente = estado.getClientes().buscar(datos.getDni());
        if (existente.isPresent()) {
            existente.get().actualizarNombre(nombre);
            return existente.get();
        }
        estado.getClientes().agregar(datos);
        return datos;
    }
}
