package negocio;

// Responsable de la clase y sus metodos: Rut Cuvi.
// Modulo 5: estadisticas y reportes basicos.

import modelo.evidencias.GestionEvidencias;
import modelo.casos.Caso;

public class ModuloEstadisticas {

    public int contarCasosPorEstado(ModuloCasos modCasos, String estadoBuscado) {
        
        int cantidad = 0;
        Caso[] casos = modCasos.getCasos();

        for (Caso caso : casos) {
            if (caso.getEstado().equals(estadoBuscado)) {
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
