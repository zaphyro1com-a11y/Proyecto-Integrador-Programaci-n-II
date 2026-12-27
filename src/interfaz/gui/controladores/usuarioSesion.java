package interfaz.gui.controladores;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import modelo.users.Administrador;
import modelo.users.Analista;
import modelo.users.Cliente;
import modelo.users.Investigador;
import modelo.users.Usuario;

public class usuarioSesion {

    @FXML
    private Label nombre;
    @FXML
    private Label correo;
    @FXML
    private Label identificador;
    @FXML
    private Label tipo;

    public void configurar(Usuario usuario) {
        nombre.setText(usuario.getNombre());
        correo.setText(usuario.getCorreo());
        identificador.setText(String.valueOf(usuario.getIdUser()));
        tipo.setText(obtenerTipo(usuario));
    }

    private String obtenerTipo(Usuario usuario) {
        if (usuario instanceof Administrador) return "Administrador";
        if (usuario instanceof Investigador) return "Investigador";
        if (usuario instanceof Analista) return "Analista";
        if (usuario instanceof Cliente) return "Cliente";
        return "Usuario";
    }
}
