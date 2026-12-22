package negocio;

// Responsable de la clase y sus metodos: Gabriel Rivera.
// Modulo 2: registro, consulta y revision de avistamientos.

import modelo.avistamientos.Avistamiento;
import modelo.avistamientos.Avistamiento.estadoAvistamiento;

import java.util.ArrayList;

public class ModuloAvistamientos {

    //* Atributos */
    private ArrayList<Avistamiento> avistamientos = new ArrayList<>();
    private int cantidad = 0;

    //* Propiedades */
    public int getCantidad() { return cantidad; }

    //* Metodos */

    // Registra un Avistamiento, Devuelve el codigo de la accion creada, si falla devuelve -1
    public int registrar(ModuloCasos casos, int codigoCaso, String descripcion, String lugar, String fecha, String hora, String contacto) {

        //! Tamaño de avistamientos ilimitado (ArrayList)/
        //if (cantidad >= avistamientos.size()) { System.out.println("Sin espacio."); return; }
        
        // Validar Relacion entre caso y avistamiento
        if (casos.buscarCaso(codigoCaso) == null) { return -1; }
        
        // Validar los datos
        if (descripcion.equals("") || lugar.equals("") || fecha.equals("")) { return -1; }
        
        // Guardar Nuevo Avistamiento

        int codigoAvistamiento= getSiguienteCodigo();

        avistamientos.add(new Avistamiento(codigoAvistamiento, codigoCaso, descripcion, lugar, fecha, hora, contacto));
        
        cantidad++;

        return codigoAvistamiento;
    }
    
    private int getSiguienteCodigo(){

        int codigoMayor = 0;

        for (Avistamiento avistamiento : avistamientos) {
            if (avistamiento.getCodigo() > codigoMayor) codigoMayor = avistamiento.getCodigo();
        }

        return codigoMayor + 1;

    }

    // Devuelve un avistamiento segun su codigo
    public Avistamiento buscar(int codigo) {
        for (int i = 0; i < cantidad; i++) if (avistamientos.get(i).getCodigo() == codigo) return avistamientos.get(i);
        return null;
    }

    // Devuelve la lista de avistamientos asignada a un caso, devuelve null si no encuentra ninguno.
    public ArrayList<Avistamiento> buscarPorCaso(int codigoCaso){

        ArrayList<Avistamiento> resultado = new ArrayList<>();

        for (Avistamiento avistamiento: avistamientos){
            if(avistamiento.getCodigoCaso() == codigoCaso){
                resultado.add(avistamiento);

            }
        }

        // Comprobar contenido
        if(resultado.isEmpty()) {return null;}

        return resultado;
    }

    // Devuelve un arreglo Estatico de avistamientos.
    public Avistamiento[] consultar() {
        if (cantidad == 0) return null;

        Avistamiento[] resultado = avistamientos.toArray(new Avistamiento[0]);
        return resultado;
    }
    
    // Recibe el codigo de un avistamiento y modifica su estado. Devuelve 0 si tuvo exito o -1 si falló
    public int actualizar(int codigoAvistamiento, estadoAvistamiento estado) {
        
        // Buscar
        Avistamiento a = buscar(codigoAvistamiento);

        // Comprobar
        if (a == null) { return -1; }

        // Asignar Estado
        if (estado == estadoAvistamiento.PENDIENTE) a.setEstado("Pendiente");
        else if (estado == estadoAvistamiento.VERIFICADO) a.setEstado("Verificado");
        else if (estado == estadoAvistamiento.DESCARTADO) a.setEstado("Descartado");
        else {  return -1; }
        
        return 0;
    }

    // Detecta avistamientos duplicados en un caso y descarta las repeticiones posteriores.
    // Devuelve la lista de duplicados o null si no encuentra ninguno.
    public ArrayList<Avistamiento> descartarDuplicados(int codigoCaso){

        ArrayList<Avistamiento> avistamientosCaso = buscarPorCaso(codigoCaso);
        if (avistamientosCaso == null) { return null; }

        ArrayList<Avistamiento> duplicados = new ArrayList<>();

        for (int i = 0; i < avistamientosCaso.size(); i++) {
            Avistamiento actual = avistamientosCaso.get(i);
            boolean esDuplicado = false;

            for (int j = 0; j < i; j++) {
                Avistamiento anterior = avistamientosCaso.get(j);
                if (java.util.Objects.equals(actual.getDescripcion(), anterior.getDescripcion())
                    && java.util.Objects.equals(actual.getFecha(), anterior.getFecha())
                    && java.util.Objects.equals(actual.getHora(), anterior.getHora())
                    && java.util.Objects.equals(actual.getLugar(), anterior.getLugar())
                    && java.util.Objects.equals(actual.getContacto(), anterior.getContacto())) {
                    esDuplicado = true;
                    break;
                }
            }

            if (esDuplicado) {
                actualizar(actual.getCodigo(), estadoAvistamiento.DESCARTADO);
                duplicados.add(actual);
            }
        }

        return duplicados.isEmpty() ? null : duplicados;
    }

    // Elimina un avistamiento de la lista
    // Usar solo para eliminar duplicados u en ptras circunstancias
    //Devuelve -1 si no encontro el avistamiento, 1 si hubo exito
    public int eliminarAvistamiento(int codigoAvistamiento){

        Avistamiento avistamiento = buscar(codigoAvistamiento);

        if(avistamiento == null) {return -1;}

        if(avistamientos.remove(avistamiento)){
            return 1;

        }else { return -1; }
    
    }

    // LIMPIA el modulo y CARGA avistamientos desde "avistamientos.json" y los agrega al modulo.
    public int cargarAvistamientos(ArrayList<Avistamiento> avistamientosCargados) {
        if (avistamientosCargados == null) return -1;
        avistamientos.clear();
        avistamientos.addAll(avistamientosCargados);
        cantidad = avistamientos.size();
        return cantidad;
    }

}
