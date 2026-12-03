package modelo;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

// ======================================================
// MODULO 1: GESTION Y ESTADO DE CASOS
// Responsable: Leonardo Flores Gaona.
// RF01: Registrar y consultar casos.
// RF02: Actualizar el estado del caso.
// -- Agregados -----------------------------------------
// RF03: Filtros de busqueda avanzados.
// RF04: Estadisticas y alertas de casos criticos/prolongados.
// ======================================================

public class ModuloCasos {
    
    //* Atributos //
    private Caso[] casos;
    private int cantidad;
    private int siguienteCodigo;

    //* Constructor //
    public ModuloCasos() {
        casos = new Caso[100];
        cantidad = 0;
        siguienteCodigo = 1;
    }

    //! Temporal, para pruebas en terminal //
    public void menu(Scanner teclado) {
        int opcion = 0;
        while (opcion != 6) {
            System.out.println("\n--- MODULO 1: CASOS ---");
            System.out.println("Responsable: Leonardo Flores Gaona");
            System.out.println("1. Registrar caso");
            System.out.println("2. Consultar casos");
            System.out.println("3. Actualizar estado");
            System.out.println("4. Buscar casos (Filtros avanzados)");
            System.out.println("5. Ver estadisticas y alertas de casos criticos");
            System.out.println("6. Volver al menu principal");
            System.out.print("Opcion: ");
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1: registrarCaso(teclado); break;
                case 2: consultarCasos(); break;
                case 3: actualizarEstado(teclado); break;
                case 4: menuBusquedaAvanzada(teclado); break;
                case 5: mostrarEstadisticasYAlertas(); break;
                case 6: break;
                default: System.out.println("Opcion incorrecta.");
            }
        }
    }

    //! Temporal, submenu para gestionar las opciones de busqueda.
    private void menuBusquedaAvanzada(Scanner teclado) {
        System.out.println("\n--- FILTROS DE BUSQUEDA AVANZADA ---");
        System.out.println("1. Buscar por Provincia");
        System.out.println("2. Buscar por Estado y Provincia");
        System.out.print("Seleccione una opcion: ");
        int op = teclado.nextInt();
        teclado.nextLine();

        if (op == 1) {
            System.out.print("Ingrese la provincia: ");
            String prov = teclado.nextLine();
            buscarCasos(prov);
        } else if (op == 2) {
            System.out.print("Ingrese el estado (Abierto / En seguimiento / Cerrado): ");
            String est = teclado.nextLine();
            System.out.print("Ingrese la provincia: ");
            String prov = teclado.nextLine();
            buscarCasos(est, prov);
        } else {
            System.out.println("Opcion no valida.");
        }
    }

    //? RF01: solicita los datos y crea un objeto Caso.
    private void registrarCaso(Scanner teclado) {
        if (cantidad == casos.length) {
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

        casos[cantidad] = new Caso(siguienteCodigo, nombre, edad,
                caracteristicas, fecha, lugar, contacto, provincia);
        System.out.println("Caso registrado con codigo: " + siguienteCodigo);
        cantidad++;
        siguienteCodigo++;
    }

    //? RF01: presenta todos los casos registrados.
    public void consultarCasos() {
        if (cantidad == 0) {
            System.out.println("Todavia no existen casos registrados.");
        } else {
            for (int i = 0; i < cantidad; i++) {
                casos[i].mostrarCaso();
            }
        }
    }

    //? RF02: cambia el estado del caso y conserva el motivo en pantalla.
    private void actualizarEstado(Scanner teclado) {
        System.out.print("Codigo del caso: ");
        int codigo = teclado.nextInt();
        teclado.nextLine();

        Caso caso = buscarCaso(codigo);
        if (caso == null) {
            System.out.println("No se encontro el caso.");
            return;
        }

        System.out.println("1. Abierto");
        System.out.println("2. En seguimiento");
        System.out.println("3. Cerrado");
        System.out.print("Nuevo estado: ");
        int opcion = teclado.nextInt();
        teclado.nextLine();

        System.out.print("Motivo del cambio: ");
        String motivo = teclado.nextLine();

        if (opcion == 1) caso.setEstado("Abierto");
        else if (opcion == 2) caso.setEstado("En seguimiento");
        else if (opcion == 3) {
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

        System.out.println("Estado actualizado. Motivo registrado: " + motivo);
    }

    //? RF03: Busca un caso usando su codigo.
    public Caso buscarCaso(int codigo) {
        for (int i = 0; i < cantidad; i++) {
            if (casos[i].getCodigo() == codigo) {
                return casos[i];
            }
        }
        return null;
    }

    //? RF03: Busca un caso por provincia.
    public void buscarCasos(String provinciaBuscada) {
        boolean encontrado = false;
        System.out.println("\n--- RESULTADOS PARA PROVINCIA: " + provinciaBuscada + " ---");
        for (int i = 0; i < cantidad; i++) {
            if (casos[i].getProvincia().equalsIgnoreCase(provinciaBuscada)) {
                casos[i].mostrarCaso();
                encontrado = true;
            }
        }
        if (!encontrado) {
            System.out.println("No se encontraron casos en esta provincia.");
        }
    }

    //? RF03: Busca un caso por estado y provincia.
    public void buscarCasos(String estadoBuscado, String provinciaBuscada) {
        boolean encontrado = false;
        System.out.println("\n--- RESULTADOS PARA ESTADO: " + estadoBuscado + " Y PROVINCIA: " + provinciaBuscada + " ---");
        for (int i = 0; i < cantidad; i++) {
            if (casos[i].getEstado().equalsIgnoreCase(estadoBuscado) &&
                casos[i].getProvincia().equalsIgnoreCase(provinciaBuscada)) {
                casos[i].mostrarCaso();
                encontrado = true;
            }
        }
        if (!encontrado) {
            System.out.println("No se encontraron casos con esos filtros.");
        }
    }

    //? RF04: Muestra estadisticas generales y detecta casos criticos abiertos por mas de 30 dias.
    public void mostrarEstadisticasYAlertas() {
        if (cantidad == 0) {
            System.out.println("No hay casos registrados para generar estadisticas.");
            return;
        }

        int abiertos = 0;
        int enSeguimiento = 0;
        int cerrados = 0;
        LocalDate hoy = LocalDate.now();

        System.out.println("\n--- ESTADISTICAS Y ALERTAS DEL SISTEMA ---");
        for (int i = 0; i < cantidad; i++) {
            String est = casos[i].getEstado();
            if (est.equalsIgnoreCase("Abierto")) abiertos++;
            else if (est.equalsIgnoreCase("En seguimiento")) enSeguimiento++;
            else if (est.equalsIgnoreCase("Cerrado")) cerrados++;

            // Alerta de casos abiertos/en seguimiento con mas de 30 dias de antiguedad
            if (!est.equalsIgnoreCase("Cerrado")) {
                try {
                    LocalDate fechaDesap = LocalDate.parse(casos[i].getFechaDesaparicion());
                    long diasTranscurridos = ChronoUnit.DAYS.between(fechaDesap, hoy);
                    if (diasTranscurridos > 30) {
                        System.out.println("[ALERTA] Caso Critico Prolongado (Codigo: " + casos[i].getCodigo() + 
                                           ") - " + diasTranscurridos + " dias sin resolver.");
                    }
                } catch (Exception e) {
                    // Si el formato de fecha ingresado no es AAAA-MM-DD exacto, evita detener el programa
                }
            }
        }

        System.out.println("Total de casos: " + cantidad);
        System.out.println("- Abiertos: " + abiertos);
        System.out.println("- En seguimiento: " + enSeguimiento);
        System.out.println("- Cerrados: " + cerrados);
    }

    // Consulta cada caso por posicion
    public Caso obtenerCaso(int posicion) {
        if (posicion >= 0 && posicion < cantidad) {
            return casos[posicion];
        }
        return null;
    }

    public int getCantidad() {return cantidad;}

    public void conectarEvidencias(GestionEvidencias gestionEvidencias) {
    }
}