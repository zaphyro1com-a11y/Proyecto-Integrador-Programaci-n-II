package interfaz.gui.controladores;

import java.util.ArrayList;
import java.util.Arrays;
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
import modelo.busquedas.AccionBusqueda;
import modelo.busquedas.AccionBusqueda.estadosAcciones;
import modelo.users.Usuario;
import negocio.ModuloAcciones;
import negocio.ModuloCasos;

public class AccionesController {

    @FXML private TitledPane panelRegistro;
    @FXML private TitledPane panelActualizacion;
    @FXML private TextField codigoCaso;
    @FXML private TextField actividad;
    @FXML private TextField zona;
    @FXML private TextField responsable;
    @FXML private DatePicker fecha;
    @FXML private TextField codigoAccion;
    @FXML private ComboBox<String> estado;
    @FXML private TextField resultado;
    @FXML private Button botonActualizar;
    @FXML private Label feedback;
    @FXML private TableView<AccionBusqueda> tablaAcciones;

    private ModuloCasos casos;
    private ModuloAcciones acciones;

    @FXML
    private void initialize() {
        estado.setItems(FXCollections.observableArrayList("Pendiente", "En proceso", "Finalizada"));
    }

    public void configurar(Usuario usuario, ModuloCasos casos, ModuloAcciones acciones) {
        this.casos = casos;
        this.acciones = acciones;
        acceso(usuario, 1, panelRegistro);
        acceso(usuario, 3, panelActualizacion);
        acceso(usuario, 3, botonActualizar);
        columna("Código", AccionBusqueda::getCodigo);
        columna("Caso", AccionBusqueda::getCodigoCaso);
        columna("Estado", AccionBusqueda::getEstado);
        columna("Fecha prevista", AccionBusqueda::getFechaPrevista);
        columna("Responsable", AccionBusqueda::getResponsable);
        columna("Zona", AccionBusqueda::getZona);
        columna("Actividad", AccionBusqueda::getActividad);
        columna("Resultado", AccionBusqueda::getResultado);
        actualizarLista();
    }

    @FXML
    private void registrar() {
        if (fecha.getValue() == null) {
            mostrar("Selecciona la fecha prevista.");
            return;
        }
        int codigo = acciones.registrar(casos, entero(codigoCaso, "código de caso"),
                actividad.getText().trim(), zona.getText().trim(), responsable.getText().trim(),
                fecha.getValue().toString());
        if (codigo < 1) {
            mostrar("No se registró. Verifica el caso y completa todos los campos.");
            return;
        }
        codigoCaso.clear(); actividad.clear(); zona.clear(); responsable.clear(); fecha.setValue(null);
        actualizarLista();
        mostrar("Acción registrada con código " + codigo + ".");
    }

    @FXML
    private void actualizar() {
        if (estado.getValue() == null) {
            mostrar("Selecciona el estado de la acción.");
            return;
        }
        estadosAcciones estadoModelo = "En proceso".equals(estado.getValue())
                ? estadosAcciones.EN_PROCESO
                : estadosAcciones.valueOf(estado.getValue().toUpperCase());
        int resultadoActualizacion = acciones.actualizar(entero(codigoAccion, "código de acción"),
                estadoModelo, resultado.getText().trim());
        if (resultadoActualizacion == 0) {
            codigoAccion.clear(); estado.getSelectionModel().clearSelection(); resultado.clear();
            mostrar("Acción actualizada.");
        } else {
            mostrar("No existe una acción con ese código.");
        }
        actualizarLista();
    }

    @FXML
    private void actualizarLista() {
        ArrayList<AccionBusqueda> lista = acciones == null ? null : acciones.consultar();
        tablaAcciones.setItems(FXCollections.observableArrayList(
                lista == null ? new ArrayList<AccionBusqueda>() : lista));
    }

    private void columna(String titulo, Function<AccionBusqueda, ?> valor) {
        TableColumn<AccionBusqueda, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(texto(valor.apply(fila.getValue()))));
        tablaAcciones.getColumns().add(columna);
    }

    private void acceso(Usuario usuario, int opcion, Node nodo) {
        boolean permitido = Arrays.stream(PermisosTerminal.opcionesModulo(usuario, Modulo.ACCIONES))
                .anyMatch(valor -> valor == opcion);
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