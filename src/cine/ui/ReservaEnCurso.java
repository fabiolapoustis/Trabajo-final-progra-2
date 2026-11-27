package cine.ui;

import cine.modelo.Butaca;
import cine.modelo.TipoEntrada;
import cine.servicio.SeleccionButaca;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReservaEnCurso {
    private Integer funcionId;
    private final Map<Butaca, TipoEntrada> butacas = new TreeMap<>();
    private String nombre = "";
    private String dni = "";

    public void iniciar(int nuevaFuncionId) {
        if (funcionId == null || funcionId != nuevaFuncionId) {
            funcionId = nuevaFuncionId;
            butacas.clear();
        }
    }

    public void alternar(Butaca b) {
        if (butacas.containsKey(b)) {
            butacas.remove(b);
        } else {
            butacas.put(b, TipoEntrada.GENERAL);
        }
    }

    public boolean contiene(Butaca b) {
        return butacas.containsKey(b);
    }

    public void quitar(Butaca b) {
        butacas.remove(b);
    }

    public void cambiarTipo(Butaca b, TipoEntrada tipo) {
        if (butacas.containsKey(b) && tipo != null) {
            butacas.put(b, tipo);
        }
    }

    public List<Butaca> getButacas() {
        return new ArrayList<>(butacas.keySet());
    }

    public TipoEntrada tipoDe(Butaca b) {
        return butacas.getOrDefault(b, TipoEntrada.GENERAL);
    }

    public List<SeleccionButaca> selecciones() {
        List<SeleccionButaca> lista = new ArrayList<>();
        butacas.forEach((b, t) -> lista.add(new SeleccionButaca(b.getCodigo(), t)));
        return lista;
    }

    public String codigos() {
        List<String> c = new ArrayList<>();
        butacas.keySet().forEach(b -> c.add(b.getCodigo()));
        return String.join(", ", c);
    }

    public int cantidad() {
        return butacas.size();
    }

    public boolean hayReserva() {
        return funcionId != null && !butacas.isEmpty();
    }

    public void descartar() {
        funcionId = null;
        butacas.clear();
        nombre = "";
        dni = "";
    }

    public Integer getFuncionId() {
        return funcionId;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setCliente(String nombre, String dni) {
        this.nombre = nombre == null ? "" : nombre;
        this.dni = dni == null ? "" : dni;
    }
}
