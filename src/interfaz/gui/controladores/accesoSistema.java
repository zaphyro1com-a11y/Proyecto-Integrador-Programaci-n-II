package interfaz.gui.controladores;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import modelo.users.Usuario;
import utilidades.GestorUsuarios;

import java.util.function.Consumer;

public class accesoSistema {

    @FXML
    private Label titulo;
    @FXML
    private Label mensaje;
    @FXML
    private VBox grupoNombre;
    @FXML
    private TextField nombre;
    @FXML
    private TextField correo;
    @FXML
    private PasswordField contrasena;
    @FXML
    private Button accion;
    @FXML
    private Label feedback;

    private GestorUsuarios gestorUsuarios;
    private Consumer<Usuario> alAutenticar;
    private boolean altaInicial;

    @FXML
    private void initialize() {
        correo.requestFocus();
    }

    public void configurar(GestorUsuarios gestorUsuarios, Consumer<Usuario> alAutenticar) {
        this.gestorUsuarios = gestorUsuarios;
        this.alAutenticar = alAutenticar;
        altaInicial = gestorUsuarios.getCantidadUsuarios() == 0;

        grupoNombre.setVisible(altaInicial);
        grupoNombre.setManaged(altaInicial);
        titulo.setText(altaInicial ? "Administrador inicial" : "Acceso al sistema");
        mensaje.setText(altaInicial
                ? "Crea la cuenta administradora para comenzar"
                : "Inicia sesión con tu correo electrónico");
        accion.setText(altaInicial ? "Crear administrador" : "Iniciar sesión");
        if (altaInicial) nombre.requestFocus();
    }

    @FXML
    private void continuar() {
        String email = correo.getText().trim();
        String password = contrasena.getText();
        feedback.setText("");

        if (email.isEmpty() || password.isBlank() || (altaInicial && nombre.getText().isBlank())) {
            feedback.setText(altaInicial
                    ? "Completa nombre, correo y contraseña."
                    : "Ingresa tu correo y contraseña.");
            return;
        }

        if (altaInicial) {
            registrarAdministrador(email, password);
            return;
        }

        Usuario usuario = gestorUsuarios.validarUsuario(email, password);
        if (usuario == null) {
            feedback.setText("Correo o contraseña incorrectos.");
            return;
        }
        alAutenticar.accept(usuario);
    }

    private void registrarAdministrador(String email, String password) {
        int resultado = gestorUsuarios.registrarAdministradorInicial(email, password, nombre.getText().trim());
        if (resultado == GestorUsuarios.REGISTRO_EXITOSO) {
            Usuario administrador = gestorUsuarios.validarUsuario(email, password);
            alAutenticar.accept(administrador);
        } else if (resultado == GestorUsuarios.ERROR_CORREO_DUPLICADO) {
            feedback.setText("Ya existe una cuenta con ese correo.");
        } else if (resultado == GestorUsuarios.ERROR_NO_ES_PRIMER_USUARIO) {
            feedback.setText("Ya hay usuarios registrados. Reinicia la aplicación para iniciar sesión.");
        } else if (resultado == GestorUsuarios.ERROR_PERSISTENCIA) {
            feedback.setText("No se pudo guardar la cuenta. Revisa los permisos de almacenamiento.");
        } else {
            feedback.setText("Revisa los datos ingresados.");
        }
    }
}