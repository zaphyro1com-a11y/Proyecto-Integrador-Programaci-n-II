package negocio;

// Responsable de la clase y sus metodos: Rut Cuvi.
// Modulo 5: estadisticas y reportes basicos.

import modelo.evidencias.GestionEvidencias;


public class ModuloEstadisticas {

    public int contarCasosPorEstado(ModuloCasos casos, String estadoBuscado) {
        int cantidad = 0;
        for (int i = 0; i < casos.getCantidad(); i++) {
            if (casos.obtenerCaso(i).getEstado().equals(estadoBuscado)) {
                cantidad++;
            }
        }
        return cantidad;
    }

    public int contarEvidenciasPorEstado(GestionEvidencias evidencias, String estadoBuscado) {
        int cantidad = 0;
        for (int i = 0; i < evidencias.getCantidad(); i++) {
            if (evidencias.obtenerEvidencia(i).getEstado().equals(estadoBuscado)) {
                cantidad++;
            }
        }
        return cantidad;
    }

}
