package negocio;

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

import modelo.casos.Caso;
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
    private int siguienteCodigo;

    //* Constructor //
    public ModuloCasos() {
        casos = new ArrayList<>();
        cantidad = 0;
        siguienteCodigo = 1;
    }

    //? RF01: solicita los datos y crea un objeto Caso.
    public void registrarCaso(Scanner teclado) {

        if (cantidad == casos.size()) {
            System.out.println("No hay espacio para mas casos.");
            return;
        }

        System.out.print("Nombre de la persona: ");
        String nombre = teclado.nextLine();
        System.out.print("Edad: ");
        int edad = teclado.nextInt();
        teclado.nextLine();
        System.out.print("Caracteristicas fisicas: ");
        String caracteristicas = teclado.nextLine();
        System.out.print("Fecha de desaparicion (AAAA-MM-DD): ");
        String fecha = teclado.nextLine();
        System.out.print("Ultimo lugar conocido: ");
        String lugar = teclado.nextLine();
        System.out.print("Contacto familiar: ");
        String contacto = teclado.nextLine();
        System.out.print("Provincia: ");
        String provincia = teclado.nextLine();

        // Validaciones basicas
        if (nombre.equals("") || edad < 0 || fecha.equals("") ||
                lugar.equals("") || provincia.equals("")) {
            System.out.println("Datos incorrectos. Revise los campos.");
            return;
        }

        casos.add(new Caso(siguienteCodigo, nombre, edad,
                caracteristicas, fecha, lugar, contacto, provincia));
        System.out.println("Caso registrado con codigo: " + siguienteCodigo);
        cantidad++;
        siguienteCodigo++;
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

    //? RF02: cambia el estado del caso y conserva el motivo en pantalla.
    public void actualizarEstado(Scanner teclado) {
        System.out.print("Codigo del caso: ");
        int codigo = teclado.nextInt();
        teclado.nextLine();

        Caso caso = buscarCaso(codigo);
        if (caso == null) {
            System.out.println("No se encontro el caso.");
            return;
        }

        System.out.println("\n--- NUEVO ESTADO ---");
        System.out.println("Estado actual: " + caso.getEstado());
        System.out.println("1. Abierto");
        System.out.println("2. En seguimiento");
        System.out.println("3. Cerrado");
        System.out.print("Nuevo estado: ");
        int opcion = teclado.nextInt();
        teclado.nextLine();

        if (opcion == 1) {
            // Comprobar que el caso no esté ya abierto antes de cambiarlo
            if (caso.getEstado().equals("Abierto")) {
                System.out.println("El caso ya está en estado 'Abierto'. No se realizaron cambios.");
                return;
            }

            caso.setEstado("Abierto");

        } else if (opcion == 2) {
            // Comprobar que el caso no esté ya en seguimiento antes de cambiarlo
            if (caso.getEstado().equals("En seguimiento")) {
                System.out.println("El caso ya está en estado 'En seguimiento'. No se realizaron cambios.");
                return;
            }
            caso.setEstado("En seguimiento");

        } else if (opcion == 3) {

            // Comprobar que el caso no esté ya cerrado antes de cambiarlo
            if (caso.getEstado().equals("Cerrado")) {
                System.out.println("El caso ya está en estado 'Cerrado'. No se realizaron cambios.");
                return;
            }

            System.out.print("¿El respaldo fue revisado por personal autorizado? (si/no): ");
            String respaldo = teclado.nextLine();
            if (!respaldo.equalsIgnoreCase("si")) {
                System.out.println("No se puede cerrar el caso sin respaldo revisado.");
                return;
            }
            caso.setEstado("Cerrado");
        } else {

            System.out.println("Estado incorrecto.");
            return;
        }

        System.out.println("Motivo del cambio: ");
        System.out.println("1. Encontrado");
        System.out.println("2. Fallido");
        System.out.println("3. Motivo personalizado");
        System.out.print("Seleccione una opcion: ");
        opcion = teclado.nextInt();
        teclado.nextLine();

        if (opcion == 1) {
            caso.setMotivoUltimaActualizacion("Encontrado");

        } else if (opcion == 2) {
            caso.setMotivoUltimaActualizacion("Fallido");

        } else if (opcion == 3) {
            System.out.print("Ingrese el motivo personalizado: ");
            String motivoPersonalizado = teclado.nextLine();
            caso.setMotivoUltimaActualizacion(motivoPersonalizado);

        } else {
            System.out.println("Opcion de motivo incorrecta.");
            return;
        }

        System.out.println("Estado actualizado. Motivo registrado: " + caso.getMotivoUltimaActualizacion());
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
    public void mostrarAlertas() {
        if (cantidad == 0) {
            System.out.println("No hay casos registrados para generar alertas.");
            return;
        }

        LocalDate hoy = LocalDate.now();
        boolean hayAlertas = false;

        System.out.println("\n--- ALERTAS DE CASOS CRITICOS ---");
        for (int i = 0; i < cantidad; i++) {
            String estado = casos.get(i).getEstado();

            if (!estado.equalsIgnoreCase("Cerrado")) {
                try {
                    LocalDate fechaDesaparicion = LocalDate.parse(casos.get(i).getFechaDesaparicion());
                    long diasTranscurridos = ChronoUnit.DAYS.between(fechaDesaparicion, hoy);
                    if (diasTranscurridos > 30) {
                        System.out.println("[ALERTA] Caso Critico Prolongado (Codigo: " + casos.get(i).getCodigo() +
                                           ") - " + diasTranscurridos + " dias sin resolver.");
                        hayAlertas = true;
                    }
                } catch (Exception e) {
                    // Si el formato de fecha no es AAAA-MM-DD exacto, no se genera una alerta.
                }
            }
        }

        if (!hayAlertas) {
            System.out.println("No existen casos criticos prolongados.");
        }
    }

    // Consulta cada caso por posicion
    public Caso obtenerCaso(int posicion) {
        if (posicion >= 0 && posicion < cantidad) {
            return casos.get(posicion);
        }
        return null;
    }

    public int getCantidad() {return cantidad;}

    public int cargarCasos(ArrayList<Caso> casosCargados){

        if (casosCargados != null) {
            
            this.casos = casosCargados;
            this.cantidad = casosCargados.size();

            // Actualizar el siguienteCodigo al valor máximo de los códigos existentes + 1
            this.siguienteCodigo = casosCargados.stream().mapToInt(Caso::getCodigo).max().orElse(0) + 1;
        
            return cantidad;
        
        } else {
            return -1;

        }

    }

    public void conectarEvidencias(GestionEvidencias gestionEvidencias) {}

}