package interfaz.terminal.vistas;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import java.util.ArrayList;
import java.util.Scanner;

import modelo.busquedas.AccionBusqueda;
import modelo.busquedas.AccionBusqueda.estadosAcciones;
import modelo.casos.Caso;
import modelo.users.Usuario;
import negocio.ModuloAcciones;
import negocio.ModuloCasos;
import utilidades.LectorConsola;

public class VistaAcciones {

    public static void moduloAcciones(Scanner teclado, ModuloCasos casos,
            ModuloAcciones acciones, Usuario usuario) {
        if (!PermisosTerminal.puedeAccederModulo(usuario, Modulo.ACCIONES)) {
            System.out.println("No tiene permisos para acceder a Acciones.");
            return;
        }
        int[] opciones = PermisosTerminal.opcionesModulo(usuario, Modulo.ACCIONES);
        while (true) {
            Menus.menuPrincipalAcciones(opciones);
            int seleccion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + opciones.length, 1, opciones.length);
            int opcion = opciones[seleccion - 1];
            switch (opcion) {
                case 1:
                    registrar(teclado, casos, acciones);
                    break;
                case 2:
                    consultar(teclado, acciones);
                    break;
                case 3:
                    actualizar(teclado, acciones);
                    break;
                case 4:
                    return;
                default:
                    break;
            }
        }
    }

    private static void registrar(Scanner teclado, ModuloCasos casos,
            ModuloAcciones acciones) {
        System.out.println("==== REGISTRAR ACCION DE BUSQUEDA ====");
        ArrayList<Caso> listaCasos = casos.consultar();
        if (listaCasos == null || listaCasos.isEmpty()) {
            System.out.println("No hay casos registrados para asociar la accion.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        for (Caso caso : listaCasos) {
            System.out.printf("Codigo %d | %s | %s%n",
                    caso.getCodigo(), caso.getNombre(), caso.getEstado());
        }
        int codigoCaso = LectorConsola.leerInt(teclado, "Codigo de caso >> ");
        if (casos.buscarCaso(codigoCaso) == null) {
            System.out.println("No existe un caso con ese codigo.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        String actividad = LectorConsola.leerString(teclado, "Actividad >> ");
        String zona = LectorConsola.leerString(teclado, "Zona >> ");
        String responsable = LectorConsola.leerString(teclado, "Responsable >> ");
        String fecha = LectorConsola.leerFecha(teclado, "Fecha prevista (AAAA-MM-DD) >> ");
        int codigo = acciones.registrar(casos, codigoCaso, actividad, zona, responsable, fecha);
        System.out.println(codigo > 0
                ? "Accion registrada con codigo: " + codigo
                : "No se pudo registrar la accion.");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void consultar(Scanner teclado, ModuloAcciones acciones) {
        System.out.println("==== ACCIONES DE BUSQUEDA ====");
        ArrayList<AccionBusqueda> lista = acciones.consultar();
        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay acciones registradas.");

        } else {

            System.out.printf("%-7s %-12s %-12s %-18s %s%n",
                    "CASO", "ESTADO", "FECHA", "RESPONSABLE", "ZONA");

            for (AccionBusqueda accion : lista) {
                System.out.printf("\n ===== ACCION #%d ===== \n", accion.getCodigo());
                System.out.printf("%-7d %-12s %-12s %-18.18s %s%n",
                        accion.getCodigoCaso(), accion.getEstado(),
                        accion.getFechaPrevista(), accion.getResponsable(), accion.getZona());
                System.out.println("  Actividad: " + accion.getActividad());
                System.out.println("  Resultado: " + accion.getResultado());
            }
            System.out.println("==========================================");
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void actualizar(Scanner teclado, ModuloAcciones acciones) {
        System.out.println("==== ACTUALIZAR ACCION ====");
        ArrayList<AccionBusqueda> lista = acciones.consultar();
        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay acciones registradas.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        mostrarLista(lista);
        int codigo = LectorConsola.leerInt(teclado, "Codigo de accion >> ");
        if (acciones.buscar(codigo) == null) {
            System.out.println("No existe una accion con ese codigo.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        System.out.println("1. Pendiente");
        System.out.println("2. En proceso");
        System.out.println("3. Finalizada");
        int opcion = LectorConsola.leerInt(teclado, "Estado >> ",
                "Seleccione una opcion entre 1 y 3", 1, 3);
        estadosAcciones estado = opcion == 1 ? estadosAcciones.PENDIENTE
                : opcion == 2 ? estadosAcciones.EN_PROCESO
                : estadosAcciones.FINALIZADA;
        String resultado = LectorConsola.leerString(teclado,
                "Resultado o avance (ENTER para conservar el actual) >> ");
        System.out.println(acciones.actualizar(codigo, estado, resultado) == 0
                ? "Accion actualizada."
                : "No se pudo actualizar la accion.");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void mostrarLista(ArrayList<AccionBusqueda> lista) {
        System.out.printf("%-8s %-7s %-12s %-12s %-16s %s%n",
                "Codigo", "Caso", "Estado", "Fecha", "Responsable", "Zona");
        for (AccionBusqueda accion : lista) {
            System.out.printf("%-8d %-7d %-12s %-12s %-16.16s %s%n",
                    accion.getCodigo(), accion.getCodigoCaso(), accion.getEstado(),
                    accion.getFechaPrevista(), accion.getResponsable(), accion.getZona());
        }
    }
}