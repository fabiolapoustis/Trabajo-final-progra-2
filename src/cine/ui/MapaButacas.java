package cine.ui;

import cine.modelo.Butaca;
import cine.modelo.Sala;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.geometry.HPos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;

final class MapaButacas {
    enum Estado {
        DISPONIBLE("butaca-disponible"),
        SELECCIONADA("butaca-seleccionada"),
        OCUPADA("butaca-ocupada");

        final String claseCss;

        Estado(String claseCss) {
            this.claseCss = claseCss;
        }
    }

    private MapaButacas() {
    }

    static Map<String, Button> dibujar(GridPane grilla, Sala sala, Function<Butaca, Estado> estado,
                                       Consumer<Butaca> alHacerClic) {
        grilla.getChildren().clear();
        Map<String, Button> botones = new HashMap<>();
        for (int n = 1; n <= sala.getButacasPorFila(); n++) {
            Label numero = new Label(String.valueOf(n));
            numero.getStyleClass().add("numero-columna");
            GridPane.setHalignment(numero, HPos.CENTER);
            grilla.add(numero, n, 0);
        }
        for (int fila = 1; fila <= sala.getCantidadFilas(); fila++) {
            grilla.add(letra(fila), 0, fila);
            grilla.add(letra(fila), sala.getButacasPorFila() + 1, fila);
            for (Butaca b : sala.getButacasDeFila(fila)) {
                Button boton = new Button(b.getCodigo());
                boton.setFocusTraversable(false);
                Estado e = estado.apply(b);
                aplicarEstado(boton, e);
                String descripcion = "Fila " + b.getLetraFila() + ", butaca " + b.getNumero();
                boton.setTooltip(new Tooltip(e == Estado.OCUPADA ? descripcion + " · ocupada" : descripcion));
                if (e == Estado.OCUPADA || alHacerClic == null) {
                    boton.setDisable(true);
                } else {
                    boton.setOnAction(ev -> alHacerClic.accept(b));
                }
                botones.put(b.getCodigo(), boton);
                grilla.add(boton, b.getNumero(), fila);
            }
        }
        return botones;
    }

    static void aplicarEstado(Button boton, Estado estado) {
        boton.getStyleClass().setAll("button", "butaca", estado.claseCss);
    }

    private static Label letra(int fila) {
        Label l = new Label(Butaca.letraDeFila(fila));
        l.getStyleClass().add("letra-fila");
        return l;
    }
}
