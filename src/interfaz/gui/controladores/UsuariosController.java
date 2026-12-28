package interfaz.gui.controladores;

import java.util.function.Function;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import modelo.users.Usuario;
import utilidades.GestorUsuarios;
import utilidades.GestorUsuarios.ClasificacionUsuarios;

public class UsuariosController {

    @FXML private TextField nombre;
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private ComboBox<ClasificacionUsuarios> tipo;
    @FXML private Label feedback;
    @FXML private TableView<Usuario> tablaUsuarios;

    private GestorUsuarios gestorUsuarios;

    @FXML
    private void initialize() {
        tipo.setItems(FXCollections.observableArrayList(ClasificacionUsuarios.values()));
    }

    public void configurar(GestorUsuarios gestorUsuarios) {
        this.gestorUsuarios = gestorUsuarios;
        columna("ID", Usuario::getIdUser);
        columna("Nombre", Usuario::getNombre);
        columna("Correo", Usuario::getCorreo);
        columna("Tipo", Usuario::getUserClass);
        actualizarLista();
    }

    @FXML
    private void registrar() {
        String nombreIngresado = nombre.getText().trim();
        String correoIngresado = correo.getText().trim();
        String clave = contrasena.getText();
        if (nombreIngresado.isEmpty() || correoIngresado.isEmpty() || clave.isBlank() || tipo.getValue() == null) {
            feedback.setText("Completa nombre, correo, contraseña y tipo de usuario.");
            return;
        }
        if (!correoIngresado.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            feedback.setText("Ingresa un correo electrónico válido.");
            return;
        }
        int resultado = gestorUsuarios.registrarUsuario(correoIngresado, clave,
                nombreIngresado, tipo.getValue());
        if (resultado == GestorUsuarios.REGISTRO_EXITOSO) {
            nombre.clear(); correo.clear(); contrasena.clear(); tipo.getSelectionModel().clearSelection();
            feedback.setText("Usuario registrado correctamente.");
            actualizarLista();
        } else if (resultado == GestorUsuarios.ERROR_CORREO_DUPLICADO) {
            feedback.setText("Ya existe un usuario con ese correo.");
        } else if (resultado == GestorUsuarios.ERROR_PERSISTENCIA) {
            feedback.setText("No se pudo guardar el usuario. No se conservó el alta.");
        } else {
            feedback.setText("Los datos del usuario no son válidos.");
        }
    }

    private void actualizarLista() {
        tablaUsuarios.setItems(FXCollections.observableArrayList(gestorUsuarios.getUsuarios()));
    }

    private void columna(String titulo, Function<Usuario, ?> valor) {
        TableColumn<Usuario, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(String.valueOf(valor.apply(fila.getValue()))));
        tablaUsuarios.getColumns().add(columna);
    }
}