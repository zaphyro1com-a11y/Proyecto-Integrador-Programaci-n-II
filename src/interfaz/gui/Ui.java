package interfaz.gui;
 
//* Imports */
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.event.EventHandler;
import modelo.users.Usuario;
import utilidades.GestorUsuarios;

import java.io.IOException;

import interfaz.gui.controladores.accesoSistema;
import interfaz.gui.controladores.TableroController;
import modelo.evidencias.GestionEvidencias;
import negocio.ModuloAcciones;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;
import negocio.ModuloEvidencias;
import negocio.ModuloEstadisticas;
import persistencia.GestorArchivos;

public class Ui extends Application {

    private Stage stage;
    private GestorUsuarios gestorUsuarios;
    private ModuloCasos casos;
    private ModuloAvistamientos avistamientos;
    private GestionEvidencias gestionEvidencias;
    private ModuloEvidencias evidencias;
    private ModuloAcciones acciones;
    private ModuloEstadisticas estadisticas;
    private boolean permitirCierre;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Sistema de gestión de datos");

        try {
            gestorUsuarios = new GestorUsuarios();
            mostrarAcceso();
            stage.show();
        } catch (IOException | RuntimeException e) {
            mostrarError("No se pudo iniciar el sistema", e.getMessage());
            stage.close();
        }
    }

    private void mostrarAcceso() throws IOException {
        FXMLLoader cargador = new FXMLLoader(
                Ui.class.getResource("/interfaz/gui/vistas/accesoSistema.fxml"));
        Parent vista = cargador.load();
        accesoSistema controlador = cargador.getController();
        controlador.configurar(gestorUsuarios, this::mostrarUsuario);
        stage.setScene(new Scene(vista));
        stage.setMinWidth(480);
        stage.setMinHeight(580);
    }

    private void mostrarUsuario(Usuario usuario) {
        try {
            inicializarModulos();
            TableroController controlador = new TableroController();
            Parent vista = controlador.crearVista(usuario, gestorUsuarios, casos,
                    avistamientos, evidencias, gestionEvidencias, acciones,
                    estadisticas, this::guardarYSalir);
                Scene escena = new Scene(vista);
                escena.getStylesheets().add(Ui.class.getResource(
                    "/interfaz/gui/estilos/tablero.css").toExternalForm());
                stage.setScene(escena);
            stage.setMinWidth(900);
            stage.setMinHeight(620);
            stage.setOnCloseRequest(new EventHandler<WindowEvent>() {
                @Override
                public void handle(WindowEvent evento) {
                    if (!permitirCierre) {
                        evento.consume();
                        guardarYSalir();
                    }
                }
            });
        } catch (IOException | RuntimeException e) {
            mostrarError("No se pudo abrir la sesión", e.getMessage());
        }
    }

    private void inicializarModulos() {
        casos = new ModuloCasos();
        casos.cargarCasos(GestorArchivos.cargarCasos());

        avistamientos = new ModuloAvistamientos();
        avistamientos.cargarAvistamientos(GestorArchivos.cargarAvistamientos());

        gestionEvidencias = new GestionEvidencias();
        evidencias = new ModuloEvidencias(gestionEvidencias);
        evidencias.cargarEvidencias(GestorArchivos.cargarEvidencias());

        acciones = new ModuloAcciones();
        acciones.cargarAcciones(GestorArchivos.cargarAcciones());

        estadisticas = new ModuloEstadisticas();
    }

    private void guardarYSalir() {
        boolean casosGuardados = GestorArchivos.saveArrayList(casos.consultar(), "casos");
        boolean accionesGuardadas = GestorArchivos.saveArrayList(acciones.consultar(), "acciones");
        boolean avistamientosGuardados = GestorArchivos.saveArrayList(
                avistamientos.consultar(), "avistamientos");
        boolean evidenciasGuardadas = GestorArchivos.saveArrayList(
                gestionEvidencias.consultar(), "evidencias");

        if (casosGuardados && accionesGuardadas && avistamientosGuardados && evidenciasGuardadas) {
            permitirCierre = true;
            stage.close();
        } else {
            mostrarError("No se pudieron guardar los cambios",
                    "Uno o más archivos no se guardaron. La aplicación permanecerá abierta.");
        }
    }

    private void mostrarError(String titulo, String detalle) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.setContentText(detalle == null ? "Error inesperado." : detalle);
        alerta.showAndWait();

    }

    public static void main(String[] args) {

        launch(args);

    }
    
}
