package cine.ui;

import javafx.scene.control.Label;

final class Avisos {
    private Avisos() {
    }

    static void error(Label banda, String mensaje) {
        mostrar(banda, mensaje, "banda-error");
    }

    static void ok(Label banda, String mensaje) {
        mostrar(banda, mensaje, "banda-ok");
    }

    static void info(Label banda, String mensaje) {
        mostrar(banda, mensaje, "banda-info");
    }

    static void ocultar(Label banda) {
        banda.setText("");
        banda.setVisible(false);
        banda.setManaged(false);
    }

    private static void mostrar(Label banda, String texto, String clase) {
        if (texto == null || texto.isBlank()) {
            ocultar(banda);
            return;
        }
        banda.getStyleClass().removeAll("banda-error", "banda-ok", "banda-info");
        if (!banda.getStyleClass().contains("banda")) {
            banda.getStyleClass().add("banda");
        }
        banda.getStyleClass().add(clase);
        banda.setText(texto);
        banda.setWrapText(true);
        banda.setMaxWidth(Double.MAX_VALUE);
        banda.setVisible(true);
        banda.setManaged(true);
    }
}
