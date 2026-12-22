package negocio;

import java.time.LocalDate;

// Responsable de la clase y sus metodos: Sebastian Paredes Pacheco.
// Modulo 3: RF05 registro y RF06 revision de evidencias.

//* Imports */
import java.util.ArrayList;
// locales
import modelo.evidencias.GestionEvidencias;
import modelo.evidencias.Evidencia;

public class ModuloEvidencias {

    //* Atributos */
    public GestionEvidencias gestion;

    //* Constructor */
    public ModuloEvidencias(GestionEvidencias gestion) { this.gestion = gestion; }
 
    public int registrar(ModuloCasos casos, int codigoCaso, String tipo, String descripcion,
                    String procedencia, String fecha, String archivo) {
        
        // Comprobar relacion de datos
        if (casos.buscarCaso(codigoCaso) == null) { return -1; }
        
        //Guardar evidencia
        gestion.registrar(codigoCaso, tipo, descripcion, procedencia, fecha, archivo);
    
        return 1;
    }
    
    // Devuelve una evidencia segun el codigo
    public Evidencia buscar(int codigoEvidencia) {
        
        // buscar evidencia
        Evidencia resultado = gestion.buscar(codigoEvidencia);
        
        return resultado;
    }

    // Actualiza el estado de revision de una evidencia. Devuelve 1 si hubo exito o -1 si falló
    public int actualizarEstado(int codigoEvidencia, String estado, String justificacion, String userName){

        // Establecer estado
        if (estado.equalsIgnoreCase("Verificada")) estado = "Verificada";
        else if (estado.equalsIgnoreCase("Decartada")) estado = "Descartada";
        else { return -1; }

        // Establecer fecha
        String fecha = LocalDate.now().toString();

        // Actualizar info
        gestion.revisar(codigoEvidencia, estado, justificacion, userName, fecha);

        return 1;
    }

    // LIMPIA y CARGA evidencias al gesto de evidencias desde "evidencias.json"
    public int cargarEvidencias(ArrayList<Evidencia> evidenciasCargadas) {
        return gestion.cargarEvidencias(evidenciasCargadas);
    }

}
