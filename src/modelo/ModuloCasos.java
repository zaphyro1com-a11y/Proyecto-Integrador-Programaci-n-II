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
        while (opcion != 7) {
            System.out.println("\n--- MODULO 1: CASOS ---");
            System.out.println("Responsable: Leonardo Flores Gaona");
            System.out.println("1. Registrar caso");
            System.out.println("2. Consultar casos");
            System.out.println("3. Actualizar estado");
            System.out.println("4. Buscar casos");
            System.out.println("5. Ver estadisticas de casos");
            System.out.println("6. Ver alertas de casos criticos");
            System.out.println("7. Volver al menu principal");
            System.out.print("Opcion: ");
            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1: registrarCaso(teclado); break;
                case 2: consultarCasos(); break;
                case 3: actualizarEstado(teclado); break;
                case 4: menuBusquedaAvanzada(teclado); break;
                case 5: mostrarEstadisticas(); break;
                case 6: mostrarAlertas(); break;
                case 7: break;
                default: System.out.println("Opcion incorrecta.");
            }
        }
    }

    //! Temporal, submenu para gestionar las opciones de busqueda.
    private void menuBusquedaAvanzada(Scanner teclado) {

        // Comprobar si hay casos registrados antes de mostrar el menu de busqueda
        if (cantidad == 0) {
            System.out.println("Todavia no existen casos registrados. No se puede realizar busqueda.");
            return;
        }

        System.out.println("\n--- FILTROS DE BUSQUEDA AVANZADA ---");
        System.out.println("1. Buscar por Provincia");
        System.out.println("2. Buscar por Estado y Provincia");
        System.out.println("3. Buscar por Codigo");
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

        } else if (op == 3) {
            System.out.print("Ingrese el codigo del caso: ");
            int codigo = teclado.nextInt();
            teclado.nextLine();
            buscarCaso(codigo);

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
            if (casos[i].getCodigo() == codigo) {
                return casos[i];
            }
        }
        return null;
    }

    //? RF03: Busca un caso por provincia. Los muestra en pantalla.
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

    //? RF03: Busca un caso por estado y provincia. Los muestra en pantalla.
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

    //? RF04: Muestra las estadisticas generales de los casos.
    public void mostrarEstadisticas() {
        if (cantidad == 0) {
            System.out.println("No hay casos registrados para generar estadisticas.");
            return;
        }

        int abiertos = 0;
        int enSeguimiento = 0;
        int cerrados = 0;
        int exitos = 0;
        int fallidos = 0;

        //* Obtener datos de los casos y contarlos por estado y motivo
        for (int i = 0; i < cantidad; i++) {
            String estado = casos[i].getEstado();
            if (estado.equalsIgnoreCase("Abierto")) abiertos++;
            else if (estado.equalsIgnoreCase("En seguimiento")) enSeguimiento++;
            else if (estado.equalsIgnoreCase("Cerrado")) {
                cerrados++;
                if (casos[i].getMotivoUltimaActualizacion().equalsIgnoreCase("Encontrado")) {
                    exitos++;
                } else if (casos[i].getMotivoUltimaActualizacion().equalsIgnoreCase("Fallido")) {
                    fallidos++;
                }
            }
        }

        //* Calcular porcentajes
        double porcentajeAbiertos = (double) abiertos * 100 / cantidad;
        double porcentajeEnSeguimiento = (double) enSeguimiento * 100 / cantidad;
        double porcentajeCerrados = (double) cerrados * 100 / cantidad;
        double porcentajeExitosos = (double) exitos * 100 / cantidad;
        double porcentajeFallidos = (double) fallidos * 100 / cantidad;

        //* Analisis probabilistico
        //? probabilidad de que un caso al azar este abierto, cerrado o en seguimiento.
        double probabilidadCasoAbierto = (double) abiertos / cantidad * 100;
        double probabilidadCasoCerrado = (double) cerrados / cantidad * 100;
        double probabilidadCasoEnSeguimiento = (double) enSeguimiento / cantidad * 100;

        //? probabilidad de que un caso cerrado sea exitoso o fallido.
        double probabilidadCierreYExito = (double) exitos/(exitos + fallidos) * 100;
        double probabilidadCierreYFallo = 100 - probabilidadCierreYExito;

        //? probabilidad de que un caso en seguimiento se cierre exitosamente o falle.
        //! En desarrollo
        // hace falta crear un registro historico de los datos en seguimiento que hayan terminado en un cierre exitoso.


        System.out.println("\n--- ESTADISTICAS DE CASOS ---");
        System.out.println("Total de casos: " + cantidad);
        System.out.println("- Abiertos: " + abiertos);
        System.out.println("- En seguimiento: " + enSeguimiento);
        System.out.println("- Cerrados: " + cerrados);
        System.out.println("- Exitosos: " + exitos);
        System.out.println("- Fallidos: " + fallidos);
        System.out.println("\n--- PORCENTAJES ---");
        System.out.printf("- Porcentaje de casos abiertos: %.2f%%\n", porcentajeAbiertos);
        System.out.printf("- Porcentaje de casos en seguimiento: %.2f%%\n", porcentajeEnSeguimiento);
        System.out.printf("- Porcentaje de casos cerrados: %.2f%%\n", porcentajeCerrados);
        System.out.printf("- Porcentaje de casos exitosos: %.2f%%\n", porcentajeExitosos);
        System.out.printf("- Porcentaje de casos fallidos: %.2f%%\n", porcentajeFallidos);
        //System.out.println("\n--- ANALISIS PROBABILISTICO ---");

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
            String estado = casos[i].getEstado();

            if (!estado.equalsIgnoreCase("Cerrado")) {
                try {
                    LocalDate fechaDesaparicion = LocalDate.parse(casos[i].getFechaDesaparicion());
                    long diasTranscurridos = ChronoUnit.DAYS.between(fechaDesaparicion, hoy);
                    if (diasTranscurridos > 30) {
                        System.out.println("[ALERTA] Caso Critico Prolongado (Codigo: " + casos[i].getCodigo() +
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
            return casos[posicion];
        }
        return null;
    }

    public int getCantidad() {return cantidad;}

    public void conectarEvidencias(GestionEvidencias gestionEvidencias) {
    }
}