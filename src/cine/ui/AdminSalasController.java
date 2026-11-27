package cine.ui;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Butaca;
import cine.modelo.Sala;
import cine.servicio.Servicios;
import cine.servicio.Validaciones;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AdminSalasController {
    private final Servicios servicios;

    @FXML private Label lblAviso;
    @FXML private TableView<Sala> tabla;
    @FXML private TableColumn<Sala, String> colNombre;
    @FXML private TableColumn<Sala, String> colDistribucion;
    @FXML private TableColumn<Sala, String> colCapacidad;
    @FXML private TableColumn<Sala, String> colEstado;
    @FXML private Label lblModo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtFilas;
    @FXML private TextField txtButacas;
    @FXML private Label lblCapacidad;
    @FXML private Button btnDesactivar;
    @FXML private Button btnReactivar;

    public AdminSalasController(Servicios servicios) {
        this.servicios = servicios;
    }

    @FXML
    private void initialize() {
        Columnas.texto(colNombre, Sala::getNombre);
        Columnas.texto(colDistribucion, s -> s.getCantidadFilas() + " filas (A-" + Butaca.letraDeFila(s.getCantidadFilas())
                + ") × " + s.getButacasPorFila());
        Columnas.texto(colCapacidad, s -> String.valueOf(s.getCapacidad()));
        Columnas.texto(colEstado, s -> s.isActivo() ? "Activa" : "De baja");
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> mostrar(s));
        txtFilas.textProperty().addListener((o, a, n) -> actualizarCapacidad());
        txtButacas.textProperty().addListener((o, a, n) -> actualizarCapacidad());
        cargar(null);
        mostrar(null);
    }

    private void cargar(Integer seleccionar) {
        tabla.setItems(FXCollections.observableArrayList(servicios.salas().listar(true)));
        tabla.refresh();
        if (seleccionar != null) {
            tabla.getItems().stream().filter(s -> s.getId().equals(seleccionar)).findFirst()
                    .ifPresent(s -> tabla.getSelectionModel().select(s));
        }
    }

    private void mostrar(Sala s) {
        boolean nueva = s == null;
        lblModo.setText(nueva ? "Registrar sala" : "Renombrar sala");
        txtNombre.setText(nueva ? "" : s.getNombre());
        txtFilas.setText(nueva ? "6" : String.valueOf(s.getCantidadFilas()));
        txtButacas.setText(nueva ? "6" : String.valueOf(s.getButacasPorFila()));
        txtFilas.setDisable(!nueva);
        txtButacas.setDisable(!nueva);
        btnDesactivar.setDisable(nueva || !s.isActivo());
        btnReactivar.setDisable(nueva || s.isActivo());
        actualizarCapacidad();
    }

    private void actualizarCapacidad() {
        try {
            int f = Integer.parseInt(txtFilas.getText().trim());
            int b = Integer.parseInt(txtButacas.getText().trim());
            if (f >= 1 && f <= Sala.MAX_FILAS && b >= 1 && b <= Sala.MAX_BUTACAS_POR_FILA) {
                lblCapacidad.setText((f * b) + " butacas: de A1 a " + Butaca.letraDeFila(f) + b);
                return;
            }
        } catch (NumberFormatException e) {
        }
        lblCapacidad.setText("");
    }

    private Integer seleccionada() {
        Sala s = tabla.getSelectionModel().getSelectedItem();
        return s == null ? null : s.getId();
    }

    @FXML
    private void nueva() {
        tabla.getSelectionModel().clearSelection();
        mostrar(null);
        Avisos.ocultar(lblAviso);
        txtNombre.requestFocus();
    }

    @FXML
    private void guardar() {
        try {
            Integer id = seleccionada();
            Sala s;
            if (id == null) {
                s = servicios.salas().registrar(txtNombre.getText(),
                        Validaciones.parsearEntero(txtFilas.getText(), "Filas"),
                        Validaciones.parsearEntero(txtButacas.getText(), "Butacas por fila"));
            } else {
                s = servicios.salas().renombrar(id, txtNombre.getText());
            }
            cargar(s.getId());
            Avisos.ok(lblAviso, s.getNombre() + " guardada (" + s.getCapacidad() + " butacas).");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }

    @FXML
    private void desactivar() {
        Integer id = seleccionada();
        if (id == null || !Dialogos.confirmar("Dar de baja", "¿Dar de baja " + txtNombre.getText() + "?", "")) {
            return;
        }
        try {
            servicios.salas().desactivar(id);
            cargar(id);
            Avisos.ok(lblAviso, "Sala dada de baja.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }

    @FXML
    private void reactivar() {
        Integer id = seleccionada();
        if (id == null || !Dialogos.confirmar("Dar de alta", "¿Dar de alta " + txtNombre.getText() + "?", "")) {
            return;
        }
        try {
            servicios.salas().reactivar(id);
            cargar(id);
            Avisos.ok(lblAviso, "Sala dada de alta.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }
}
