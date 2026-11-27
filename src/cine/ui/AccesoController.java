package cine.ui;

import cine.excepciones.NegocioException;
import cine.servicio.Rol;
import cine.servicio.Servicios;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;

public class AccesoController {
    private final Servicios servicios;
    private final Navegador navegador;

    @FXML private Hyperlink lnkAdmin;
    @FXML private VBox panelAdmin;
    @FXML private PasswordField txtContrasena;
    @FXML private Label lblAviso;

    public AccesoController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
    }

    public void enfocarContrasena() {
        mostrarAdmin();
    }

    @FXML
    private void mostrarAdmin() {
        lnkAdmin.setVisible(false);
        lnkAdmin.setManaged(false);
        panelAdmin.setVisible(true);
        panelAdmin.setManaged(true);
        Platform.runLater(txtContrasena::requestFocus);
    }

    @FXML
    private void ocultarAdmin() {
        txtContrasena.clear();
        Avisos.ocultar(lblAviso);
        panelAdmin.setVisible(false);
        panelAdmin.setManaged(false);
        lnkAdmin.setVisible(true);
        lnkAdmin.setManaged(true);
    }

    @FXML
    private void ingresarUsuario() {
        ingresar(Rol.USUARIO, "");
    }

    @FXML
    private void ingresarAdmin() {
        ingresar(Rol.ADMINISTRADOR, txtContrasena.getText());
    }

    private void ingresar(Rol rol, String contrasena) {
        try {
            navegador.entrar(servicios.acceso().ingresar(rol, contrasena));
        } catch (NegocioException e) {
            txtContrasena.clear();
            txtContrasena.requestFocus();
            Avisos.error(lblAviso, e.getMessage());
        }
    }
}
