package cine.ui;

import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Pelicula;
import cine.servicio.Servicios;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Region;

public class CarteleraController {
    private static final String TODAS = "Todas las películas";

    private final Servicios servicios;
    private final Navegador navegador;

    @FXML private ComboBox<String> cmbPelicula;
    @FXML private DatePicker dpFecha;
    @FXML private TableView<Pelicula> tabla;
    @FXML private TableColumn<Pelicula, String> colPelicula;
    @FXML private TableColumn<Pelicula, String> colGenero;
    @FXML private TableColumn<Pelicula, String> colDuracion;
    @FXML private TableColumn<Pelicula, String> colFunciones;
    @FXML private TableColumn<Pelicula, String> colProxima;
    @FXML private TableColumn<Pelicula, Pelicula> colAccion;

    public CarteleraController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
    }

    @FXML
    private void initialize() {
        List<String> opciones = new ArrayList<>();
        opciones.add(TODAS);
        for (Pelicula p : servicios.funciones().peliculasEnCartelera("", null)) {
            opciones.add(p.getTitulo());
        }
        cmbPelicula.setItems(FXCollections.observableArrayList(opciones));
        cmbPelicula.setValue(TODAS);
        Fechas.configurar(dpFecha);
        dpFecha.setPromptText("Todas las fechas");

        Columnas.texto(colPelicula, Pelicula::getTitulo);
        Columnas.texto(colGenero, Pelicula::getGenero);
        Columnas.texto(colDuracion, p -> p.getDuracionMinutos() + " min");
        Columnas.texto(colFunciones, p -> String.valueOf(funciones(p).size()));
        Columnas.texto(colProxima, p -> {
            List<Funcion> lista = funciones(p);
            return lista.isEmpty() ? "" : Formatos.DIA_CORTO.format(lista.get(0).getInicio()) + " · "
                    + Formatos.HORA.format(lista.get(0).getInicio());
        });
        Columnas.acciones(colAccion, p -> {
            Button b = new Button("Ver funciones y reservar");
            b.getStyleClass().add("boton-tabla");
            b.setMinWidth(Region.USE_PREF_SIZE);
            b.setOnAction(e -> navegador.funcionesPelicula(p.getId(), dpFecha.getValue()));
            return List.of(b);
        });
        cmbPelicula.valueProperty().addListener((o, a, n) -> buscar());
        dpFecha.valueProperty().addListener((o, a, n) -> buscar());
        buscar();
    }

    private List<Funcion> funciones(Pelicula p) {
        return servicios.funciones().funcionesDePelicula(p.getId(), dpFecha.getValue());
    }

    @FXML
    private void buscar() {
        String pelicula = cmbPelicula.getValue() == null || TODAS.equals(cmbPelicula.getValue()) ? "" : cmbPelicula.getValue();
        List<Pelicula> lista = servicios.funciones().peliculasEnCartelera(pelicula, dpFecha.getValue());
        tabla.setItems(FXCollections.observableArrayList(lista));
        tabla.refresh();
    }

    @FXML
    private void limpiar() {
        cmbPelicula.setValue(TODAS);
        dpFecha.setValue(null);
        buscar();
    }
}
