package cine.ui;

import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.servicio.Servicios;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class FuncionesPeliculaController {
    private final Servicios servicios;
    private final Navegador navegador;
    private int peliculaId;

    @FXML private Label lblTitulo;
    @FXML private Label lblDetalle;
    @FXML private DatePicker dpFecha;
    @FXML private Label lblAviso;
    @FXML private TableView<Funcion> tabla;
    @FXML private TableColumn<Funcion, String> colFecha;
    @FXML private TableColumn<Funcion, String> colHorario;
    @FXML private TableColumn<Funcion, String> colSala;
    @FXML private TableColumn<Funcion, String> colPrecio;
    @FXML private TableColumn<Funcion, String> colLibres;
    @FXML private TableColumn<Funcion, Funcion> colAccion;

    public FuncionesPeliculaController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
    }

    @FXML
    private void initialize() {
        Fechas.configurar(dpFecha);
        dpFecha.setPromptText("Todas");
        Columnas.texto(colFecha, f -> Formatos.DIA_FECHA.format(f.getInicio()));
        Columnas.texto(colHorario, f -> Formatos.HORA.format(f.getInicio()) + " a " + Formatos.HORA.format(f.getFin()));
        Columnas.texto(colSala, f -> f.getSala().getNombre());
        Columnas.texto(colPrecio, f -> Formatos.moneda(f.getPrecio()));
        Columnas.texto(colLibres, f -> servicios.reservas().contarDisponibles(f) + " de " + f.getSala().getCapacidad());
        Columnas.acciones(colAccion, f -> {
            boolean agotada = servicios.reservas().contarDisponibles(f) == 0;
            Button b = new Button(agotada ? "Agotada" : "Reservar");
            b.getStyleClass().add("boton-tabla");
            b.setDisable(agotada);
            b.setOnAction(e -> navegador.butacas(f.getId()));
            return List.of(b);
        });
        dpFecha.valueProperty().addListener((o, a, n) -> cargarFunciones());
    }

    public void cargar(int idPelicula, LocalDate fecha) {
        this.peliculaId = idPelicula;
        Optional<Pelicula> p = servicios.peliculas().listar(true).stream()
                .filter(x -> x.getId() == idPelicula).findFirst();
        if (p.isEmpty()) {
            lblTitulo.setText("Película no encontrada");
            return;
        }
        lblTitulo.setText(p.get().getTitulo());
        lblDetalle.setText(p.get().getGenero() + "  ·  " + p.get().getDuracionMinutos() + " minutos");
        dpFecha.setValue(fecha);
        cargarFunciones();
    }

    private void cargarFunciones() {
        List<Funcion> lista = servicios.funciones().funcionesDePelicula(peliculaId, dpFecha.getValue());
        tabla.setItems(FXCollections.observableArrayList(lista));
        tabla.refresh();
        if (lista.isEmpty() && dpFecha.getValue() != null) {
            Avisos.info(lblAviso, "No hay funciones ese día. Tocá «Todas las fechas» para ver los demás días.");
        } else {
            Avisos.ocultar(lblAviso);
        }
    }

    @FXML
    private void todasLasFechas() {
        dpFecha.setValue(null);
    }

    @FXML
    private void volver() {
        navegador.cartelera();
    }
}
