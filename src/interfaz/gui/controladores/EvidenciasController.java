package interfaz.gui.controladores;

import java.util.ArrayList;
import java.util.function.Function;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import modelo.evidencias.Evidencia;
import modelo.evidencias.GestionEvidencias;
import modelo.users.Usuario;
import negocio.ModuloCasos;
import negocio.ModuloEvidencias;

public class EvidenciasController {

    @FXML private TitledPane panelRegistro;
    @FXML private TitledPane panelRevision;
    @FXML private TextField codigoCaso;
    @FXML private TextField tipo;
    @FXML private TextField descripcion;
    @FXML private TextField procedencia;
    @FXML private DatePicker fecha;
    @FXML private TextField archivo;
    @FXML private TextField codigoEvidencia;
    @FXML private ComboBox<String> estado;
    @FXML private TextField justificacion;
    @FXML private Button botonRevisar;
    @FXML private Label feedback;
    @FXML private TableView<Evidencia> tablaEvidencias;

    private Usuario usuario;
    private ModuloCasos casos;
    private ModuloEvidencias evidencias;
    private GestionEvidencias gestion;

    @FXML
    private void initialize() {
        estado.setItems(FXCollections.observableArrayList("Verificada", "Descartada"));
    }

    public void configurar(Usuario usuario, ModuloCasos casos,
            ModuloEvidencias evidencias, GestionEvidencias gestion) {
        this.usuario = usuario;
        this.casos = casos;
        this.evidencias = evidencias;
        this.gestion = gestion;
        acceso(1, panelRegistro);
        acceso(3, panelRevision);
        acceso(3, botonRevisar);
        columna("Código", Evidencia::getCodigo);
        columna("Caso", Evidencia::getCodigoCaso);
        columna("Tipo", Evidencia::getTipo);
        columna("Fecha", Evidencia::getFecha);
        columna("Estado", Evidencia::getEstado);
        columna("Procedencia", Evidencia::getProcedencia);
        columna("Descripción", Evidencia::getDescripcion);
        actualizarLista();
    }

    @FXML
    private void registrar() {
        if (fecha.getValue() == null) {
            mostrar("Selecciona la fecha de la evidencia.");
            return;
        }
        int resultado = evidencias.registrar(casos, entero(codigoCaso, "código de caso"),
                tipo.getText().trim(), descripcion.getText().trim(), procedencia.getText().trim(),
                fecha.getValue().toString(), archivo.getText().trim());
        if (resultado != 1) {
            mostrar("No se registró. Verifica el caso y completa los campos obligatorios.");
            return;
        }
        codigoCaso.clear(); tipo.clear(); descripcion.clear(); procedencia.clear();
        fecha.setValue(null); archivo.clear();
        actualizarLista();
        mostrar("Evidencia registrada y pendiente de revisión.");
    }

    @FXML
    private void revisar() {
        if (estado.getValue() == null) {
            mostrar("Selecciona el resultado de revisión.");
            return;
        }
        int resultado = evidencias.actualizarEstado(entero(codigoEvidencia, "código de evidencia"),
                estado.getValue(), justificacion.getText().trim(), usuario.getNombre());
        if (resultado == 1) {
            codigoEvidencia.clear(); justificacion.clear(); estado.getSelectionModel().clearSelection();
            mostrar("La revisión quedó registrada.");
        } else {
            mostrar("No se revisó. Verifica el código y completa la justificación.");
        }
        actualizarLista();
    }

    @FXML
    private void actualizarLista() {
        ArrayList<Evidencia> lista = gestion == null ? null : gestion.consultar();
        tablaEvidencias.setItems(FXCollections.observableArrayList(
                lista == null ? new ArrayList<Evidencia>() : lista));
    }

    private void columna(String titulo, Function<Evidencia, ?> valor) {
        TableColumn<Evidencia, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(texto(valor.apply(fila.getValue()))));
        tablaEvidencias.getColumns().add(columna);
    }

    private void acceso(int opcion, Node nodo) {
        boolean permitido = false;
        for (int permitida : PermisosTerminal.opcionesModulo(usuario, Modulo.EVIDENCIAS)) {
            if (permitida == opcion) permitido = true;
        }
        nodo.setVisible(permitido);
        nodo.setManaged(permitido);
    }

    private int entero(TextField campo, String etiqueta) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Ingresa un número válido para " + etiqueta + ".");
        }
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    private void mostrar(String mensaje) {
        feedback.setText(mensaje);
    }
}