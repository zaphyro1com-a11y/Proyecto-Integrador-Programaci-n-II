package negocio;

// Responsable de la clase y sus metodos: Matheo Cañarejo.
// Modulo 4: seguimiento de acciones de busqueda.

import java.util.ArrayList;

import modelo.busquedas.AccionBusqueda;
import modelo.busquedas.AccionBusqueda.estadosAcciones;

public class ModuloAcciones {

    //* Atributos */
    private ArrayList<AccionBusqueda> acciones = new ArrayList<>();
    private int cantidad = 0;

    //* Propiedades */
    public int getCantidad() { return cantidad; }

    //* Metodos */
    
    // Registra una Accion, devuelve el codigo de la accion creada o -1 si fallo.
    public int registrar(ModuloCasos casos, int codigoCaso, String actividad, String zona, String responsable, String fecha) {

        //! La cantidad de acciones es ilimitada ArrayList
        //if (cantidad >= acciones.size()) { System.out.println("Sin espacio."); return; }
        
        //Verificar la relacion entre datos
        if (casos.buscarCaso(codigoCaso) == null) { return -1; }
        
        // Verificar valores
        if (actividad.equals("") || zona.equals("") || responsable.equals("") || fecha.equals("")) { 
            return -1; 
        }

        // Agregar Accion
        int codigoAccion = getSiguienteCodigo();
        acciones.add(new AccionBusqueda(codigoAccion, codigoCaso, actividad, zona, responsable, fecha));
        cantidad++;

        return codigoAccion;
    }

    // Devuelve el siguiente codigo en funcion del ultimo codigo (el mayor de todas las acciones)
    private int getSiguienteCodigo() {

        int codigoMayor = 0;

        for (AccionBusqueda accion : acciones) {
            if (accion.getCodigo() > codigoMayor) codigoMayor = accion.getCodigo();
        }

        return codigoMayor + 1;
    }

    // Devuelve una AccionBusqueda en funcion del codigo ingresado, devuelve null si no lo encuentra
    public AccionBusqueda buscar(int codigo) {
        for (int i = 0; i < cantidad; i++) if (acciones.get(i).getCodigo() == codigo) return acciones.get(i);
        return null;
    }

    // Devuelve un arreglo estatico con todas las acciones del modulo
    public AccionBusqueda[] consultar() {
        if (cantidad == 0) return null;
        
        AccionBusqueda[] resultado = acciones.toArray(new AccionBusqueda[0]);

        return resultado;

    }

    // Actualiza una AccionBusqueda, devuelve 0 o -1 si falla
    public int actualizar(int codigo, estadosAcciones estado, String resultado) {
        
        // buscar Accion
        AccionBusqueda accion = buscar(codigo); 

        // Validar Accion
        if(accion == null) { return -1; }

        // Asignar un Estado a la accion
        if(estado == estadosAcciones.PENDIENTE){
            accion.setEstado("Pendiente");
        
        } else if(estado == estadosAcciones.EN_PROCESO){
            accion.setEstado("En Proceso");

        } else if(estado == estadosAcciones.FINALIZADA){
            accion.setEstado("Finalizada");

        } else { return -1; }
        
        // Asignar un avanze/resultado
        if (!resultado.equals("")) { accion.setResultado(resultado); }
        
        return 0;
    }

    // Carga acciones desde acciones.json y devuelve el numero de acciones en el modulo
    public int cargarAcciones(ArrayList<AccionBusqueda> accionesCargadas) {
        
        if (accionesCargadas != null) {
            acciones = accionesCargadas;
            cantidad = acciones.size();
        
        } else {
            acciones = null;
            cantidad = -1;
        }
        
        return cantidad;
    }

}
