package cine.ui;

import cine.servicio.Servicios;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class PanelController {
    private final Servicios servicios;
    private final Navegador navegador;

    @FXML private VBox menu;
    @FXML private StackPane contenido;
    @FXML private Label lblRol;
    @FXML private Label lblArchivo;

    public PanelController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
    }

    @FXML
    private void initialize() {
        lblRol.setText(navegador.getRol() == null ? "" : navegador.getRol().toString());
        if (lblArchivo != null) {
            lblArchivo.setText("Datos: " + servicios.contexto().getAlmacen().descripcion()
                    + "  ·  se guardan automáticamente después de cada operación");
        }
    }

    public StackPane getContenido() {
        return contenido;
    }

    public void marcar(Seccion seccion) {
        for (Node n : menu.getChildren()) {
            if (n instanceof ToggleButton boton) {
                boton.setSelected(seccion.name().equals(boton.getUserData()));
            }
        }
    }

    @FXML
    private void navegar(ActionEvent evento) {
        ToggleButton boton = (ToggleButton) evento.getSource();
        navegador.irA(Seccion.valueOf((String) boton.getUserData()));
    }

    @FXML
    private void cerrarSesion() {
        navegador.acceso();
    }

    @FXML
    private void iniciarComoAdmin() {
        if (navegador.getReservaEnCurso().hayReserva() && !Dialogos.confirmar("Iniciar como admin",
                "Tenés una reserva sin confirmar", "Si salís ahora se descartan las butacas elegidas.")) {
            return;
        }
        navegador.accesoAdministrador();
    }
}
