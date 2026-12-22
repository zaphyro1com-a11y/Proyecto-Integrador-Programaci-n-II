package main;

import modelo.evidencias.GestionEvidencias;
import modelo.utilidades.LectorConsola;
import negocio.ModuloAcciones;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;
import negocio.ModuloEstadisticas;
import negocio.ModuloEvidencias;

import java.util.Scanner;

// Responsable: integracion grupal de los cinco modulos.
// Punto de entrada del Sistema de Gestion de Busqueda de Personas.

public class Main {
    public static void main(String[] args) {

        // Inicializacion de modulos y objetos necesarios para la ejecucion del sistema
        Scanner teclado = new Scanner(System.in);
        ModuloCasos casos = new ModuloCasos();
        ModuloAvistamientos avistamientos = new ModuloAvistamientos();
        GestionEvidencias gestionEvidencias = new GestionEvidencias();
        ModuloEvidencias evidencias = new ModuloEvidencias(gestionEvidencias);
        ModuloAcciones acciones = new ModuloAcciones();
        ModuloEstadisticas estadisticas = new ModuloEstadisticas();
        casos.conectarEvidencias(gestionEvidencias);

        // Cargar datos desde archivos JSON.
        casos.cargarCasos(persistencia.GestorArchivos.cargarCasos());
        avistamientos.cargarAvistamientos(persistencia.GestorArchivos.cargarAvistamientos());
        evidencias.cargarEvidencias(persistencia.GestorArchivos.cargarEvidencias());
        acciones.cargarAcciones(persistencia.GestorArchivos.cargarAcciones());
        
        int opcion = 0;
        
        while (opcion != 6) {
            
            mostrarMenuPrincipal();
            opcion = LectorConsola.numero(teclado, "Opcion: ");

            switch (opcion) {

                case 1: menuPrincipalCasos(teclado, casos); break;

                case 2: menuPrincipalAvistamientos(teclado, avistamientos, casos); break;

                case 3: menuPrincipalEvidencias(teclado, evidencias, casos); break;

                case 4: menuPrincipalAcciones(teclado, acciones, casos); break;

                case 5: menuPrincipalEstadisticas(teclado, estadisticas, casos, avistamientos, gestionEvidencias, acciones); break;

                case 6: System.out.println("Hasta luego."); break;

                default: System.out.println("Opcion incorrecta.");
            }
        }

        teclado.close();
    }

    //* Menu Principal */
    
    public static void mostrarMenuPrincipal() {
        System.out.println("\n===== SISTEMA DE BUSQUEDA DE PERSONAS =====");
        System.out.println("1. Casos - Leonardo Flores Gaona");
        System.out.println("2. Avistamientos - Gabriel Rivera");
        System.out.println("3. Evidencias - Sebastian Paredes Pacheco");
        System.out.println("4. Acciones de busqueda - Matheo Cañarejo");
        System.out.println("5. Estadisticas - Rut Cuvi");
        System.out.println("6. Salir");
    }

    //* MENUs De Los Modulos */

    public static void menuPrincipalAcciones(Scanner teclado, ModuloAcciones acciones, ModuloCasos casos) {

        int opcion = 0;
        while (opcion != 4) {

            System.out.println("\n--- MODULO 4: ACCIONES DE BUSQUEDA ---");
            System.out.println("Responsable: Matheo Cañarejo");
            System.out.println("1. Registrar accion\n2. Consultar acciones\n3. Actualizar accion\n4. Volver al menu principal");

            opcion = LectorConsola.numero(teclado, "Opcion: ");

            switch (opcion) {
                case 1: acciones.registrar(teclado, casos); break;
                case 2: acciones.consultar(); break;
                case 3: acciones.actualizar(teclado); break;
                case 4: break;
                default: System.out.println("Opcion incorrecta.");
            }
        }

    }

    public static void menuPrincipalAvistamientos(Scanner teclado, ModuloAvistamientos avistamientos, ModuloCasos casos) {

        int opcion = 0;
        while (opcion != 6) {

            System.out.println("\n--- MODULO 2: AVISTAMIENTOS ---");
            System.out.println("Responsable: Gabriel Rivera");
            System.out.println("1. Registrar avistamiento");
            System.out.println("2. Consultar avistamientos");
            System.out.println("3. Revisar avistamiento");
            System.out.println("4. Descartar Casos Duplicados");
            System.out.println("5. Limpiar/Eliminar Casos Descartados");
            System.out.println("6. Volver al menu principal");

            opcion = LectorConsola.numero(teclado, "Opcion: ");

            switch (opcion) {
                case 1: avistamientos.registrar(teclado, casos); break;
                case 2: avistamientos.consultar(); break;
                case 3: avistamientos.revisar(teclado); break;
                case 4: avistamientos.descartarDuplicados(teclado);break;
                case 5: avistamientos.limpiarDescartados();break;
                case 6: break;
                default: System.out.println("Opcion incorrecta.");
            }
        }

    } 

    public static void menuPrincipalCasos(Scanner teclado, ModuloCasos casos) {

        int opcion = 0;

        while (opcion != 6) {

            System.out.println("\n--- MODULO 1: CASOS ---");
            System.out.println("Responsable: Leonardo Flores Gaona");
            System.out.println("1. Registrar caso");
            System.out.println("2. Consultar casos");
            System.out.println("3. Actualizar estado");
            System.out.println("4. Buscar casos");
            System.out.println("5. Ver alertas de casos criticos");
            System.out.println("6. Volver al menu principal");
            System.out.print("Opcion: ");

            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {
                case 1: casos.registrarCaso(teclado); break;
                case 2: casos.consultar(); break;
                case 3: casos.actualizarEstado(teclado); break;
                case 4: menuCasos_Busqueda(teclado, casos); break;
                case 5: casos.mostrarAlertas(); break;
                case 6: break;
                default: System.out.println("Opcion incorrecta.");
            }
        }

    }

    public static void menuCasos_Busqueda(Scanner teclado, ModuloCasos casos) {

        // Comprobar si hay casos registrados antes de mostrar el menu de busqueda
        if (casos.getCantidad() == 0) {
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
            casos.buscarCasos(prov);

        } else if (op == 2) {
            System.out.print("Ingrese el estado (Abierto / En seguimiento / Cerrado): ");
            String est = teclado.nextLine();
            System.out.print("Ingrese la provincia: ");
            String prov = teclado.nextLine();
            casos.buscarCasos(est, prov);

        } else if (op == 3) {
            System.out.print("Ingrese el codigo del caso: ");
            int codigo = teclado.nextInt();
            teclado.nextLine();
            casos.buscarCaso(codigo);

        } else {
            System.out.println("Opcion no valida.");
        }

    }

    public static void menuPrincipalEstadisticas(Scanner teclado, ModuloEstadisticas estadisticas, ModuloCasos casos, ModuloAvistamientos avistamientos, GestionEvidencias evidencias, ModuloAcciones acciones) {
        
            int opcion = 0;
        
        while (opcion != 4) {
            
            System.out.println("\n--- MODULO 5: ESTADISTICAS ---");
            System.out.println("Responsable: Rut Cuvi");
            System.out.println("1. Resumen general");
            System.out.println("2. Casos por estado");
            System.out.println("3. Evidencias por estado");
            System.out.println("4. Volver al menu principal");
            
            opcion = LectorConsola.numero(teclado, "Opcion: ");
            
            switch (opcion) {
                case 1:
                    System.out.println("Casos: " + casos.getCantidad());
                    System.out.println("Avistamientos: " + avistamientos.getCantidad());
                    System.out.println("Evidencias: " + evidencias.getCantidad());
                    System.out.println("Acciones de busqueda: " + acciones.getCantidad());
                    break;
                
                case 2:
                    System.out.println("Abiertos: " + estadisticas.contarCasosPorEstado(casos, "Abierto")
                            + " | En seguimiento: " + estadisticas.contarCasosPorEstado(casos, "En seguimiento")
                            + " | Cerrados: " + estadisticas.contarCasosPorEstado(casos, "Cerrado"));
                    break;
                
                case 3:
                    System.out.println("Pendientes: " + estadisticas.contarEvidenciasPorEstado(evidencias, "Pendiente")
                            + " | Verificadas: " + estadisticas.contarEvidenciasPorEstado(evidencias, "Verificada")
                            + " | Descartadas: " + estadisticas.contarEvidenciasPorEstado(evidencias, "Descartada"));
                    break;
                
                case 4: break;
                
                default: System.out.println("Opcion incorrecta.");
            }
        }

    }

    public static void menuPrincipalEvidencias(Scanner teclado, ModuloEvidencias evidencias, ModuloCasos casos) {

        int opcion = 0;

        while (opcion != 4) {
            System.out.println("\n--- MODULO 3: EVIDENCIAS ---");
            System.out.println("Responsable: Sebastian Paredes Pacheco");
            System.out.println("1. Registrar evidencia");
            System.out.println("2. Consultar evidencias");
            System.out.println("3. Revisar evidencia");
            System.out.println("4. Volver al menu principal");
            
            opcion = LectorConsola.numero(teclado, "Opcion: ");
            
            switch (opcion) {
                case 1: evidencias.registrar(teclado, casos); break;
                case 2: evidencias.gestion.consultar(); break;
                case 3: evidencias.revisar(teclado); break;
                case 4: break;
                default: System.out.println("Opcion incorrecta.");
            }
        }
    }

}
