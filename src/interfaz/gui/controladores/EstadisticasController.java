package interfaz.gui.controladores;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import modelo.evidencias.GestionEvidencias;
import modelo.users.Usuario;
import negocio.ModuloAcciones;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;
import negocio.ModuloEstadisticas;

public class EstadisticasController {

    @FXML private Label totalCasos;
    @FXML private Label totalAvistamientos;
    @FXML private Label totalAcciones;
    @FXML private Label totalEvidencias;
    @FXML private Label casosAbiertos;
    @FXML private Label casosSeguimiento;
    @FXML private Label casosCerrados;
    @FXML private Label evidenciasPendientes;
    @FXML private Label evidenciasVerificadas;
    @FXML private Label evidenciasDescartadas;
    @FXML private VBox seccionEvidencias;
    @FXML private Label feedback;

    private ModuloCasos casos;
    private ModuloAvistamientos avistamientos;
    private ModuloAcciones acciones;
    private GestionEvidencias evidencias;
    private ModuloEstadisticas estadisticas;

    public void configurar(Usuario usuario, ModuloCasos casos,
            ModuloAvistamientos avistamientos, ModuloAcciones acciones,
            GestionEvidencias evidencias, ModuloEstadisticas estadisticas) {
        this.casos = casos;
        this.avistamientos = avistamientos;
        this.acciones = acciones;
        this.evidencias = evidencias;
        this.estadisticas = estadisticas;
        boolean mostrarConteoCasos = tieneOpcion(usuario, 2);
        boolean mostrarConteoEvidencias = tieneOpcion(usuario, 3);
        casosAbiertos.getParent().setVisible(mostrarConteoCasos);
        casosAbiertos.getParent().setManaged(mostrarConteoCasos);
        seccionEvidencias.setVisible(mostrarConteoEvidencias);
        seccionEvidencias.setManaged(mostrarConteoEvidencias);
        actualizar();
    }

    @FXML
    private void actualizar() {
        totalCasos.setText(String.valueOf(casos.getCantidad()));
        totalAvistamientos.setText(String.valueOf(Math.max(0, avistamientos.getCantidad())));
        totalAcciones.setText(String.valueOf(Math.max(0, acciones.getCantidad())));
        totalEvidencias.setText(String.valueOf(evidencias.getCantidad()));
        casosAbiertos.setText("Abierto: " + estadisticas.contarCasosPorEstado(casos, "Abierto"));
        casosSeguimiento.setText("En seguimiento: "
                + estadisticas.contarCasosPorEstado(casos, "En seguimiento"));
        casosCerrados.setText("Cerrado: " + estadisticas.contarCasosPorEstado(casos, "Cerrado"));
        evidenciasPendientes.setText("Pendiente: "
                + estadisticas.contarEvidenciasPorEstado(evidencias, "Pendiente"));
        evidenciasVerificadas.setText("Verificada: "
                + estadisticas.contarEvidenciasPorEstado(evidencias, "Verificada"));
        evidenciasDescartadas.setText("Descartada: "
                + estadisticas.contarEvidenciasPorEstado(evidencias, "Descartada"));
        feedback.setText("Estadísticas actualizadas.");
    }

    private boolean tieneOpcion(Usuario usuario, int opcion) {
        for (int permitida : interfaz.terminal.PermisosTerminal.opcionesModulo(usuario,
                interfaz.terminal.PermisosTerminal.Modulo.ESTADISTICAS)) {
            if (permitida == opcion) return true;
        }
        return false;
    }
}