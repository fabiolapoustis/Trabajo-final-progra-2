package cine.ui;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Entrada;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Reserva;
import cine.servicio.Servicios;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class ConsultarController {
    private final Servicios servicios;

    @FXML private TextField txtDni;
    @FXML private Label lblAviso;
    @FXML private TableView<Reserva> tabla;
    @FXML private TableColumn<Reserva, String> colCodigo;
    @FXML private TableColumn<Reserva, String> colPelicula;
    @FXML private TableColumn<Reserva, String> colDia;
    @FXML private TableColumn<Reserva, String> colHorario;
    @FXML private TableColumn<Reserva, String> colSala;
    @FXML private TableColumn<Reserva, String> colButacas;
    @FXML private TableColumn<Reserva, String> colEstado;
    @FXML private Label lblVacio;
    @FXML private HBox panelDetalle;
    @FXML private Label lblCodigo;
    @FXML private Label lblEstado;
    @FXML private Label lblPelicula;
    @FXML private Label lblFuncion;
    @FXML private VBox cajaEntradas;
    @FXML private Label lblTotal;
    @FXML private Label lblFechas;
    @FXML private Button btnCancelar;
    @FXML private VBox panelConfirmar;
    @FXML private Label lblPregunta;

    public ConsultarController(Servicios servicios) {
        this.servicios = servicios;
    }

    @FXML
    private void initialize() {
        Columnas.texto(colCodigo, Reserva::getCodigo);
        Columnas.texto(colPelicula, r -> r.getFuncion().getPelicula().getTitulo());
        Columnas.texto(colDia, r -> Formatos.DIA_FECHA.format(r.getFuncion().getInicio()));
        Columnas.texto(colHorario, r -> Formatos.HORA.format(r.getFuncion().getInicio()));
        Columnas.texto(colSala, r -> r.getFuncion().getSala().getNombre());
        Columnas.texto(colButacas, Reserva::getCodigosButacas);
        Columnas.texto(colEstado, r -> r.getEstado().toString());
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Reserva r, boolean empty) {
                super.updateItem(r, empty);
                getStyleClass().remove("fila-cancelada");
                if (!empty && r != null && !r.isActiva()) {
                    getStyleClass().add("fila-cancelada");
                }
            }
        });
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, r) -> mostrarDetalle(r));
    }

    public void buscarDni(String dni) {
        if (dni != null && !dni.isBlank()) {
            txtDni.setText(dni);
            buscar();
            tabla.getSelectionModel().selectFirst();
        }
    }

    @FXML
    private void buscar() {
        Avisos.ocultar(lblAviso);
        try {
            List<Reserva> lista = servicios.reservas().buscarPorCliente(txtDni.getText());
            tabla.setItems(FXCollections.observableArrayList(lista));
            tabla.refresh();
            lblVacio.setText("No hay reservas para el DNI " + txtDni.getText().trim() + ".");
            if (!lista.isEmpty()) {
                long activas = lista.stream().filter(Reserva::isActiva).count();
                Avisos.info(lblAviso, lista.size() + " reserva(s) encontradas · " + activas
                        + " confirmada(s). Elegí una para ver el detalle.");
            }
        } catch (NegocioException e) {
            tabla.getItems().clear();
            Avisos.error(lblAviso, e.getMessage());
        }
    }

    private void mostrarDetalle(Reserva r) {
        ocultarConfirmacion();
        panelDetalle.setVisible(r != null);
        panelDetalle.setManaged(r != null);
        if (r == null) {
            return;
        }
        Funcion f = r.getFuncion();
        lblCodigo.setText(r.getCodigo());
        lblEstado.setText(r.getEstado().toString());
        lblEstado.getStyleClass().removeAll("chip-ok", "chip-cancelada");
        lblEstado.getStyleClass().add(r.isActiva() ? "chip-ok" : "chip-cancelada");
        lblPelicula.setText(f.getPelicula().getTitulo());
        lblFuncion.setText(Formatos.DIA_FECHA.format(f.getInicio()) + " · " + Formatos.HORA.format(f.getInicio())
                + " · " + f.getSala().getNombre());
        cajaEntradas.getChildren().clear();
        for (Entrada e : r.getEntradas()) {
            cajaEntradas.getChildren().add(new Label("Butaca " + e.getButaca().getCodigo() + " · " + e.getTipo()
                    + " · " + Formatos.moneda(e.getPrecio())));
        }
        lblTotal.setText("Total: " + Formatos.moneda(r.getImporteTotal()));
        String fechas = "Reservada el " + Formatos.FECHA_HORA.format(r.getFechaHoraReserva());
        if (r.getFechaHoraCancelacion() != null) {
            fechas += "\nCancelada el " + Formatos.FECHA_HORA.format(r.getFechaHoraCancelacion());
        }
        lblFechas.setText(fechas);
        boolean cancelable = r.isActiva() && !f.yaComenzo(servicios.contexto().ahora());
        btnCancelar.setVisible(cancelable);
        btnCancelar.setManaged(cancelable);
        lblPregunta.setText("¿Cancelar la reserva " + r.getCodigo() + "? Se liberan las butacas "
                + r.getCodigosButacas() + ".");
    }

    @FXML
    private void cerrarDetalle() {
        tabla.getSelectionModel().clearSelection();
        mostrarDetalle(null);
    }

    @FXML
    private void pedirCancelacion() {
        panelConfirmar.setVisible(true);
        panelConfirmar.setManaged(true);
        btnCancelar.setDisable(true);
    }

    @FXML
    private void conservar() {
        ocultarConfirmacion();
    }

    private void ocultarConfirmacion() {
        panelConfirmar.setVisible(false);
        panelConfirmar.setManaged(false);
        btnCancelar.setDisable(false);
    }

    @FXML
    private void confirmarCancelacion() {
        Reserva seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            return;
        }
        String codigo = seleccionada.getCodigo();
        try {
            Reserva r = servicios.reservas().cancelar(codigo);
            buscar();
            cerrarDetalle();
            Avisos.ok(lblAviso, "Reserva " + r.getCodigo() + " cancelada. Butacas liberadas: " + r.getCodigosButacas() + ".");
        } catch (NegocioException e) {
            ocultarConfirmacion();
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
            buscar();
        }
    }
}
