package negocio;

//* Imports */
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
// locales
import modelo.casos.Caso;
import modelo.casos.Caso.estadoCasos;
import modelo.evidencias.GestionEvidencias;

// ======================================================
// MODULO 1: GESTION Y ESTADO DE CASOS
// Responsable: Leonardo Flores Gaona.
// RF01: Registrar y consultar casos.
// RF02: Actualizar el estado del caso.
// -- Agregados -----------------------------------------
// RF03: Filtros de busqueda avanzados.
// ======================================================

public class ModuloCasos {
    
    //* Atributos //
    private ArrayList<Caso> casos;
    private int cantidad;

    //* Constructor //
    public ModuloCasos() {
        casos = new ArrayList<>();
        cantidad = 0;
 
    }

    //* Propiedades */

    public int getCantidad() {return cantidad;}

    public Caso[] getCasos() {
        
        Caso[] resultado = casos.toArray(new Caso[0]);
        return resultado; }

    //* Metodos */
    //? RF01: solicita los datos y crea un objeto Caso.
    // Devulve el codigo del caso creado o -1 si falló.
    public int registrarCaso(String nombre, int edad, String caracteristicas, String fecha, String lugar, String contacto, String provincia) {

        //! casos ahora es un ArrayList */
        /*if (cantidad == casos.size()) {
            System.out.println("No hay espacio para mas casos.");
            return;
        }*/

        // Validaciones basicas
        if (nombre.equals("") || edad < 0 || fecha.equals("") ||
                lugar.equals("") || provincia.equals("")) {
            return -1;
        }

        int codigoCaso = getSiguienteCodigo();

        casos.add(new Caso(codigoCaso, nombre, edad,
                caracteristicas, fecha, lugar, contacto, provincia));

        cantidad++;

        return codigoCaso;
    }

    //? RF01: presenta todos los casos registrados.
    // Devuelve un arreglo con todos los casos.
    public Caso[] consultar() {
        if (cantidad == 0) {
            return null;

        } else {
            
            Caso[] resultado= casos.toArray(new Caso[0]);

            return resultado;
        }
    }

    // Actualiza el estado y registra fecha y motivo como un par en el historial.
    public int actualizarEstado(int codigoCaso, estadoCasos estado, String motivo) {
        
        String nuevoEstado;

        // Buscar Caso
        Caso caso = buscarCaso(codigoCaso);
        if (caso == null) { return -1; }

        // Establecer el nuevo estado
        if (estado == estadoCasos.ABIERTO) {
            nuevoEstado = "Abierto";
        
        } else if (estado == estadoCasos.EN_SEGUIMIENTO) {
            nuevoEstado = "En seguimiento";
        
        } else if (estado == estadoCasos.CERRADO) {
            nuevoEstado = "Cerrado";
        
        } else { return -1; }

        // Comprobar el cambio de estado
        if (nuevoEstado.equalsIgnoreCase(caso.getEstado())) { return 0; }

        // Establecer motivo
        if (motivo.equalsIgnoreCase("encontrado")) {
            motivo = "Encontrado";

        } else if (motivo.equalsIgnoreCase("fallido")) {
            motivo = "Fallido";

        }

        //Asignar estado, motivo y fecha del cambio
        caso.setEstado(nuevoEstado);
        String fecha = LocalDate.now().toString();
        caso.setUltimaActualizacion(fecha, motivo);

        return 1;
    }

    //? RF03: Busca un caso usando su codigo. Devuelve el Caso
    public Caso buscarCaso(int codigo) {
        for (int i = 0; i < cantidad; i++) {
            if (casos.get(i).getCodigo() == codigo) {
                return casos.get(i);
            }
        }
        return null;
    }

    //? RF03: Busca un caso por provincia. Los muestra en pantalla.
    // Devuelve un arreglo con todos los casos.
    public ArrayList<Caso> buscarCasos(String provinciaBuscada) {
        ArrayList<Caso> encontrados = new ArrayList<>();

        if (provinciaBuscada == null) { return encontrados; }

        int limite = Math.min(cantidad, casos.size()); //prevenir que lamentar...

        for (int i = 0; i < limite; i++) {
            Caso actual = casos.get(i);
            if (actual != null && provinciaBuscada.equalsIgnoreCase(actual.getProvincia())) {
                encontrados.add(actual);
            }
        }

        if (encontrados.isEmpty()) { return null; }

        return encontrados;
    }

    //? RF03: Busca un caso por estado y provincia. Los muestra en pantalla.
    // Devuelve un arreglo con todos los casos.
    public ArrayList<Caso> buscarCasos(String estadoBuscado, String provinciaBuscada) {
        
        ArrayList<Caso> encontrados = new ArrayList<>();

        if (estadoBuscado == null || provinciaBuscada == null) { return encontrados; }

        int limite = Math.min(cantidad, casos.size()); //porsi
        for (int i = 0; i < limite; i++) {
            Caso actual = casos.get(i);
            if (actual != null
                    && estadoBuscado.equalsIgnoreCase(actual.getEstado())
                    && provinciaBuscada.equalsIgnoreCase(actual.getProvincia())) {
                encontrados.add(actual);
            }
        }

        return encontrados;
    }

    //? RF04: Detecta casos abiertos o en seguimiento con mas de 30 dias de antiguedad.
    // devuelve una lista de los casos obtenidos o null, si no encuentra.
    public ArrayList<Caso> mostrarAlertas() {
        
        // verificar casos
        if (cantidad == 0) { return null; }

        LocalDate hoy = LocalDate.now();
        boolean hayAlertas = false;
        ArrayList<Caso> resultado = new ArrayList<>();

        for (int i = 0; i < cantidad; i++) {
            String estado = casos.get(i).getEstado();

            if (!estado.equalsIgnoreCase("Cerrado")) {
                try {
                    LocalDate fechaDesaparicion = LocalDate.parse(casos.get(i).getFechaDesaparicion());
                    long diasTranscurridos = ChronoUnit.DAYS.between(fechaDesaparicion, hoy);
                    if (diasTranscurridos > 30) {

                        resultado.add(casos.get(i));

                        hayAlertas = true;
                    }
                } catch (Exception e) {
                    // Si el formato de fecha no es AAAA-MM-DD exacto, no se genera una alerta.
                }
            }
        }

        if (!hayAlertas) { return null; }
        return resultado;
    }

    // Devuelve un codigo disponible para el siguiente caso
    private int getSiguienteCodigo(){

        int codigoMayor = 0;

        for (Caso caso : casos) {
            if (caso.getCodigo() > codigoMayor) codigoMayor = caso.getCodigo();
        }

        return codigoMayor + 1;

    }

    public int cargarCasos(ArrayList<Caso> casosCargados){

        if (casosCargados != null) {
            
            this.casos = casosCargados;
            this.cantidad = casosCargados.size();

            return cantidad;
        
        } else {
            return -1;

        }

    }

    public void conectarEvidencias(GestionEvidencias gestionEvidencias) {}

}