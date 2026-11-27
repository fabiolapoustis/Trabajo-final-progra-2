package cine.ui;

import java.util.List;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

final class Columnas {
    private Columnas() {
    }

    static <S> void texto(TableColumn<S, String> columna, Function<S, String> valor) {
        columna.setCellValueFactory(c -> new ReadOnlyStringWrapper(valor.apply(c.getValue())));
    }

    static <S> void acciones(TableColumn<S, S> columna, Function<S, List<? extends Node>> enlaces) {
        columna.setSortable(false);
        columna.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        columna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(S item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    HBox caja = new HBox(4);
                    caja.setAlignment(Pos.CENTER_LEFT);
                    caja.getChildren().setAll(enlaces.apply(item));
                    setGraphic(caja);
                }
            }
        });
    }

    static Hyperlink enlace(String texto, Runnable accion) {
        Hyperlink h = new Hyperlink(texto);
        h.getStyleClass().add("enlace-accion");
        h.setMinWidth(Region.USE_PREF_SIZE);
        h.setOnAction(e -> {
            h.setVisited(false);
            accion.run();
        });
        return h;
    }

    static Hyperlink enlacePeligro(String texto, Runnable accion) {
        Hyperlink h = enlace(texto, accion);
        h.getStyleClass().add("enlace-peligro");
        return h;
    }
}
