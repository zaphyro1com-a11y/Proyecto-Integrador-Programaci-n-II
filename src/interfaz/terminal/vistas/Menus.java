package interfaz.terminal.vistas;

import modelo.users.Usuario;
import interfaz.terminal.PermisosTerminal;

//? Los menus solo muestran la informacion de opciones de cada menu
//? para el ingreso de datos se debe consultar a Entrada.java

public class Menus {
    
    //*Atributos */
    public static final int numOpcionesMenuPrincipal = 7;
    public static final int numOpcionesMenuAcciones = 4;
    public static final int numOpcionesMenuAvistamientos = 7;
    public static final int numOpcionesMenuCasos = 6;
    public static final int numOpcionesMenuCasosBusqueda = 3;
    public static final int numOpcionesMenuEstadisticas = 4;
    public static final int numOpcionesMenuEvidencias = 4;

    //* Menu Principal */ 
    public static void mostrarMenuPrincipal(Usuario usuario) {
        int[] opciones = PermisosTerminal.opcionesMenuPrincipal(usuario);
        String[] etiquetas = {
            "Casos - Leonardo Flores Gaona",
            "Avistamientos - Gabriel Rivera",
            "Evidencias - Sebastian Paredes Pacheco",
            "Acciones de busqueda - Matheo Cañarejo",
            "Estadisticas - Rut Cuvi",
            "Crear usuario",
            "Salir"
        };
        
        System.out.println();
        System.out.println(" ===== SISTEMA DE BUSQUEDA DE PERSONAS ====== ");
         System.out.printf("|  Usuario: %-15.15s  -%-13.13s- |\n", usuario.getNombre(), usuario.getUserClass());
        imprimirOpciones(opciones, etiquetas);
        System.out.println(" ============================================ ");
    }

    //* MENUs De Los Modulos */

    public static void accesoUsuarioTitulo(){

        System.out.println(" ");
            System.out.println(" --- Red de Alertas, Seguimiento, Trazabilidad, Registro y Organizacion --- ");
            System.out.println("|                               R. A. S. T. R. O.                          |");
            System.out.println(" -------------------------------------------------------------------------- ");

    }

    public static void menuPrincipalAcciones(int[] opciones) {

            System.out.println(" ");
            System.out.println(" --- MODULO 4: ACCIONES DE BUSQUEDA --- ");
            System.out.println("|   Responsable: Matheo Cañarejo       |");
            imprimirOpciones(opciones, new String[] {
                "Registrar accion", "Consultar acciones", "Actualizar accion", "Volver al menu principal"
            });
            System.out.println(" -------------------------------------- ");

    }

    public static void menuPrincipalAvistamientos(int[] opciones) {

            System.out.println(" ");
            System.out.println(" --- MODULO 2: AVISTAMIENTOS ----------- ");
            System.out.println("|   Responsable: Gabriel Rivera         |");
            imprimirOpciones(opciones, new String[] {
                "Registrar avistamiento", "Consultar avistamientos", "Revisar avistamiento",
                "Descartar casos duplicados", "Limpiar/eliminar casos descartados",
                "Consultar por codigo de caso", "Volver al menu principal"
            });
            System.out.println(" --------------------------------------- ");

    } 

    public static void menuPrincipalCasos(int[] opciones) {

        System.out.println(" ");
        System.out.println("--- MODULO 1: CASOS -------------------- ");
        System.out.println("|   Responsable: Leonardo Flores Gaona  |");
        imprimirOpciones(opciones, new String[] {
            "Registrar caso", "Consultar casos", "Actualizar estado", "Buscar casos",
            "Ver recomendaciones de casos", "Volver al menu principal"
        });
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

    public static void menuPrincipalEstadisticas(int[] opciones) {

        System.out.println(" ");
        System.out.println(" --- MODULO 5: ESTADISTICAS --- ");
        System.out.println("|   Responsable: Rut Cuvi      |");
        imprimirOpciones(opciones, new String[] {
            "Resumen general", "Casos por estado", "Evidencias por estado", "Volver al menu principal"
        });
        System.out.println(" ------------------------------ ");

    }

    public static void menuPrincipalEvidencias(int[] opciones) {

        System.out.println(" ");
        System.out.println(" --- MODULO 3: EVIDENCIAS ------------------");
        System.out.println("|   Responsable: Sebastian Paredes Pacheco  |");
            imprimirOpciones(opciones, new String[] {
                "Registrar evidencia", "Consultar evidencias", "Revisar evidencia", "Volver al menu principal"
            });
        System.out.println(" ------------------------------------------- "); 

    }

    private static void imprimirOpciones(int[] opciones, String[] etiquetas) {
        for (int indice = 0; indice < opciones.length; indice++) {
            System.out.printf("| %d. %-38.38s |%n", indice + 1,
                    etiquetas[opciones[indice] - 1]);
        }
    }

}
