package cine.ui;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.modelo.Sala;
import cine.servicio.Servicios;
import cine.servicio.Validaciones;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;

public class AdminCarteleraController {
    private final Servicios servicios;

    @FXML private Label lblAviso;
    @FXML private TableView<Funcion> tabla;
    @FXML private TableColumn<Funcion, String> colPelicula;
    @FXML private TableColumn<Funcion, String> colDuracion;
    @FXML private TableColumn<Funcion, String> colFecha;
    @FXML private TableColumn<Funcion, String> colHorario;
    @FXML private TableColumn<Funcion, String> colSala;
    @FXML private TableColumn<Funcion, String> colPrecio;
    @FXML private TableColumn<Funcion, String> colOcupacion;
    @FXML private TableColumn<Funcion, String> colEstado;
    @FXML private TableColumn<Funcion, Funcion> colAccion;
    @FXML private ComboBox<Pelicula> cmbPelicula;
    @FXML private Label lblDatosPelicula;
    @FXML private Label lblTabla;
    @FXML private Label lblVacio;
    @FXML private ComboBox<Sala> cmbSala;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private TextField txtPrecio;
    @FXML private Label lblFin;

    public AdminCarteleraController(Servicios servicios) {
        this.servicios = servicios;
    }

    @FXML
    private void initialize() {
        Columnas.texto(colPelicula, f -> f.getPelicula().getTitulo());
        Columnas.texto(colDuracion, f -> f.getPelicula().getDuracionMinutos() + " min");
        Columnas.texto(colFecha, f -> Formatos.DIA_CORTO.format(f.getInicio()));
        Columnas.texto(colHorario, f -> Formatos.HORA.format(f.getInicio()) + " - " + Formatos.HORA.format(f.getFin()));
        Columnas.texto(colSala, f -> f.getSala().getNombre());
        Columnas.texto(colPrecio, f -> Formatos.moneda(f.getPrecio()));
        Columnas.texto(colOcupacion, f -> (f.getSala().getCapacidad() - servicios.reservas().contarDisponibles(f))
                + " / " + f.getSala().getCapacidad());
        Columnas.texto(colEstado, f -> f.isActivo() ? "Activa" : "De baja");
        Columnas.acciones(colAccion, f -> {
            List<Hyperlink> enlaces = new ArrayList<>();
            if (!f.yaComenzo(servicios.contexto().ahora())) {
                if (f.isActivo()) {
                    enlaces.add(Columnas.enlace("Precio", () -> cambiarPrecio(f)));
                    enlaces.add(Columnas.enlacePeligro("Dar de baja", () -> darDeBaja(f)));
                } else {
                    enlaces.add(Columnas.enlace("Dar de alta", () -> darDeAlta(f)));
                }
            }
            return enlaces;
        });
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Funcion f, boolean empty) {
                super.updateItem(f, empty);
                getStyleClass().remove("fila-cancelada");
                if (!empty && f != null && !f.isActivo()) {
                    getStyleClass().add("fila-cancelada");
                }
            }
        });

        Fechas.configurar(dpFecha);
        cargarOpciones();
        cmbPelicula.valueProperty().addListener((o, a, p) -> {
            lblDatosPelicula.setText(p == null ? "" : p.getDuracionMinutos() + " min · " + p.getGenero());
            actualizarFin();
            cargarTabla();
        });
        dpFecha.valueProperty().addListener((o, a, n) -> actualizarFin());
        txtHora.textProperty().addListener((o, a, n) -> actualizarFin());
        cargarTabla();
        actualizarFin();
    }

    public void mostrarMensaje(String mensaje) {
        if (mensaje != null) {
            Avisos.ok(lblAviso, mensaje);
        }
    }

    private void cargarOpciones() {
        cmbPelicula.setItems(FXCollections.observableArrayList(servicios.peliculas().listar(false)));
        cmbSala.setItems(FXCollections.observableArrayList(servicios.salas().listar(false)));
        if (cmbPelicula.getItems().isEmpty()) {
            Avisos.info(lblAviso, "No hay películas registradas. Primero cargalas en la sección Películas.");
        }
    }

    private void cargarTabla() {
        Pelicula elegida = cmbPelicula.getValue();
        List<Funcion> lista = servicios.funciones().listarParaAdministrar().stream()
                .filter(f -> elegida == null || f.getPelicula().equals(elegida)).toList();
        tabla.setItems(FXCollections.observableArrayList(lista));
        tabla.refresh();
        lblTabla.setText(elegida == null ? "Todas las funciones (" + lista.size() + ")"
                : "Funciones de \"" + elegida.getTitulo() + "\" (" + lista.size() + ")");
        lblVacio.setText(elegida == null ? "No hay funciones." : "Esta película todavía no tiene funciones.");
    }

    private void actualizarFin() {
        Pelicula p = cmbPelicula.getValue();
        try {
            LocalTime hora = Validaciones.parsearHora(txtHora.getText());
            if (p != null && dpFecha.getValue() != null) {
                LocalDateTime fin = dpFecha.getValue().atTime(hora).plusMinutes(p.getDuracionMinutos());
                lblFin.setText("Termina a las " + Formatos.HORA.format(fin) + ".");
                return;
            }
        } catch (NegocioException e) {
        }
        lblFin.setText("");
    }

    @FXML
    private void agregar() {
        try {
            Pelicula p = cmbPelicula.getValue();
            if (p == null) {
                throw new NegocioException("Elegí la película.");
            }
            if (cmbSala.getValue() == null) {
                throw new NegocioException("Elegí una sala.");
            }
            if (dpFecha.getValue() == null) {
                throw new NegocioException("Elegí la fecha de la función.");
            }
            LocalTime hora = Validaciones.parsearHora(txtHora.getText());
            BigDecimal precio = Validaciones.parsearPrecio(txtPrecio.getText());
            Funcion f = servicios.funciones().programar(p.getId(), cmbSala.getValue().getId(),
                    dpFecha.getValue().atTime(hora), precio);
            Avisos.ok(lblAviso, "Función agregada: \"" + f.getPelicula().getTitulo() + "\" · " + f.getSala().getNombre()
                    + " · " + Formatos.FECHA_HORA.format(f.getInicio()) + ".");
            cargarTabla();
            tabla.getItems().stream().filter(x -> x.getId().equals(f.getId())).findFirst()
                    .ifPresent(x -> { tabla.getSelectionModel().select(x); tabla.scrollTo(x); });
            txtHora.clear();
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }

    @FXML
    private void verTodas() {
        cmbPelicula.setValue(null);
    }

    private void cambiarPrecio(Funcion f) {
        TextInputDialog d = new TextInputDialog(f.getPrecio().stripTrailingZeros().toPlainString());
        d.setTitle("Cambiar precio");
        d.setHeaderText(f.getPelicula().getTitulo() + " · " + Formatos.FECHA_HORA.format(f.getInicio()) + "\n"
                + "Las reservas ya confirmadas conservan su importe.");
        d.setContentText("Nuevo precio:");
        d.showAndWait().ifPresent(texto -> {
            try {
                servicios.funciones().modificarPrecio(f.getId(), Validaciones.parsearPrecio(texto));
                Avisos.ok(lblAviso, "Precio actualizado.");
            } catch (NegocioException e) {
                Avisos.error(lblAviso, e.getMessage());
            } catch (PersistenciaException e) {
                Dialogos.persistencia(e);
            }
            cargarTabla();
        });
    }

    private void darDeBaja(Funcion f) {
        if (!Dialogos.confirmar("Dar de baja", "¿Dar de baja esta función?", descripcion(f))) {
            return;
        }
        try {
            servicios.funciones().desactivar(f.getId());
            Avisos.ok(lblAviso, "Función dada de baja.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
        cargarTabla();
    }

    private void darDeAlta(Funcion f) {
        if (!Dialogos.confirmar("Dar de alta", "¿Dar de alta esta función?", descripcion(f))) {
            return;
        }
        try {
            servicios.funciones().reactivar(f.getId());
            Avisos.ok(lblAviso, "Función dada de alta.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
        cargarTabla();
    }

    private static String descripcion(Funcion f) {
        return f.getPelicula().getTitulo() + " · " + f.getSala().getNombre() + " · "
                + Formatos.FECHA_HORA.format(f.getInicio());
    }
}
