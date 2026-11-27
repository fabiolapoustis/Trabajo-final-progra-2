package cine.ui;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Pelicula;
import cine.servicio.Servicios;
import cine.servicio.Validaciones;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class AdminPeliculasController {
    private final Servicios servicios;

    @FXML private Label lblAviso;
    @FXML private TableView<Pelicula> tabla;
    @FXML private TableColumn<Pelicula, String> colTitulo;
    @FXML private TableColumn<Pelicula, String> colDuracion;
    @FXML private TableColumn<Pelicula, String> colGenero;
    @FXML private TableColumn<Pelicula, String> colEstado;
    @FXML private Label lblModo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtDuracion;
    @FXML private TextField txtGenero;
    @FXML private Button btnDesactivar;
    @FXML private Button btnReactivar;

    public AdminPeliculasController(Servicios servicios) {
        this.servicios = servicios;
    }

    @FXML
    private void initialize() {
        Columnas.texto(colTitulo, Pelicula::getTitulo);
        Columnas.texto(colDuracion, p -> p.getDuracionMinutos() + " min");
        Columnas.texto(colGenero, Pelicula::getGenero);
        Columnas.texto(colEstado, p -> p.isActivo() ? "Activa" : "De baja");
        tabla.getSelectionModel().selectedItemProperty().addListener((o, a, p) -> mostrar(p));
        cargar(null);
        mostrar(null);
    }

    private void cargar(Integer seleccionar) {
        tabla.setItems(FXCollections.observableArrayList(servicios.peliculas().listar(true)));
        tabla.refresh();
        if (seleccionar != null) {
            tabla.getItems().stream().filter(p -> p.getId().equals(seleccionar)).findFirst()
                    .ifPresent(p -> tabla.getSelectionModel().select(p));
        }
    }

    private void mostrar(Pelicula p) {
        lblModo.setText(p == null ? "Registrar película" : "Modificar película");
        txtTitulo.setText(p == null ? "" : p.getTitulo());
        txtDuracion.setText(p == null ? "" : String.valueOf(p.getDuracionMinutos()));
        txtGenero.setText(p == null ? "" : p.getGenero());
        btnDesactivar.setDisable(p == null || !p.isActivo());
        btnReactivar.setDisable(p == null || p.isActivo());
    }

    private Integer seleccionada() {
        Pelicula p = tabla.getSelectionModel().getSelectedItem();
        return p == null ? null : p.getId();
    }

    @FXML
    private void nueva() {
        tabla.getSelectionModel().clearSelection();
        mostrar(null);
        Avisos.ocultar(lblAviso);
        txtTitulo.requestFocus();
    }

    @FXML
    private void guardar() {
        try {
            int duracion = Validaciones.parsearEntero(txtDuracion.getText(), "Duración");
            Integer id = seleccionada();
            Pelicula p = id == null
                    ? servicios.peliculas().registrar(txtTitulo.getText(), duracion, txtGenero.getText())
                    : servicios.peliculas().modificar(id, txtTitulo.getText(), duracion, txtGenero.getText());
            cargar(p.getId());
            Avisos.ok(lblAviso, "Película \"" + p.getTitulo() + "\" guardada.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }

    @FXML
    private void desactivar() {
        Integer id = seleccionada();
        if (id == null || !Dialogos.confirmar("Dar de baja", "¿Dar de baja \"" + txtTitulo.getText() + "\"?", "")) {
            return;
        }
        try {
            servicios.peliculas().desactivar(id);
            cargar(id);
            Avisos.ok(lblAviso, "Película dada de baja.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }

    @FXML
    private void reactivar() {
        Integer id = seleccionada();
        if (id == null || !Dialogos.confirmar("Dar de alta", "¿Dar de alta \"" + txtTitulo.getText() + "\"?", "")) {
            return;
        }
        try {
            servicios.peliculas().reactivar(id);
            cargar(id);
            Avisos.ok(lblAviso, "Película dada de alta.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }
}
