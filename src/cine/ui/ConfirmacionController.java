package cine.ui;

import cine.excepciones.NegocioException;
import cine.excepciones.PersistenciaException;
import cine.modelo.Entrada;
import cine.modelo.Formatos;
import cine.modelo.Funcion;
import cine.modelo.Reserva;
import cine.servicio.Servicios;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class ConfirmacionController {
    private final Servicios servicios;
    private final Navegador navegador;
    private final ReservaEnCurso borrador;

    @FXML private Label lblAviso;
    @FXML private Label lblCliente;
    @FXML private Label lblDni;
    @FXML private Label lblPelicula;
    @FXML private Label lblDia;
    @FXML private Label lblHorario;
    @FXML private Label lblSala;
    @FXML private VBox cajaEntradas;
    @FXML private Label lblTotal;
    @FXML private Button btnReservar;

    public ConfirmacionController(Servicios servicios, Navegador navegador) {
        this.servicios = servicios;
        this.navegador = navegador;
        this.borrador = navegador.getReservaEnCurso();
    }

    @FXML
    private void initialize() {
        if (!borrador.hayReserva()) {
            Avisos.error(lblAviso, "No hay una reserva en curso. Volvé a la cartelera.");
            btnReservar.setDisable(true);
            return;
        }
        try {
            Funcion f = servicios.reservas().obtenerFuncion(borrador.getFuncionId());
            lblCliente.setText(borrador.getNombre().trim());
            lblDni.setText(borrador.getDni().trim());
            lblPelicula.setText(f.getPelicula().getTitulo());
            lblDia.setText(Formatos.DIA_FECHA.format(f.getInicio()));
            lblHorario.setText(Formatos.HORA.format(f.getInicio()) + " a " + Formatos.HORA.format(f.getFin()));
            lblSala.setText(f.getSala().getNombre());
            List<Entrada> entradas = servicios.reservas().cotizar(f.getId(), borrador.selecciones());
            cajaEntradas.getChildren().clear();
            for (Entrada e : entradas) {
                Label l = new Label("Butaca " + e.getButaca().getCodigo() + "  ·  " + e.getTipo() + "  ·  "
                        + Formatos.moneda(e.getPrecio()));
                l.getStyleClass().add("texto-tarjeta");
                cajaEntradas.getChildren().add(l);
            }
            lblTotal.setText("Total: " + Formatos.moneda(Reserva.calcularTotal(entradas)));
        } catch (NegocioException e) {
            Avisos.error(lblAviso, e.getMessage());
            btnReservar.setDisable(true);
        }
    }

    @FXML
    private void corregir() {
        navegador.datosCliente();
    }

    @FXML
    private void reservar() {
        try {
            Reserva r = servicios.reservas().confirmar(borrador.getFuncionId(), borrador.getDni(),
                    borrador.getNombre(), borrador.selecciones());
            navegador.resultadoExito(r);
        } catch (NegocioException e) {
            navegador.resultadoError("No se pudo completar la reserva", e.getMessage());
        } catch (PersistenciaException e) {
            navegador.resultadoError("Error al guardar los datos",
                    e.getMessage() + " La reserva NO se realizó.");
        }
    }
}
