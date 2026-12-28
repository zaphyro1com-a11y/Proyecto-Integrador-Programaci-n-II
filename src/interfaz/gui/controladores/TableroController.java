package interfaz.gui.controladores;

import java.io.IOException;
import java.util.function.Consumer;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.fxml.FXMLLoader;
import modelo.evidencias.GestionEvidencias;
import modelo.users.Usuario;
import negocio.ModuloAcciones;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;
import negocio.ModuloEvidencias;
import negocio.ModuloEstadisticas;
import utilidades.GestorUsuarios;

public class TableroController {

    public Parent crearVista(Usuario usuario, GestorUsuarios gestorUsuarios,
            ModuloCasos casos, ModuloAvistamientos avistamientos,
            ModuloEvidencias evidencias, GestionEvidencias gestionEvidencias,
            ModuloAcciones acciones, ModuloEstadisticas estadisticas,
            Runnable alGuardarSalir) throws IOException {
        BorderPane raiz = new BorderPane();
        raiz.setTop(crearEncabezado(usuario, alGuardarSalir));

        TabPane pestanas = new TabPane();
        pestanas.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        if (PermisosTerminal.puedeAccederModulo(usuario, Modulo.CASOS)) {
            agregarPestana(pestanas, "Casos", "casos.fxml", controlador ->
                    ((CasosController) controlador).configurar(usuario, casos));
        }
        if (PermisosTerminal.puedeAccederModulo(usuario, Modulo.AVISTAMIENTOS)) {
            agregarPestana(pestanas, "Avistamientos", "avistamientos.fxml", controlador ->
                    ((AvistamientosController) controlador).configurar(usuario, casos, avistamientos));
        }
        if (PermisosTerminal.puedeAccederModulo(usuario, Modulo.EVIDENCIAS)) {
            agregarPestana(pestanas, "Evidencias", "evidencias.fxml", controlador ->
                    ((EvidenciasController) controlador).configurar(usuario, casos,
                            evidencias, gestionEvidencias));
        }
        if (PermisosTerminal.puedeAccederModulo(usuario, Modulo.ACCIONES)) {
            agregarPestana(pestanas, "Acciones", "acciones.fxml", controlador ->
                    ((AccionesController) controlador).configurar(usuario, casos, acciones));
        }
        if (PermisosTerminal.puedeAccederModulo(usuario, Modulo.ESTADISTICAS)) {
            agregarPestana(pestanas, "Estadísticas", "estadisticas.fxml", controlador ->
                    ((EstadisticasController) controlador).configurar(usuario, casos,
                            avistamientos, acciones, gestionEvidencias, estadisticas));
        }
        if (PermisosTerminal.puedeCrearUsuarios(usuario)) {
            agregarPestana(pestanas, "Usuarios", "usuarios.fxml", controlador ->
                    ((UsuariosController) controlador).configurar(gestorUsuarios));
        }
        raiz.setCenter(pestanas);
        return raiz;
    }

    private HBox crearEncabezado(Usuario usuario, Runnable alGuardarSalir) {
        Label marca = new Label("R.A.S.T.R.O.");
        marca.getStyleClass().add("brand-title");
        Label sesion = new Label(usuario.getNombre() + "  |  " + usuario.getUserClass());
        sesion.getStyleClass().add("session-label");
        Button guardarSalir = new Button("Guardar y salir");
        guardarSalir.getStyleClass().add("primary-button");
        guardarSalir.setOnAction(evento -> alGuardarSalir.run());
        HBox encabezado = new HBox(18, marca, sesion, guardarSalir);
        encabezado.getStyleClass().add("dashboard-header");
        encabezado.setPadding(new Insets(16, 22, 16, 22));
        HBox.setHgrow(sesion, Priority.ALWAYS);
        return encabezado;
    }

    private void agregarPestana(TabPane pestanas, String titulo, String archivo,
            Consumer<Object> configurar) throws IOException {
        FXMLLoader cargador = new FXMLLoader(TableroController.class.getResource(
                "/interfaz/gui/vistas/" + archivo));
        Parent contenido = cargador.load();
        configurar.accept(cargador.getController());
        Tab pestana = new Tab(titulo, contenido);
        pestana.setClosable(false);
        pestanas.getTabs().add(pestana);
    }
}