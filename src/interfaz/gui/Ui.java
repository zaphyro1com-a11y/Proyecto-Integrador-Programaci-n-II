package interfaz.gui;
 
//* Imports */
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import modelo.users.Usuario;
import utilidades.GestorUsuarios;

import java.io.IOException;

import interfaz.gui.controladores.accesoSistema;
import interfaz.gui.controladores.usuarioSesion;

public class Ui extends Application {

    private Stage stage;
    private GestorUsuarios gestorUsuarios;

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
            FXMLLoader cargador = new FXMLLoader(
                    Ui.class.getResource("/interfaz/gui/vistas/usuarioSesion.fxml"));
            Parent vista = cargador.load();
            usuarioSesion controlador = cargador.getController();
            controlador.configurar(usuario);
            stage.setScene(new Scene(vista));
            stage.setMinWidth(480);
            stage.setMinHeight(420);
        } catch (IOException | RuntimeException e) {
            mostrarError("No se pudo abrir la sesión", e.getMessage());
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
