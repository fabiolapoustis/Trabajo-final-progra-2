package cine.ui;

import cine.modelo.Entrada;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Reserva;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class ResultadoController {
    private final Navegador navegador;
    private boolean exito;
    private String dniCliente;

    @FXML private Label lblIcono;
    @FXML private Label lblTitulo;
    @FXML private Label lblMensaje;
    @FXML private VBox tarjeta;
    @FXML private Label lblCodigo;
    @FXML private Label lblPelicula;
    @FXML private Label lblFuncion;
    @FXML private Label lblCliente;
    @FXML private VBox cajaEntradas;
    @FXML private Label lblTotal;
    @FXML private Button btnSecundario;
    @FXML private Button btnPrincipal;

    public ResultadoController(Navegador navegador) {
        this.navegador = navegador;
    }

    public void mostrarExito(Reserva r) {
        exito = true;
        dniCliente = r.getCliente().getDni();
        Funcion f = r.getFuncion();
        lblIcono.setText("✔");
        lblIcono.getStyleClass().add("resultado-ok");
        lblTitulo.setText("¡Reserva confirmada!");
        Avisos.ok(lblMensaje, "Tu reserva se guardó correctamente. Presentá el código en boletería.");
        lblCodigo.setText("Código: " + r.getCodigo());
        lblPelicula.setText(f.getPelicula().getTitulo());
        lblFuncion.setText(Formatos.DIA_FECHA.format(f.getInicio()) + " · " + Formatos.HORA.format(f.getInicio())
                + " · " + f.getSala().getNombre());
        lblCliente.setText("A nombre de " + r.getCliente().getNombre() + " (DNI " + r.getCliente().getDni() + ")");
        cajaEntradas.getChildren().clear();
        for (Entrada e : r.getEntradas()) {
            Label l = new Label("Butaca " + e.getButaca().getCodigo() + "  ·  " + e.getTipo() + "  ·  "
                    + Formatos.moneda(e.getPrecio()));
            l.getStyleClass().add("texto-tarjeta");
            cajaEntradas.getChildren().add(l);
        }
        lblTotal.setText("Total: " + Formatos.moneda(r.getImporteTotal()));
        btnSecundario.setText("Ver mis reservas");
        btnPrincipal.setText("Volver a la cartelera");
    }

    public void mostrarError(String titulo, String mensaje) {
        exito = false;
        lblIcono.setText("✖");
        lblIcono.getStyleClass().add("resultado-error");
        lblTitulo.setText(titulo);
        Avisos.error(lblMensaje, mensaje);
        tarjeta.setVisible(false);
        tarjeta.setManaged(false);
        btnSecundario.setText("Ir a la cartelera");
        btnPrincipal.setText("← Volver a elegir butacas");
    }

    @FXML
    private void accionSecundaria() {
        if (exito) {
            navegador.consultar(dniCliente);
        } else {
            navegador.cancelarReservaEnCurso();
        }
    }

    @FXML
    private void accionPrincipal() {
        if (exito) {
            navegador.cartelera();
        } else {
            navegador.volverAButacas();
        }
    }
}
