package cine.ui;

import cine.App;
import cine.modelo.Reserva;
import cine.servicio.Rol;
import cine.servicio.Servicios;
import java.io.IOException;
import java.time.LocalDate;
import java.util.function.Consumer;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;

public class Navegador {
    private final Servicios servicios;
    private final StackPane raiz;
    private final FabricaControladores fabrica;
    private final ReservaEnCurso reservaEnCurso = new ReservaEnCurso();
    private StackPane contenido;
    private Consumer<Seccion> marcarSeccion = s -> { };
    private Rol rol;

    public Navegador(Servicios servicios, StackPane raiz) {
        this.servicios = servicios;
        this.raiz = raiz;
        this.fabrica = new FabricaControladores(servicios, this);
    }

    private FXMLLoader cargar(String fxml, StackPane destino) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("ui/vistas/" + fxml));
            loader.setControllerFactory(fabrica);
            Parent vista = loader.load();
            destino.getChildren().setAll(vista);
            return loader;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo abrir la pantalla " + fxml, e);
        }
    }

    private <C> C mostrar(String fxml, Seccion seccion) {
        FXMLLoader loader = cargar(fxml, contenido);
        marcarSeccion.accept(seccion);
        return loader.getController();
    }

    public void acceso() {
        rol = null;
        reservaEnCurso.descartar();
        contenido = null;
        cargar("Acceso.fxml", raiz);
    }

    public void accesoAdministrador() {
        rol = null;
        reservaEnCurso.descartar();
        contenido = null;
        AccesoController c = cargar("Acceso.fxml", raiz).getController();
        c.enfocarContrasena();
    }

    public void entrar(Rol nuevoRol) {
        this.rol = nuevoRol;
        FXMLLoader loader = cargar(nuevoRol == Rol.ADMINISTRADOR ? "PanelAdmin.fxml" : "PanelUsuario.fxml", raiz);
        PanelController panel = loader.getController();
        this.contenido = panel.getContenido();
        this.marcarSeccion = panel::marcar;
        if (nuevoRol == Rol.ADMINISTRADOR) {
            adminCartelera(null);
        } else {
            cartelera();
        }
    }

    public void irA(Seccion seccion) {
        switch (seccion) {
            case CARTELERA -> cartelera();
            case CONSULTAR -> consultar(null);
            case ADMIN_CARTELERA -> adminCartelera(null);
            case ADMIN_RESERVAS -> adminReservas();
            case ADMIN_PELICULAS -> adminPeliculas();
            case ADMIN_SALAS -> adminSalas();
        }
    }

    public Rol getRol() {
        return rol;
    }

    public void cartelera() {
        mostrar("Cartelera.fxml", Seccion.CARTELERA);
    }

    public void funcionesPelicula(int peliculaId, LocalDate fecha) {
        FuncionesPeliculaController c = mostrar("FuncionesPelicula.fxml", Seccion.CARTELERA);
        c.cargar(peliculaId, fecha);
    }

    public void butacas(int funcionId) {
        reservaEnCurso.iniciar(funcionId);
        mostrar("Butacas.fxml", Seccion.CARTELERA);
    }

    public void volverAButacas() {
        mostrar("Butacas.fxml", Seccion.CARTELERA);
    }

    public void datosCliente() {
        mostrar("DatosCliente.fxml", Seccion.CARTELERA);
    }

    public void confirmacion() {
        mostrar("Confirmacion.fxml", Seccion.CARTELERA);
    }

    public void resultadoExito(Reserva reserva) {
        reservaEnCurso.descartar();
        ResultadoController c = mostrar("Resultado.fxml", Seccion.CARTELERA);
        c.mostrarExito(reserva);
    }

    public void resultadoError(String titulo, String mensaje) {
        ResultadoController c = mostrar("Resultado.fxml", Seccion.CARTELERA);
        c.mostrarError(titulo, mensaje);
    }

    public void cancelarReservaEnCurso() {
        reservaEnCurso.descartar();
        cartelera();
    }

    public void consultar(String dni) {
        ConsultarController c = mostrar("Consultar.fxml", Seccion.CONSULTAR);
        c.buscarDni(dni);
    }

    public void adminCartelera(String mensaje) {
        AdminCarteleraController c = mostrar("AdminCartelera.fxml", Seccion.ADMIN_CARTELERA);
        c.mostrarMensaje(mensaje);
    }

    public void adminReservas() {
        mostrar("AdminReservas.fxml", Seccion.ADMIN_RESERVAS);
    }

    public void adminPeliculas() {
        mostrar("AdminPeliculas.fxml", Seccion.ADMIN_PELICULAS);
    }

    public void adminSalas() {
        mostrar("AdminSalas.fxml", Seccion.ADMIN_SALAS);
    }

    public ReservaEnCurso getReservaEnCurso() {
        return reservaEnCurso;
    }
}
