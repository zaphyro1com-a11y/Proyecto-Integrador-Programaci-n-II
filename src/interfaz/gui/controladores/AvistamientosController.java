package interfaz.gui.controladores;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.function.Function;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.HBox;
import modelo.avistamientos.Avistamiento;
import modelo.users.Usuario;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;

public class AvistamientosController {

    @FXML private TitledPane panelRegistro;
    @FXML private TitledPane panelGestion;
    @FXML private HBox controlesRevision;
    @FXML private HBox controlesDuplicados;
    @FXML private HBox controlesCaso;
    @FXML private TextField codigoCaso;
    @FXML private DatePicker fecha;
    @FXML private TextField descripcion;
    @FXML private TextField lugar;
    @FXML private TextField hora;
    @FXML private TextField contacto;
    @FXML private TextField codigoAvistamiento;
    @FXML private ComboBox<String> estado;
    @FXML private TextField filtroCaso;
    @FXML private Button botonActualizar;
    @FXML private Button botonDuplicados;
    @FXML private Button botonEliminar;
    @FXML private Button botonPorCaso;
    @FXML private Label feedback;
    @FXML private TableView<Avistamiento> tablaAvistamientos;

    private ModuloCasos casos;
    private ModuloAvistamientos avistamientos;
    private Usuario usuario;

    @FXML
    private void initialize() {
        estado.setItems(FXCollections.observableArrayList("Pendiente", "Verificado", "Descartado"));
    }

    public void configurar(Usuario usuario, ModuloCasos casos, ModuloAvistamientos avistamientos) {
        this.usuario = usuario;
        this.casos = casos;
        this.avistamientos = avistamientos;
        acceso(1, panelRegistro);
        acceso(3, controlesRevision);
        acceso(6, controlesCaso);
        boolean mostrarDuplicados = tieneOpcion(4) || tieneOpcion(5);
        controlesDuplicados.setVisible(mostrarDuplicados);
        controlesDuplicados.setManaged(mostrarDuplicados);
        botonDuplicados.setVisible(tieneOpcion(4));
        botonDuplicados.setManaged(tieneOpcion(4));
        botonEliminar.setVisible(tieneOpcion(5));
        botonEliminar.setManaged(tieneOpcion(5));
        boolean mostrarGestion = tieneOpcion(3) || tieneOpcion(4) || tieneOpcion(5) || tieneOpcion(6);
        panelGestion.setVisible(mostrarGestion);
        panelGestion.setManaged(mostrarGestion);

        columna("Código", Avistamiento::getCodigo);
        columna("Caso", Avistamiento::getCodigoCaso);
        columna("Fecha", Avistamiento::getFecha);
        columna("Hora", item -> texto(item.getHora()));
        columna("Estado", Avistamiento::getEstado);
        columna("Lugar", Avistamiento::getLugar);
        columna("Descripción", Avistamiento::getDescripcion);
        actualizarLista();
    }

    @FXML
    private void registrar() {
        if (fecha.getValue() == null) {
            mostrar("Selecciona la fecha del avistamiento.");
            return;
        }
        try {
            String horaIngresada = hora.getText().trim();
            if (!horaIngresada.isEmpty()) horaIngresada = LocalTime.parse(horaIngresada).toString();
            String contactoIngresado = contacto.getText().trim();
            if (!contactoIngresado.isEmpty() && !contactoIngresado.matches("[0-9]{10}")) {
                mostrar("El contacto debe tener exactamente 10 dígitos.");
                return;
            }
            int codigo = avistamientos.registrar(casos, entero(codigoCaso, "código de caso"),
                    descripcion.getText().trim(), lugar.getText().trim(), fecha.getValue().toString(),
                    horaIngresada, contactoIngresado);
            if (codigo < 1) {
                mostrar("No se registró. Verifica que el caso exista y completa descripción y lugar.");
                return;
            }
            limpiarRegistro();
            actualizarLista();
            mostrar("Avistamiento registrado con código " + codigo + ".");
        } catch (DateTimeParseException e) {
            mostrar("La hora debe tener formato HH:mm.");
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void actualizarEstado() {
        if (estado.getValue() == null) {
            mostrar("Selecciona el nuevo estado.");
            return;
        }
        try {
            Avistamiento.estadoAvistamiento valorEstado = Avistamiento.estadoAvistamiento.valueOf(
                    estado.getValue().toUpperCase().replace(' ', '_'));
            int resultado = avistamientos.actualizar(entero(codigoAvistamiento, "código"), valorEstado);
            actualizarLista();
            mostrar(resultado == 0 ? "Estado actualizado." : "No existe un avistamiento con ese código.");
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void descartarDuplicados() {
        try {
            int idCaso = entero(filtroCaso, "código de caso");
            if (casos.buscarCaso(idCaso) == null) {
                mostrar("No existe un caso con ese código.");
                return;
            }
            ArrayList<Avistamiento> duplicados = avistamientos.descartarDuplicados(idCaso);
            actualizarLista();
            mostrar(duplicados == null ? "No se encontraron duplicados."
                    : "Se marcaron " + duplicados.size() + " duplicados como descartados.");
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void eliminarDescartado() {
        try {
            int codigo = entero(codigoAvistamiento, "código de avistamiento");
            Avistamiento seleccionado = avistamientos.buscar(codigo);
            if (seleccionado == null || !"Descartado".equalsIgnoreCase(seleccionado.getEstado())) {
                mostrar("El código debe pertenecer a un avistamiento descartado.");
                return;
            }
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                    "¿Eliminar el avistamiento descartado seleccionado?", ButtonType.YES, ButtonType.NO);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText(null);
            if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
            int resultado = avistamientos.eliminarAvistamiento(codigo);
            actualizarLista();
            mostrar(resultado == 1 ? "Avistamiento eliminado." : "No se pudo eliminar el registro.");
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void consultarPorCaso() {
        try {
            int idCaso = entero(filtroCaso, "código de caso");
            if (casos.buscarCaso(idCaso) == null) {
                mostrar("No existe un caso con ese código.");
                return;
            }
            ArrayList<Avistamiento> lista = avistamientos.buscarPorCaso(idCaso);
            tablaAvistamientos.setItems(FXCollections.observableArrayList(
                    lista == null ? new ArrayList<Avistamiento>() : lista));
            mostrar("Avistamientos encontrados: " + (lista == null ? 0 : lista.size()) + ".");
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void actualizarLista() {
        ArrayList<Avistamiento> lista = avistamientos == null ? null : avistamientos.consultar();
        tablaAvistamientos.setItems(FXCollections.observableArrayList(
                lista == null ? new ArrayList<Avistamiento>() : lista));
    }

    private void columna(String titulo, Function<Avistamiento, ?> valor) {
        TableColumn<Avistamiento, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(texto(valor.apply(fila.getValue()))));
        tablaAvistamientos.getColumns().add(columna);
    }

    private void acceso(int opcion, Node nodo) {
        boolean permitido = tieneOpcion(opcion);
        nodo.setVisible(permitido);
        nodo.setManaged(permitido);
    }

    private boolean tieneOpcion(int opcion) {
        for (int permitida : PermisosTerminal.opcionesModulo(usuario, Modulo.AVISTAMIENTOS)) {
            if (permitida == opcion) return true;
        }
        return false;
    }

    private int entero(TextField campo, String etiqueta) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Ingresa un número válido para " + etiqueta + ".");
        }
    }

    private void limpiarRegistro() {
        codigoCaso.clear(); fecha.setValue(null); descripcion.clear(); lugar.clear(); hora.clear(); contacto.clear();
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    private void mostrar(String mensaje) {
        feedback.setText(mensaje);
    }
}