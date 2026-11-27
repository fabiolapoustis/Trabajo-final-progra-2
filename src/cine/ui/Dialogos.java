package cine.ui;

import cine.excepciones.PersistenciaException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public final class Dialogos {
    private Dialogos() {
    }

    private static void ajustar(Alert a, double ancho) {
        a.getDialogPane().setMinWidth(ancho);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        a.setResizable(true);
    }

    public static boolean confirmar(String titulo, String encabezado, String mensaje) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(titulo);
        a.setHeaderText(encabezado);
        if (mensaje == null || mensaje.isBlank()) {
            a.setContentText(null);
        } else {
            Label contenido = new Label(mensaje);
            contenido.setWrapText(true);
            a.getDialogPane().setContent(contenido);
        }
        ajustar(a, 500);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }

    public static void persistencia(PersistenciaException e) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error de acceso a datos");
        a.setHeaderText("No se pudo leer o escribir el archivo de datos");
        a.setContentText(e.getMessage());
        ajustar(a, 520);
        a.showAndWait();
    }

    public static void inesperado(Throwable t) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Error inesperado");
        a.setHeaderText("Ocurrió un error inesperado. La aplicación sigue funcionando.");
        a.setContentText(String.valueOf(t.getMessage()));
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        TextArea detalle = new TextArea(sw.toString());
        detalle.setEditable(false);
        detalle.setPrefRowCount(10);
        a.getDialogPane().setExpandableContent(new VBox(new Label("Detalle técnico:"), detalle));
        ajustar(a, 520);
        a.showAndWait();
    }
}
