package interfaz.terminal;

import modelo.casos.Caso;
import modelo.evidencias.GestionEvidencias;
import modelo.utilidades.LectorConsola;
import negocio.*;
import persistencia.GestorArchivos;

import java.util.Scanner;

import interfaz.terminal.vistas.Menus;
import interfaz.terminal.vistas.VistaAcciones;
import interfaz.terminal.vistas.VistaAvistamientos;
import interfaz.terminal.vistas.VistaCasos;
import interfaz.terminal.vistas.VistaEstadisticas;
import interfaz.terminal.vistas.VistaEvidencias;

// Responsable: integracion grupal de los cinco modulos.
// Punto de entrada del Sistema de Gestion de Busqueda de Personas.

public class Terminal {
    public static void main(String[] args) {

        // Inicializacion de modulos y objetos necesarios para la ejecucion del sistema
        Scanner teclado = new Scanner(System.in);
        //Modulos
        ModuloCasos casos = new ModuloCasos();
        ModuloAvistamientos avistamientos = new ModuloAvistamientos();
        GestionEvidencias gestionEvidencias = new GestionEvidencias();
        ModuloEvidencias evidencias = new ModuloEvidencias(gestionEvidencias);
        ModuloAcciones acciones = new ModuloAcciones();
        ModuloEstadisticas estadisticas = new ModuloEstadisticas();

        // Cargar datos desde archivos JSON.
        casos.cargarCasos(persistencia.GestorArchivos.cargarCasos());
        int casosPendientesDeHora = 0;
        for (Caso caso : casos.getCasos()) {
            if (caso.getHoraDesaparicion() == null || caso.getHoraDesaparicion().trim().isEmpty()) {
                casosPendientesDeHora++;
            }
        }
        if (casosPendientesDeHora > 0) {
            System.out.println("Aviso: " + casosPendientesDeHora
                    + " caso(s) sin hora de desaparicion; complete ese dato para incluirlos en recomendaciones.");
        }
        avistamientos.cargarAvistamientos(persistencia.GestorArchivos.cargarAvistamientos());
        evidencias.cargarEvidencias(persistencia.GestorArchivos.cargarEvidencias());
        acciones.cargarAcciones(persistencia.GestorArchivos.cargarAcciones());
        
        int opcion = 0;
        
        //Bucle Principal (Menu Principal)
        while (opcion != Menus.numOpcionesMenuPrincipal) {
            
            Menus.mostrarMenuPrincipal();
            opcion = LectorConsola.leerInt(teclado, "Opcion >> ", "Ingrese un numero entre 1-" + Menus.numOpcionesMenuPrincipal, 1, 6);


            switch (opcion) {

                //  MODULO CASOS
                case 1: VistaCasos.moduloCasos(teclado, casos); break;

                case 2: VistaAvistamientos.moduloAvistamientos(teclado, casos, avistamientos); break;

                case 3: VistaEvidencias.moduloEvidencias(teclado, casos, evidencias); break;

                case 4: VistaAcciones.moduloAcciones(teclado, casos, acciones); break;

                case 5: VistaEstadisticas.moduloEstadisticas(teclado, estadisticas, casos,
                    avistamientos, acciones, gestionEvidencias); break;

                case 6:
                    GuardarDatos(casos, acciones, avistamientos, gestionEvidencias); 
                    System.out.println("Hasta luego."); 
                    break;

                default: System.out.println("Opcion incorrecta.");
            }
        }

        teclado.close();
    }

    

    //* Guardar Datos al salir*/
    private static boolean GuardarDatos(ModuloCasos casos, ModuloAcciones acciones, ModuloAvistamientos avistamientos, GestionEvidencias evidencias ){

        System.out.println("Guardando Cambios...");

        boolean casosArchivo = GestorArchivos.saveArrayList(casos.consultar(), "casos");
        boolean accionesArchivo = GestorArchivos.saveArrayList(acciones.consultar(), "acciones");
        boolean avistamientosArchivo = GestorArchivos.saveArrayList(avistamientos.consultar(), "avistamientos");
        boolean evidenciasArchivo = GestorArchivos.saveArrayList(evidencias.consultar(), "evidencias");

        if(!casosArchivo || !accionesArchivo || !avistamientosArchivo || !evidenciasArchivo){

            System.out.println("ERROR! Uno o mas archivos no se pudieron guardar, el programa no se cerrara.");
            return false;

        }

        System.out.println("Datos guardados con exito!");
        return true;

    }

}
