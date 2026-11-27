package cine.ui;

import cine.excepciones.NegocioException;
import cine.modelo.Butaca;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.servicio.Servicios;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

public class ButacasController {
    private final Servicios servicios;
    private final Navegador navegador;
    private final ReservaEnCurso borrador;
    private Funcion funcion;
    private Map<String, Button> botones = Map.of();

    @FXML private Label lblSubtitulo;
    @FXML private Label lblAviso;
    @FXML private GridPane gridButacas;
    @FXML private Label lblPelicula;
    @FXML private Label lblSala;
    @FXML private Label lblDia;
    @FXML private Label lblHorario;
    @FXML private Label lblButacas;
    @FXML private Label lblCantidad;
    @FXML private Label lblPrecio;
    @FXML private Label lblTotal;
    @FXML private Button btnContinuar;

    public ButacasController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
        this.borrador = navegador.getReservaEnCurso();
    }

    @FXML
    private void initialize() {
        try {
            if (borrador.getFuncionId() == null) {
                throw new NegocioException("No hay una función elegida. Volvé a la cartelera.");
            }
            funcion = servicios.reservas().obtenerFuncion(borrador.getFuncionId());
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
            btnContinuar.setDisable(true);
            return;
        }
        boolean disponible = funcion.isActivo() && !funcion.yaComenzo(servicios.contexto().ahora());

        Set<Butaca> ocupadas = servicios.reservas().butacasOcupadas(funcion.getId());
        List<String> quitadas = new ArrayList<>();
        for (Butaca b : borrador.getButacas()) {
            if (ocupadas.contains(b)) {
                borrador.quitar(b);
                quitadas.add(b.getCodigo());
            }
        }
        if (!disponible) {
            Avisos.error(lblAviso, "Esta función ya comenzó o fue dada de baja: no se puede reservar.");
        } else if (!quitadas.isEmpty()) {
            Avisos.error(lblAviso, "Se quitaron de tu selección " + String.join(", ", quitadas)
                    + " porque otra persona ya las reservó.");
        }

        lblSubtitulo.setText(funcion.getPelicula().getTitulo() + " · " + funcion.getSala().getNombre() + " · "
                + servicios.reservas().contarDisponibles(funcion) + " de " + funcion.getSala().getCapacidad()
                + " butacas disponibles");
        lblPelicula.setText(funcion.getPelicula().getTitulo());
        lblSala.setText("Sala: " + funcion.getSala().getNombre());
        lblDia.setText("Día: " + Formatos.DIA_FECHA.format(funcion.getInicio()));
        lblHorario.setText("Horario: " + Formatos.HORA.format(funcion.getInicio()) + " a " + Formatos.HORA.format(funcion.getFin()));

        botones = MapaButacas.dibujar(gridButacas, funcion.getSala(), b -> {
            if (ocupadas.contains(b)) {
                return MapaButacas.Estado.OCUPADA;
            }
            return borrador.contiene(b) ? MapaButacas.Estado.SELECCIONADA : MapaButacas.Estado.DISPONIBLE;
        }, disponible ? this::alternar : null);
        actualizarResumen(disponible);
    }

    private void alternar(Butaca b) {
        borrador.alternar(b);
        MapaButacas.aplicarEstado(botones.get(b.getCodigo()),
                borrador.contiene(b) ? MapaButacas.Estado.SELECCIONADA : MapaButacas.Estado.DISPONIBLE);
        actualizarResumen(true);
    }

    private void actualizarResumen(boolean disponible) {
        int cantidad = borrador.cantidad();
        lblButacas.setText("Butacas: " + (cantidad == 0 ? "ninguna todavía" : borrador.codigos()));
        lblCantidad.setText("Cantidad: " + cantidad);
        lblPrecio.setText("Precio por entrada: " + Formatos.moneda(funcion.getPrecio()));
        lblTotal.setText("Total: " + Formatos.moneda(funcion.getPrecio().multiply(BigDecimal.valueOf(cantidad))));
        btnContinuar.setDisable(!disponible || cantidad == 0);
    }

    @FXML
    private void continuar() {
        navegador.datosCliente();
    }

    @FXML
    private void volver() {
        if (funcion != null) {
            navegador.funcionesPelicula(funcion.getPelicula().getId(), null);
        } else {
            navegador.cartelera();
        }
    }
}
