package interfaz.terminal.vistas;

//? Los menus solo muestran la informacion de opciones de cada menu
//? para el ingreso de datos se debe consultar a Entrada.java

public class Menus {
    
    //*Atributos */
    public static final int numOpcionesMenuPrincipal = 6;
    public static final int numOpcionesMenuAcciones = 4;
    public static final int numOpcionesMenuAvistamientos = 7;
    public static final int numOpcionesMenuCasos = 6;
    public static final int numOpcionesMenuCasosBusqueda = 3;
    public static final int numOpcionesMenuEstadisticas = 4;
    public static final int numOpcionesMenuEvidencias = 3;

    //* Menu Principal */ 
    public static void mostrarMenuPrincipal() {
        
        System.out.println();
        System.out.println(" ===== SISTEMA DE BUSQUEDA DE PERSONAS ====== ");
        System.out.println("| 1. Casos - Leonardo Flores Gaona           |");
        System.out.println("| 2. Avistamientos - Gabriel Rivera          |");
        System.out.println("| 3. Evidencias - Sebastian Paredes Pacheco  |");
        System.out.println("| 4. Acciones de busqueda - Matheo Cañarejo  |");
        System.out.println("| 5. Estadisticas - Rut Cuvi                 |");
        System.out.println("| 6. Salir                                   |");
        System.out.println(" ============================================ ");
    }

    //* MENUs De Los Modulos */

    public static void menuPrincipalAcciones() {

            System.out.println(" ");
            System.out.println(" --- MODULO 4: ACCIONES DE BUSQUEDA --- ");
            System.out.println("|   Responsable: Matheo Cañarejo       |");
            System.out.println("| 1. Registrar accion                  |");
            System.out.println("| 2. Consultar acciones                |");
            System.out.println("| 3. Actualizar accion                 |");
            System.out.println("| 4. Volver al menu principal          |");
            System.out.println(" -------------------------------------- ");

    }

    public static void menuPrincipalAvistamientos() {

            System.out.println(" ");
            System.out.println(" --- MODULO 2: AVISTAMIENTOS ----------- ");
            System.out.println("|   Responsable: Gabriel Rivera         |");
            System.out.println("| 1. Registrar avistamiento             |");
            System.out.println("| 2. Consultar avistamientos            |");
            System.out.println("| 3. Revisar avistamiento               |");
            System.out.println("| 4. Descartar Casos Duplicados         |");
            System.out.println("| 5. Limpiar/Eliminar Casos Descartados |");
            System.out.println("| 6. Consultar por codigo de caso       |");
            System.out.println("| 7. Volver al menu principal           |");
            System.out.println(" --------------------------------------- ");

    } 

    public static void menuPrincipalCasos() {

        System.out.println(" ");
        System.out.println("--- MODULO 1: CASOS -------------------- ");
        System.out.println("|   Responsable: Leonardo Flores Gaona  |");
        System.out.println("| 1. Registrar caso                     |");
        System.out.println("| 2. Consultar casos                    |");
        System.out.println("| 3. Actualizar estado                  |");
        System.out.println("| 4. Buscar casos                       |");
        System.out.println("| 5. Ver recomendaciones de casos       |");
        System.out.println("| 6. Volver al menu principal           |");
        System.out.println(" --------------------------------------- ");

    }

    public static void menuCasos_Busqueda() {

        System.out.println(" ");
        System.out.println(" --- FILTROS DE BUSQUEDA AVANZADA --- ");
        System.out.println("| 1. Buscar por Provincia            |");
        System.out.println("| 2. Buscar por Estado y Provincia   |");
        System.out.println("| 3. Buscar por Codigo               |");
        System.out.println(" ------------------------------------ ");

    }

    public static void menuPrincipalEstadisticas() {

        System.out.println(" ");
        System.out.println(" --- MODULO 5: ESTADISTICAS --- ");
        System.out.println("|   Responsable: Rut Cuvi      |");
        System.out.println("| 1. Resumen general           |");
        System.out.println("| 2. Casos por estado          |");
        System.out.println("| 3. Evidencias por estado     |");
        System.out.println("| 4. Volver al menu principal  |");
        System.out.println(" ------------------------------ ");

    }

    public static void menuPrincipalEvidencias() {

        System.out.println(" ");
        System.out.println(" --- MODULO 3: EVIDENCIAS ------------------");
        System.out.println("|   Responsable: Sebastian Paredes Pacheco  |");
        System.out.println("| 1. Registrar evidencia                    |");
        System.out.println("| 2. Consultar evidencias                   |");
            System.out.println("| 3. Volver al menu principal               |");
        System.out.println(" ------------------------------------------- "); 

    }

}
