package interfaz.terminal.vistas;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import java.util.Scanner;

import modelo.evidencias.GestionEvidencias;
import negocio.ModuloAcciones;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;
import negocio.ModuloEstadisticas;
import modelo.users.Usuario;
import utilidades.LectorConsola;

public class VistaEstadisticas {

    public static void moduloEstadisticas(Scanner teclado, ModuloEstadisticas estadisticas,
            ModuloCasos casos, ModuloAvistamientos avistamientos,
            ModuloAcciones acciones, GestionEvidencias evidencias, Usuario usuario) {
        if (!PermisosTerminal.puedeAccederModulo(usuario, Modulo.ESTADISTICAS)) {
            System.out.println("No tiene permisos para acceder a Estadisticas.");
            return;
        }
        int[] opciones = PermisosTerminal.opcionesModulo(usuario, Modulo.ESTADISTICAS);
        while (true) {
            Menus.menuPrincipalEstadisticas(opciones);
            int seleccion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + opciones.length, 1, opciones.length);
            int opcion = opciones[seleccion - 1];
            switch (opcion) {
                case 1:
                    mostrarResumen(teclado, casos, avistamientos, acciones, evidencias);
                    break;
                case 2:
                    mostrarCasosPorEstado(teclado, estadisticas, casos);
                    break;
                case 3:
                    mostrarEvidenciasPorEstado(teclado, estadisticas, evidencias);
                    break;
                case 4:
                    return;
                default:
                    break;
            }
        }
    }

    private static void mostrarResumen(Scanner teclado, ModuloCasos casos,
            ModuloAvistamientos avistamientos, ModuloAcciones acciones,
            GestionEvidencias evidencias) {
        System.out.println("==== RESUMEN GENERAL ====");
        System.out.println("Casos: " + casos.getCantidad());
        System.out.println("Avistamientos: " + Math.max(0, avistamientos.getCantidad()));
        System.out.println("Acciones de busqueda: " + Math.max(0, acciones.getCantidad()));
        System.out.println("Evidencias: " + evidencias.getCantidad());
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void mostrarCasosPorEstado(Scanner teclado,
            ModuloEstadisticas estadisticas, ModuloCasos casos) {
        System.out.println("==== CASOS POR ESTADO ====");
        mostrarConteoCaso(estadisticas, casos, "Abierto");
        mostrarConteoCaso(estadisticas, casos, "En seguimiento");
        mostrarConteoCaso(estadisticas, casos, "Cerrado");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void mostrarConteoCaso(ModuloEstadisticas estadisticas,
            ModuloCasos casos, String estado) {
        System.out.printf("%-18s %d%n", estado + ":", estadisticas.contarCasosPorEstado(casos, estado));
    }

    private static void mostrarEvidenciasPorEstado(Scanner teclado,
            ModuloEstadisticas estadisticas, GestionEvidencias evidencias) {
        System.out.println("==== EVIDENCIAS POR ESTADO ====");
        System.out.printf("%-18s %d%n", "Pendiente:",
                estadisticas.contarEvidenciasPorEstado(evidencias, "Pendiente"));
        System.out.printf("%-18s %d%n", "Verificada:",
                estadisticas.contarEvidenciasPorEstado(evidencias, "Verificada"));
        System.out.printf("%-18s %d%n", "Descartada:",
                estadisticas.contarEvidenciasPorEstado(evidencias, "Descartada"));
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }
}