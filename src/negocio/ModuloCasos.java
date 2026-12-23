package negocio;

//* Imports */
import java.util.ArrayList;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
// locales
import modelo.casos.Caso;
import modelo.casos.Caso.estadoCasos;

// ======================================================
// MODULO 1: GESTION Y ESTADO DE CASOS
// Responsable: Leonardo Flores Gaona.
// RF01: Registrar y consultar casos.
// RF02: Actualizar el estado del caso.
// -- Agregados -----------------------------------------
// RF03: Filtros de busqueda avanzados.
// RF04: Recomendaciones de accion por caso.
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

    public ModuloCasos(ArrayList<Caso> casos){
        this.casos = casos;
        cantidad = casos.size();

    }

    //* Propiedades */

    public int getCantidad() {return cantidad;}

    public Caso[] getCasos() {
        
        Caso[] resultado = casos.toArray(new Caso[0]);
        return resultado; }

    //* Metodos */
    //? RF01: solicita los datos y crea un objeto Caso.
    // Devulve el codigo del caso creado o -1 si falló.
    public int registrarCaso(String nombre, int edad, String caracteristicas, String fecha,
                             String horaDesaparicion, String salud, String lugar,
                             String contacto, String provincia) {

        if (nombre == null || nombre.trim().isEmpty() || edad < 0 || edad > 110
                || caracteristicas == null || caracteristicas.trim().isEmpty()
                || lugar == null || lugar.trim().isEmpty()
                || contacto == null || contacto.trim().isEmpty()
                || provincia == null || provincia.trim().isEmpty()
                || !saludValida(salud) || "No confirmado".equalsIgnoreCase(salud)) {
            return -1;
        }

        String fechaNormalizada;
        String horaNormalizada;
        try {
            fechaNormalizada = LocalDate.parse(fecha).toString();
            horaNormalizada = LocalTime.parse(horaDesaparicion)
                    .format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException | NullPointerException e) {
            return -1;
        }

        int codigoCaso = getSiguienteCodigo();
        String fechaHoraRegistro = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        casos.add(new Caso(codigoCaso, nombre, edad,
                caracteristicas, fechaNormalizada, horaNormalizada, fechaHoraRegistro,
                salud, lugar, contacto, provincia, "Abierto", new String[0], new String[0]));

        cantidad++;

        return codigoCaso;
    }

    //? RF01: presenta todos los casos registrados.
    // Devuelve un arreglo con todos los casos.
    public ArrayList<Caso> consultar() {
        if (cantidad == 0) {
            return null;

        } else { return casos; }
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

        if (estadoBuscado == null || provinciaBuscada == null) { return null; }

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

    public ArrayList<PrioridadCaso> recomendacionBusqueda() {
        return recomendacionBusqueda(LocalDateTime.now());
    }

    public ArrayList<PrioridadCaso> recomendacionBusqueda(LocalDateTime referencia) {
        return obtenerRecomendaciones(referencia, 0, 24);
    }

    public ArrayList<PrioridadCaso> recomendacionAnalisisYBusqueda() {
        return recomendacionAnalisisYBusqueda(LocalDateTime.now());
    }

    public ArrayList<PrioridadCaso> recomendacionAnalisisYBusqueda(LocalDateTime referencia) {
        return obtenerRecomendaciones(referencia, 24, 48);
    }

    public ArrayList<PrioridadCaso> recomendacionAnalisis() {
        return recomendacionAnalisis(LocalDateTime.now());
    }

    public ArrayList<PrioridadCaso> recomendacionAnalisis(LocalDateTime referencia) {
        return obtenerRecomendaciones(referencia, 48, Double.POSITIVE_INFINITY);
    }

    private ArrayList<PrioridadCaso> obtenerRecomendaciones(LocalDateTime referencia,
                                                             double limiteInferior,
                                                             double limiteSuperior) {
        ArrayList<PrioridadCaso> resultado = new ArrayList<>();
        if (referencia == null) {
            return resultado;
        }

        int limiteCasos = Math.min(cantidad, casos.size());
        for (int i = 0; i < limiteCasos; i++) {
            Caso caso = casos.get(i);
            if (caso == null || caso.getEstado() == null
                    || caso.getEstado().equalsIgnoreCase("Cerrado")) {
                continue;
            }

            PrioridadCaso prioridad = calcularPrioridad(caso, referencia);
                boolean superaLimiteInferior = limiteInferior == 0
                    ? prioridad != null && prioridad.getHorasAjustadas() >= limiteInferior
                    : prioridad != null && prioridad.getHorasAjustadas() > limiteInferior;
                if (superaLimiteInferior
                    && prioridad.getHorasAjustadas() <= limiteSuperior) {
                resultado.add(prioridad);
            }
        }
        return resultado;
    }

    private PrioridadCaso calcularPrioridad(Caso caso, LocalDateTime referencia) {
        if (caso.getHoraDesaparicion() == null || caso.getHoraDesaparicion().trim().isEmpty()) {
            return null;
        }

        try {
            LocalDateTime desaparicion = LocalDate.parse(caso.getFechaDesaparicion())
                    .atTime(LocalTime.parse(caso.getHoraDesaparicion()));
            Duration transcurrido = Duration.between(desaparicion, referencia);
            if (transcurrido.isNegative()) {
                return null;
            }

            double horasTranscurridas = transcurrido.toMillis() / 3600000.0;
            int ajuste = 0;
            ArrayList<String> motivos = new ArrayList<>();
            if (caso.getEdad() < 16) {
                ajuste += 2;
                motivos.add("menor de 16 (-2 h)");
            }
            if (caso.getEdad() > 50) {
                ajuste += 2;
                motivos.add("mayor de 50 (-2 h)");
            }
            if ("Enfermo".equalsIgnoreCase(caso.getSalud())) {
                ajuste += 2;
                motivos.add("Enfermo (-2 h)");
            } else if ("Gravemente Enfermo".equalsIgnoreCase(caso.getSalud())) {
                ajuste += 4;
                motivos.add("Gravemente Enfermo (-4 h)");
            }

            double horasAjustadas = Math.max(0, horasTranscurridas - ajuste);
            return new PrioridadCaso(caso, horasTranscurridas, ajuste,
                    horasAjustadas, motivos);
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    private boolean saludValida(String salud) {
        return "Sano".equals(salud) || "Enfermo".equals(salud)
                || "Gravemente Enfermo".equals(salud)
                || "No confirmado".equals(salud);
    }

    public static final class PrioridadCaso {
        private final Caso caso;
        private final double horasTranscurridas;
        private final int ajusteHoras;
        private final double horasAjustadas;
        private final ArrayList<String> motivosAjuste;

        private PrioridadCaso(Caso caso, double horasTranscurridas, int ajusteHoras,
                              double horasAjustadas, ArrayList<String> motivosAjuste) {
            this.caso = caso;
            this.horasTranscurridas = horasTranscurridas;
            this.ajusteHoras = ajusteHoras;
            this.horasAjustadas = horasAjustadas;
            this.motivosAjuste = motivosAjuste;
        }

        public Caso getCaso() { return caso; }
        public double getHorasTranscurridas() { return horasTranscurridas; }
        public int getAjusteHoras() { return ajusteHoras; }
        public double getHorasAjustadas() { return horasAjustadas; }
        public String getMotivosAjuste() {
            return motivosAjuste.isEmpty() ? "Sin ajuste" : String.join(", ", motivosAjuste);
        }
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


}