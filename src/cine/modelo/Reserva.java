package cine.modelo;

import cine.excepciones.NegocioException;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Reserva implements Identificable<String>, Serializable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final Cliente cliente;
    private final Funcion funcion;
    private final List<Entrada> entradas;
    private final LocalDateTime fechaHoraReserva;
    private final BigDecimal importeTotal;
    private EstadoReserva estado = EstadoReserva.CONFIRMADA;
    private LocalDateTime fechaHoraCancelacion;

    public Reserva(String codigo, Cliente cliente, Funcion funcion, List<Entrada> entradas,
                   LocalDateTime fechaHoraReserva) throws NegocioException {
        if (codigo == null || codigo.isBlank()) {
            throw new NegocioException("La reserva necesita un código.");
        }
        if (cliente == null || funcion == null || fechaHoraReserva == null) {
            throw new NegocioException("La reserva necesita cliente, función y fecha.");
        }
        if (entradas == null || entradas.isEmpty()) {
            throw new NegocioException("La reserva debe incluir al menos una butaca.");
        }
        Set<Butaca> vistas = new HashSet<>();
        for (Entrada e : entradas) {
            if (!funcion.getSala().contiene(e.getButaca())) {
                throw new NegocioException("La butaca " + e.getButaca().getCodigo()
                        + " no pertenece a " + funcion.getSala().getNombre() + ".");
            }
            if (!vistas.add(e.getButaca())) {
                throw new NegocioException("La butaca " + e.getButaca().getCodigo() + " está repetida.");
            }
        }
        this.codigo = codigo;
        this.cliente = cliente;
        this.funcion = funcion;
        this.entradas = new ArrayList<>(entradas);
        this.entradas.sort((a, b) -> a.getButaca().compareTo(b.getButaca()));
        this.fechaHoraReserva = fechaHoraReserva;
        this.importeTotal = calcularTotal(this.entradas);
    }

    public static BigDecimal calcularTotal(List<? extends Entrada> entradas) {
        BigDecimal total = BigDecimal.ZERO.setScale(2);
        for (Entrada e : entradas) {
            total = total.add(e.getPrecio());
        }
        return total;
    }

    public void cancelar(LocalDateTime ahora) throws NegocioException {
        if (estado == EstadoReserva.CANCELADA) {
            throw new NegocioException("La reserva " + codigo + " ya estaba cancelada.");
        }
        if (funcion.yaComenzo(ahora)) {
            throw new NegocioException("No se puede cancelar: la función ya comenzó.");
        }
        estado = EstadoReserva.CANCELADA;
        fechaHoraCancelacion = ahora;
    }

    public boolean isActiva() {
        return estado == EstadoReserva.CONFIRMADA;
    }

    public boolean ocupa(Butaca butaca) {
        if (!isActiva()) {
            return false;
        }
        for (Entrada e : entradas) {
            if (e.getButaca().equals(butaca)) {
                return true;
            }
        }
        return false;
    }

    public List<Butaca> getButacas() {
        List<Butaca> lista = new ArrayList<>();
        for (Entrada e : entradas) {
            lista.add(e.getButaca());
        }
        return lista;
    }

    public String getCodigosButacas() {
        StringBuilder sb = new StringBuilder();
        for (Butaca b : getButacas()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(b.getCodigo());
        }
        return sb.toString();
    }

    public long contarEntradas(TipoEntrada tipo) {
        return entradas.stream().filter(e -> e.getTipo() == tipo).count();
    }

    @Override
    public String getId() {
        return codigo;
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public List<Entrada> getEntradas() {
        return Collections.unmodifiableList(entradas);
    }

    public LocalDateTime getFechaHoraReserva() {
        return fechaHoraReserva;
    }

    public BigDecimal getImporteTotal() {
        return importeTotal;
    }

    public EstadoReserva getEstado() {
        return estado;
    }

    public LocalDateTime getFechaHoraCancelacion() {
        return fechaHoraCancelacion;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Reserva r && codigo.equals(r.codigo));
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + cliente.getNombre() + " - " + estado;
    }
}
