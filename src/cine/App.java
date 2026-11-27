package cine;

import cine.excepciones.PersistenciaException;
import cine.persistencia.AlmacenArchivoSerializado;
import cine.persistencia.EstadoCine;
import cine.servicio.ContextoCine;
import cine.servicio.DatosDemostracion;
import cine.servicio.Servicios;
import cine.ui.Dialogos;
import cine.ui.Navegador;
import java.time.Clock;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.StackPane;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class App extends Application {
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((hilo, error) ->
                Platform.runLater(() -> Dialogos.inesperado(error)));

        Clock reloj = Clock.systemDefaultZone();
        AlmacenArchivoSerializado almacen = AlmacenArchivoSerializado.porDefecto();
        EstadoCine estado = cargarEstadoInicial(almacen, reloj);
        if (estado == null) {
            Platform.exit();
            return;
        }

        Servicios servicios = new Servicios(new ContextoCine(estado, almacen, reloj));
        StackPane raiz = new StackPane();
        Rectangle2D pantalla = Screen.getPrimary().getVisualBounds();
        double ancho = Math.min(1280, pantalla.getWidth() - 20);
        double alto = Math.min(800, pantalla.getHeight() - 40);
        Scene escena = new Scene(raiz, ancho, alto);
        new Navegador(servicios, raiz).acceso();
        escena.getStylesheets().add(App.class.getResource("ui/estilos.css").toExternalForm());
        stage.setTitle("Cine UTN · Sistema de reservas");
        stage.setMinWidth(1000);
        stage.setMinHeight(600);
        stage.setScene(escena);
        stage.show();
    }

    private EstadoCine cargarEstadoInicial(AlmacenArchivoSerializado almacen, Clock reloj) {
        if (!almacen.existe()) {
            EstadoCine demo = DatosDemostracion.crear(reloj);
            try {
                almacen.guardar(demo);
            } catch (PersistenciaException e) {
                Dialogos.persistencia(e);
            }
            return demo;
        }
        try {
            return almacen.cargar();
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
            return null;
        }
    }
}
