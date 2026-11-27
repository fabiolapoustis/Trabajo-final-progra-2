package cine.ui;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Entrada;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Reserva;
import cine.persistencia.AlmacenArchivoSerializado;
import cine.servicio.Servicios;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableRow;
import javafx.scene.control.TreeTableView;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

public class AdminReservasController {
    private static final String TODAS_SALAS = "Todas las salas";
    private static final String TODAS_PELICULAS = "Todas las películas";

    private final Servicios servicios;
    private final List<Reserva> reservasVisibles = new ArrayList<>();

    @FXML private ComboBox<String> cmbSala;
    @FXML private ComboBox<String> cmbPelicula;
    @FXML private CheckBox chkCanceladas;
    @FXML private CheckBox chkPasadas;
    @FXML private Label lblAviso;
    @FXML private TreeTableView<Nodo> arbol;
    @FXML private TreeTableColumn<Nodo, String> colDescripcion;
    @FXML private TreeTableColumn<Nodo, String> colSala;
    @FXML private TreeTableColumn<Nodo, String> colDetalle;
    @FXML private TreeTableColumn<Nodo, String> colImporte;
    @FXML private TreeTableColumn<Nodo, String> colEstado;
    @FXML private Label lblResumen;
    @FXML private VBox panelReserva;
    @FXML private Label lblCodigo;
    @FXML private Label lblDetalle;
    @FXML private Button btnCancelar;

    record Nodo(String nivel, String descripcion, String sala, String detalle, String importe, String estado,
                Reserva reserva) {
    }

    public AdminReservasController(Servicios servicios) {
        this.servicios = servicios;
    }

    @FXML
    private void initialize() {
        List<String> salas = new ArrayList<>(List.of(TODAS_SALAS));
        servicios.salas().listar(true).forEach(s -> salas.add(s.getNombre()));
        cmbSala.setItems(FXCollections.observableArrayList(salas));
        cmbSala.setValue(TODAS_SALAS);
        List<String> peliculas = new ArrayList<>(List.of(TODAS_PELICULAS));
        servicios.peliculas().listar(true).forEach(p -> peliculas.add(p.getTitulo()));
        cmbPelicula.setItems(FXCollections.observableArrayList(peliculas));
        cmbPelicula.setValue(TODAS_PELICULAS);

        columna(colDescripcion, Nodo::descripcion);
        columna(colSala, Nodo::sala);
        columna(colDetalle, Nodo::detalle);
        columna(colImporte, Nodo::importe);
        columna(colEstado, Nodo::estado);
        arbol.setRowFactory(t -> new TreeTableRow<>() {
            @Override
            protected void updateItem(Nodo n, boolean empty) {
                super.updateItem(n, empty);
                getStyleClass().removeAll("nivel-pelicula", "nivel-dia", "nivel-funcion", "fila-cancelada");
                if (!empty && n != null) {
                    getStyleClass().add("nivel-" + n.nivel());
                    if (n.reserva() != null && !n.reserva().isActiva()) {
                        getStyleClass().add("fila-cancelada");
                    }
                }
            }
        });
        arbol.getSelectionModel().selectedItemProperty().addListener((o, a, item) ->
                mostrarReserva(item == null ? null : item.getValue().reserva()));

        cmbSala.valueProperty().addListener((o, a, n) -> cargar());
        cmbPelicula.valueProperty().addListener((o, a, n) -> cargar());
        chkCanceladas.selectedProperty().addListener((o, a, n) -> cargar());
        chkPasadas.selectedProperty().addListener((o, a, n) -> cargar());
        cargar();
    }

    private static void columna(TreeTableColumn<Nodo, String> c, Function<Nodo, String> valor) {
        c.setCellValueFactory(p -> new ReadOnlyStringWrapper(p.getValue().getValue() == null ? ""
                : valor.apply(p.getValue().getValue())));
        c.setSortable(false);
    }

    private void cargar() {
        reservasVisibles.clear();
        String sala = TODAS_SALAS.equals(cmbSala.getValue()) ? null : cmbSala.getValue();
        String pelicula = TODAS_PELICULAS.equals(cmbPelicula.getValue()) ? null : cmbPelicula.getValue();
        List<Funcion> funciones = servicios.funciones().buscarCartelera("", null, chkPasadas.isSelected()).stream()
                .filter(f -> sala == null || f.getSala().getNombre().equals(sala))
                .filter(f -> pelicula == null || f.getPelicula().getTitulo().equals(pelicula))
                .toList();
        List<Reserva> todas = servicios.reservas().listar();

        Map<String, Map<LocalDate, List<Funcion>>> agrupado = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for (Funcion f : funciones) {
            agrupado.computeIfAbsent(f.getPelicula().getTitulo(), k -> new TreeMap<>())
                    .computeIfAbsent(f.getInicio().toLocalDate(), k -> new ArrayList<>()).add(f);
        }

        TreeItem<Nodo> raiz = new TreeItem<>();
        int totalConfirmadas = 0;
        int totalEntradas = 0;
        BigDecimal recaudacion = BigDecimal.ZERO;
        for (var porPelicula : agrupado.entrySet()) {
            int funcionesPelicula = 0;
            int reservasPelicula = 0;
            BigDecimal importePelicula = BigDecimal.ZERO;
            TreeItem<Nodo> itemPelicula = new TreeItem<>();
            for (var porDia : porPelicula.getValue().entrySet()) {
                TreeItem<Nodo> itemDia = new TreeItem<>(new Nodo("dia", Formatos.DIA_FECHA.format(porDia.getKey()),
                        "", porDia.getValue().size() + " función(es)", "", "", null));
                for (Funcion f : porDia.getValue()) {
                    funcionesPelicula++;
                    List<Reserva> deLaFuncion = todas.stream().filter(r -> r.getFuncion().equals(f))
                            .filter(r -> chkCanceladas.isSelected() || r.isActiva()).toList();
                    int ocupadas = f.getSala().getCapacidad() - servicios.reservas().contarDisponibles(f);
                    long activas = deLaFuncion.stream().filter(Reserva::isActiva).count();
                    BigDecimal importeFuncion = deLaFuncion.stream().filter(Reserva::isActiva)
                            .map(Reserva::getImporteTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
                    TreeItem<Nodo> itemFuncion = new TreeItem<>(new Nodo("funcion",
                            Formatos.HORA.format(f.getInicio()) + " a " + Formatos.HORA.format(f.getFin()),
                            f.getSala().getNombre(), ocupadas + "/" + f.getSala().getCapacidad() + " ocupadas · "
                            + activas + " res.", Formatos.moneda(importeFuncion), "", null));
                    for (Reserva r : deLaFuncion) {
                        reservasVisibles.add(r);
                        itemFuncion.getChildren().add(new TreeItem<>(new Nodo("reserva",
                                r.getCodigo() + " · " + r.getCliente().getNombre(), f.getSala().getNombre(),
                                r.getCodigosButacas(), Formatos.moneda(r.getImporteTotal()), r.getEstado().toString(), r)));
                        if (r.isActiva()) {
                            totalConfirmadas++;
                            totalEntradas += r.getEntradas().size();
                            recaudacion = recaudacion.add(r.getImporteTotal());
                        }
                    }
                    itemFuncion.setExpanded(true);
                    itemDia.getChildren().add(itemFuncion);
                    reservasPelicula += (int) activas;
                    importePelicula = importePelicula.add(importeFuncion);
                }
                itemDia.setExpanded(true);
                itemPelicula.getChildren().add(itemDia);
            }
            itemPelicula.setValue(new Nodo("pelicula", porPelicula.getKey(), "", funcionesPelicula + " func. · " + reservasPelicula + " reservas", Formatos.moneda(importePelicula), "", null));
            itemPelicula.setExpanded(true);
            raiz.getChildren().add(itemPelicula);
        }
        arbol.setRoot(raiz);
        lblResumen.setText(funciones.size() + " función(es)\n" + totalConfirmadas + " reserva(s) confirmada(s)\n"
                + totalEntradas + " entrada(s) vendida(s)\nTotal: " + Formatos.moneda(recaudacion));
        mostrarReserva(null);
    }

    private void mostrarReserva(Reserva r) {
        panelReserva.setVisible(r != null);
        panelReserva.setManaged(r != null);
        if (r == null) {
            return;
        }
        Funcion f = r.getFuncion();
        lblCodigo.setText(r.getCodigo());
        StringBuilder sb = new StringBuilder();
        sb.append(r.getEstado().toString().toUpperCase()).append("\n");
        sb.append(r.getCliente().getNombre()).append(" (DNI ").append(r.getCliente().getDni()).append(")\n");
        sb.append(f.getPelicula().getTitulo()).append("\n").append(Formatos.FECHA_HORA.format(f.getInicio()))
                .append(" · ").append(f.getSala().getNombre()).append("\n\n");
        for (Entrada e : r.getEntradas()) {
            sb.append(e.getButaca().getCodigo()).append(" · ").append(e.getTipo()).append(" · ")
                    .append(Formatos.moneda(e.getPrecio())).append('\n');
        }
        sb.append("Total: ").append(Formatos.moneda(r.getImporteTotal()));
        lblDetalle.setText(sb.toString());
        boolean cancelable = r.isActiva() && !f.yaComenzo(servicios.contexto().ahora());
        btnCancelar.setVisible(cancelable);
        btnCancelar.setManaged(cancelable);
    }

    @FXML
    private void cancelar() {
        TreeItem<Nodo> item = arbol.getSelectionModel().getSelectedItem();
        if (item == null || item.getValue().reserva() == null) {
            return;
        }
        Reserva r = item.getValue().reserva();
        if (!Dialogos.confirmar("Cancelar reserva", "¿Cancelar la reserva " + r.getCodigo() + "?",
                "Se liberan las butacas " + r.getCodigosButacas() + ". Queda en el historial como cancelada.")) {
            return;
        }
        try {
            servicios.reservas().cancelar(r.getCodigo());
            cargar();
            Avisos.ok(lblAviso, "Reserva " + r.getCodigo() + " cancelada.");
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
            cargar();
        }
    }

    @FXML
    private void exportar() {
        if (reservasVisibles.isEmpty()) {
            Avisos.error(lblAviso, "No hay reservas para exportar con estos filtros.");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Exportar reservas");
        fc.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Archivo CSV (*.csv)", "*.csv"),
                new FileChooser.ExtensionFilter("Texto (*.txt)", "*.txt"));
        Path carpeta = AlmacenArchivoSerializado.carpetaPorDefecto();
        if (Files.isDirectory(carpeta)) {
            fc.setInitialDirectory(carpeta.toFile());
        }
        fc.setInitialFileName("reservas-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + ".csv");
        File archivo = fc.showSaveDialog(arbol.getScene().getWindow());
        if (archivo == null) {
            return;
        }
        Path destino = archivo.toPath();
        String nombre = destino.getFileName().toString().toLowerCase();
        if (!nombre.endsWith(".csv") && !nombre.endsWith(".txt")) {
            destino = destino.resolveSibling(destino.getFileName() + ".csv");
        }
        try {
            servicios.reservas().exportarCsv(reservasVisibles, destino);
            Avisos.ok(lblAviso, reservasVisibles.size() + " reserva(s) exportadas a " + destino);
        } catch (PersistenciaException e) {
            Dialogos.persistencia(e);
        }
    }
}
