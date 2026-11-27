package cine.ui;

import cine.excepciones.NegocioException;
import cine.modelo.Butaca;
import cine.modelo.Cliente;
import cine.modelo.Entrada;
import cine.modelo.EntradaEstudiante;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Reserva;
import cine.modelo.TipoEntrada;
import cine.servicio.Servicios;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class DatosClienteController {
    private final Servicios servicios;
    private final Navegador navegador;
    private final ReservaEnCurso borrador;
    private final Map<Butaca, BigDecimal> precios = new HashMap<>();

    @FXML private Label lblAviso;
    @FXML private TextField txtNombre;
    @FXML private TextField txtDni;
    @FXML private Label lblPelicula;
    @FXML private Label lblDia;
    @FXML private Label lblHorario;
    @FXML private Label lblSala;
    @FXML private TableView<Butaca> tabla;
    @FXML private TableColumn<Butaca, String> colButaca;
    @FXML private TableColumn<Butaca, TipoEntrada> colTipo;
    @FXML private TableColumn<Butaca, String> colImporte;
    @FXML private Label lblDescuento;
    @FXML private Label lblTotal;

    public DatosClienteController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
        this.borrador = navegador.getReservaEnCurso();
    }

    @FXML
    private void initialize() {
        txtNombre.setText(borrador.getNombre());
        txtDni.setText(borrador.getDni());
        txtNombre.textProperty().addListener((o, a, n) -> Avisos.ocultar(lblAviso));
        txtDni.textProperty().addListener((o, a, n) -> Avisos.ocultar(lblAviso));
        txtDni.focusedProperty().addListener((o, antes, ahora) -> {
            if (!ahora) {
                completarClienteConocido();
            }
        });
        lblDescuento.setText("Estudiante: " + EntradaEstudiante.PORCENTAJE_DESCUENTO
                + " % de descuento (presentar libreta o certificado).");
        Columnas.texto(colButaca, Butaca::getCodigo);
        colTipo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(borrador.tipoDe(c.getValue())));
        colTipo.setCellFactory(c -> new CeldaTipo());
        Columnas.texto(colImporte, b -> precios.containsKey(b) ? Formatos.moneda(precios.get(b)) : "");

        if (!borrador.hayReserva()) {
            Avisos.error(lblAviso, "No hay butacas elegidas. Volvé a la cartelera.");
            return;
        }
        try {
            Funcion f = servicios.reservas().obtenerFuncion(borrador.getFuncionId());
            lblPelicula.setText(f.getPelicula().getTitulo());
            lblDia.setText("Día: " + Formatos.DIA_FECHA.format(f.getInicio()));
            lblHorario.setText("Horario: " + Formatos.HORA.format(f.getInicio()));
            lblSala.setText("Sala: " + f.getSala().getNombre());
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        }
        tabla.setItems(FXCollections.observableArrayList(borrador.getButacas()));
        recalcular();
    }

    private void recalcular() {
        precios.clear();
        try {
            List<Entrada> entradas = servicios.reservas().cotizar(borrador.getFuncionId(), borrador.selecciones());
            for (Entrada e : entradas) {
                precios.put(e.getButaca(), e.getPrecio());
            }
            lblTotal.setText("Total: " + Formatos.moneda(Reserva.calcularTotal(entradas)));
        } catch (NegocioException e) {
            lblTotal.setText("Total: —");
            Avisos.error(lblAviso, e.getMessage());
        }
        tabla.refresh();
    }

    private void completarClienteConocido() {
        Optional<Cliente> c = servicios.reservas().buscarCliente(txtDni.getText());
        if (c.isPresent() && txtNombre.getText().isBlank()) {
            txtNombre.setText(c.get().getNombre());
        }
    }

    @FXML
    private void cancelarReserva() {
        if (Dialogos.confirmar("Cancelar reserva", "¿Cancelar la reserva en curso?",
                "Se descartan las butacas elegidas (" + borrador.codigos() + ") y volvés a la cartelera.\n"
                + "No se guarda nada.")) {
            navegador.cancelarReservaEnCurso();
        }
    }

    @FXML
    private void volver() {
        borrador.setCliente(txtNombre.getText(), txtDni.getText());
        navegador.volverAButacas();
    }

    @FXML
    private void continuar() {
        borrador.setCliente(txtNombre.getText(), txtDni.getText());
        if (!borrador.hayReserva()) {
            Avisos.error(lblAviso, "No hay butacas elegidas. Volvé a la cartelera.");
            return;
        }
        try {
            servicios.reservas().validarDatosCliente(txtDni.getText(), txtNombre.getText());
            navegador.confirmacion();
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        }
    }

    private final class CeldaTipo extends TableCell<Butaca, TipoEntrada> {
        private final ComboBox<TipoEntrada> combo =
                new ComboBox<>(FXCollections.observableArrayList(TipoEntrada.values()));
        private boolean cargando;

        CeldaTipo() {
            combo.setMaxWidth(Double.MAX_VALUE);
            combo.valueProperty().addListener((o, anterior, nuevo) -> {
                Butaca b = getTableRow() == null ? null : getTableRow().getItem();
                if (!cargando && b != null && nuevo != null && nuevo != borrador.tipoDe(b)) {
                    borrador.cambiarTipo(b, nuevo);
                    recalcular();
                }
            });
        }

        @Override
        protected void updateItem(TipoEntrada item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setGraphic(null);
            } else {
                cargando = true;
                combo.setValue(item);
                cargando = false;
                setGraphic(combo);
            }
        }
    }
}
