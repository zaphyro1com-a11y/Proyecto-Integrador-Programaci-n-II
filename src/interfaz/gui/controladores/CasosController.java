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
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TitledPane;
import modelo.casos.Caso;
import modelo.users.Usuario;
import negocio.ModuloCasos;

public class CasosController {

    @FXML private TitledPane panelRegistro;
    @FXML private TitledPane panelHerramientas;
    @FXML private TabPane seccionesCasos;
    @FXML private Tab pestanaRecomendaciones;
    @FXML private TextField nombre;
    @FXML private TextField edad;
    @FXML private TextField caracteristicas;
    @FXML private DatePicker fecha;
    @FXML private TextField hora;
    @FXML private ComboBox<String> salud;
    @FXML private TextField provincia;
    @FXML private TextField lugar;
    @FXML private TextField contacto;
    @FXML private TextField codigo;
    @FXML private ComboBox<String> estado;
    @FXML private TextField motivo;
    @FXML private ComboBox<String> tipoBusqueda;
    @FXML private TextField estadoFiltro;
    @FXML private TextField provinciaFiltro;
    @FXML private TextField codigoFiltro;
    @FXML private Button botonDetalle;
    @FXML private Button botonActualizar;
    @FXML private Button botonBuscar;
    @FXML private Label feedback;
    @FXML private TableView<Caso> tablaCasos;
    @FXML private TextArea detalle;
    @FXML private TextArea recomendaciones;

    private Usuario usuario;
    private ModuloCasos casos;

    @FXML
    private void initialize() {
        salud.setItems(FXCollections.observableArrayList("Sano", "Enfermo", "Gravemente Enfermo"));
        estado.setItems(FXCollections.observableArrayList("Abierto", "En seguimiento", "Cerrado"));
        tipoBusqueda.setItems(FXCollections.observableArrayList(
                "Provincia", "Estado y provincia", "Código"));
        tipoBusqueda.getSelectionModel().selectFirst();
    }

    public void configurar(Usuario usuario, ModuloCasos casos) {
        this.usuario = usuario;
        this.casos = casos;
        boolean cliente = PermisosTerminal.esCliente(usuario);
        configurarAcceso(Modulo.CASOS, 1, panelRegistro);
        configurarAcceso(Modulo.CASOS, 3, botonActualizar);
        configurarAcceso(Modulo.CASOS, 4, botonBuscar);
        if (!tieneOpcion(Modulo.CASOS, 5)) {
            seccionesCasos.getTabs().remove(pestanaRecomendaciones);
        }
        botonDetalle.setVisible(tieneOpcion(Modulo.CASOS, 2));
        botonDetalle.setManaged(tieneOpcion(Modulo.CASOS, 2));
        configurarAcceso(Modulo.CASOS, 4, tipoBusqueda);
        configurarAcceso(Modulo.CASOS, 4, estadoFiltro);
        configurarAcceso(Modulo.CASOS, 4, provinciaFiltro);
        configurarAcceso(Modulo.CASOS, 4, codigoFiltro);
        if (cliente) {
            panelHerramientas.setVisible(false);
            panelHerramientas.setManaged(false);
        }

        if (cliente) {
            columna("Código", caso -> caso.getCodigo());
            columna("Nombre", Caso::getNombre);
            columna("Estado", Caso::getEstado);
            columna("Fecha", Caso::getFechaDesaparicion);
            columna("Provincia", Caso::getProvincia);
            columna("Características", Caso::getCaracteristicas);
        } else {
            columna("Código", caso -> caso.getCodigo());
            columna("Nombre", Caso::getNombre);
            columna("Edad", caso -> caso.getEdad());
            columna("Estado", Caso::getEstado);
            columna("Fecha", Caso::getFechaDesaparicion);
            columna("Provincia", Caso::getProvincia);
            columna("Salud", Caso::getSalud);
            columna("Lugar", Caso::getLugar);
        }
        tablaCasos.getSelectionModel().selectedItemProperty().addListener(
            (observable, anterior, seleccionado) -> {
                if (seleccionado == null) detalle.clear();
                else mostrarDetalle(seleccionado);
            });
        actualizarLista();
    }

    @FXML
    private void registrarCaso() {
        try {
            if (fecha.getValue() == null) throw new IllegalArgumentException("Selecciona la fecha de desaparición.");
            int edadIngresada = entero(edad.getText(), "edad");
            validarHora(hora.getText());
            validarContacto(contacto.getText());
            int resultado = casos.registrarCaso(valor(nombre), edadIngresada, valor(caracteristicas),
                    fecha.getValue().toString(), valor(hora), salud.getValue(), valor(lugar),
                    valor(contacto), valor(provincia));
            if (resultado < 1) {
                mostrar("No se pudo registrar el caso. Revisa los campos obligatorios y sus valores.");
                return;
            }
            limpiarRegistro();
            actualizarLista();
            mostrar("Caso registrado con código " + resultado + ".");
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void actualizarCaso() {
        try {
            if (estado.getValue() == null) throw new IllegalArgumentException("Selecciona el nuevo estado.");
            Caso.estadoCasos nuevoEstado = estado.getValue().equals("Abierto")
                    ? Caso.estadoCasos.ABIERTO
                    : estado.getValue().equals("En seguimiento")
                    ? Caso.estadoCasos.EN_SEGUIMIENTO : Caso.estadoCasos.CERRADO;
            int resultado = casos.actualizarEstado(entero(codigo.getText(), "código"),
                    nuevoEstado, valor(motivo));
            mostrar(resultado == 1 ? "Estado del caso actualizado."
                    : "No se actualizó el caso. Verifica su código y estado.");
            actualizarLista();
        } catch (IllegalArgumentException e) {
            mostrar(e.getMessage());
        }
    }

    @FXML
    private void buscarCasos() {
        ArrayList<Caso> resultado;
        String filtro = tipoBusqueda.getValue();
        if ("Provincia".equals(filtro)) {
            if (vacio(provinciaFiltro)) {
                mostrar("Escribe una provincia para buscar.");
                return;
            }
            resultado = casos.buscarCasos(valor(provinciaFiltro));
        } else if ("Estado y provincia".equals(filtro)) {
            if (vacio(estadoFiltro) || vacio(provinciaFiltro)) {
                mostrar("Completa estado y provincia para buscar.");
                return;
            }
            resultado = casos.buscarCasos(valor(estadoFiltro), valor(provinciaFiltro));
        } else {
            try {
                Caso encontrado = casos.buscarCaso(entero(codigoFiltro.getText(), "código"));
                resultado = new ArrayList<>();
                if (encontrado != null) resultado.add(encontrado);
            } catch (IllegalArgumentException e) {
                mostrar(e.getMessage());
                return;
            }
        }
        tablaCasos.setItems(FXCollections.observableArrayList(
                resultado == null ? new ArrayList<Caso>() : resultado));
        detalle.clear();
        mostrar("Coincidencias: " + (resultado == null ? 0 : resultado.size()) + ".");
    }

    @FXML
    private void verDetalle() {
        Caso seleccionado = tablaCasos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrar("Selecciona un caso en la tabla para ver sus detalles.");
            return;
        }
        mostrarDetalle(seleccionado);
    }

    private void mostrarDetalle(Caso seleccionado) {
        if (PermisosTerminal.esCliente(usuario)) {
            detalle.setText("Código: " + seleccionado.getCodigo()
                    + "\nNombre: " + seleccionado.getNombre()
                    + "\nEstado: " + seleccionado.getEstado()
                    + "\nFecha: " + seleccionado.getFechaDesaparicion()
                    + "\nProvincia: " + seleccionado.getProvincia()
                    + "\nCaracterísticas: " + seleccionado.getCaracteristicas());
            return;
        }
        StringBuilder texto = new StringBuilder();
        texto.append("Código: ").append(seleccionado.getCodigo())
                .append(" | Nombre: ").append(seleccionado.getNombre())
                .append(" | Edad: ").append(seleccionado.getEdad())
                .append(" | Estado: ").append(seleccionado.getEstado())
                .append(" | Desaparición: ").append(seleccionado.getFechaDesaparicion())
                .append(' ').append(texto(seleccionado.getHoraDesaparicion()))
                .append(" | Salud: ").append(seleccionado.getSalud())
                .append(" | Provincia: ").append(seleccionado.getProvincia())
                .append(" | Lugar: ").append(seleccionado.getLugar())
                .append(" | Características: ").append(seleccionado.getCaracteristicas())
                .append(" | Contacto: ").append(seleccionado.getContactoFamiliar())
                .append(" | Registrado: ").append(texto(seleccionado.getFechaHoraRegistro()));
        for (int indice = 0; indice < seleccionado.getNumeroActualizaciones(); indice++) {
            texto.append("\nHistorial: ").append(seleccionado.getFechaUltimaActualizacion(indice))
                    .append(" - ").append(seleccionado.getMotivoUltimaActualizacion(indice));
        }
        detalle.setText(texto.toString());
    }

    @FXML
    private void actualizarRecomendaciones() {
        StringBuilder texto = new StringBuilder();
        agregarRecomendaciones(texto, "Búsqueda (hasta 24 h)", casos.recomendacionBusqueda());
        agregarRecomendaciones(texto, "Análisis y búsqueda (24-48 h)",
                casos.recomendacionAnalisisYBusqueda());
        agregarRecomendaciones(texto, "Análisis (más de 48 h)", casos.recomendacionAnalisis());
        recomendaciones.setText(texto.toString());
        mostrar("Recomendaciones actualizadas.");
    }

    @FXML
    private void limpiarFiltro() {
        estadoFiltro.clear();
        provinciaFiltro.clear();
        codigoFiltro.clear();
        actualizarLista();
        mostrar("");
    }

    @FXML
    private void actualizarLista() {
        ArrayList<Caso> registros = casos == null ? null : casos.consultar();
        tablaCasos.setItems(FXCollections.observableArrayList(
                registros == null ? new ArrayList<Caso>() : registros));
    }

    private void agregarRecomendaciones(StringBuilder destino, String titulo,
            ArrayList<ModuloCasos.PrioridadCaso> prioridades) {
        destino.append(titulo).append('\n');
        if (prioridades.isEmpty()) {
            destino.append("Sin casos en este grupo.\n\n");
            return;
        }
        for (ModuloCasos.PrioridadCaso prioridad : prioridades) {
            Caso caso = prioridad.getCaso();
            destino.append("Caso ").append(caso.getCodigo()).append(" | ")
                    .append(caso.getNombre()).append(" | ")
                    .append(caso.getFechaDesaparicion()).append(' ')
                    .append(texto(caso.getHoraDesaparicion())).append(" | ")
                    .append(caso.getSalud()).append(" | ")
                    .append(String.format("%.1f h", prioridad.getHorasAjustadas())).append('\n');
        }
        destino.append('\n');
    }

    private void columna(String titulo, Function<Caso, ?> valor) {
        TableColumn<Caso, String> columna = new TableColumn<>(titulo);
        columna.setCellValueFactory(fila -> new ReadOnlyStringWrapper(texto(valor.apply(fila.getValue()))));
        tablaCasos.getColumns().add(columna);
    }

    private void configurarAcceso(Modulo modulo, int opcion, javafx.scene.Node nodo) {
        boolean permitido = tieneOpcion(modulo, opcion);
        nodo.setVisible(permitido);
        nodo.setManaged(permitido);
    }

    private boolean tieneOpcion(Modulo modulo, int opcion) {
        for (int permitida : PermisosTerminal.opcionesModulo(usuario, modulo)) {
            if (permitida == opcion) return true;
        }
        return false;
    }

    private void limpiarRegistro() {
        nombre.clear(); edad.clear(); caracteristicas.clear(); fecha.setValue(null);
        hora.clear(); salud.getSelectionModel().clearSelection(); provincia.clear();
        lugar.clear(); contacto.clear();
    }

    private int entero(String valor, String campo) {
        try {
            return Integer.parseInt(valor.trim());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Ingresa un número válido para " + campo + ".");
        }
    }

    private void validarHora(String valor) {
        try {
            LocalTime.parse(valor);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("La hora debe tener formato HH:mm.");
        }
    }

    private void validarContacto(String valor) {
        if (!valor.matches("[0-9]{10}")) {
            throw new IllegalArgumentException("El contacto debe tener exactamente 10 dígitos.");
        }
    }

    private boolean vacio(TextField campo) {
        return campo.getText() == null || campo.getText().trim().isEmpty();
    }

    private String valor(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }

    private void mostrar(String mensaje) {
        feedback.setText(mensaje);
    }
}