package interfaz.terminal.vistas;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import java.util.ArrayList;
import java.util.Scanner;

import modelo.casos.Caso;
import modelo.evidencias.Evidencia;
import modelo.users.Usuario;
import negocio.ModuloCasos;
import negocio.ModuloEvidencias;
import utilidades.LectorConsola;

public class VistaEvidencias {

    public static void moduloEvidencias(Scanner teclado, ModuloCasos casos,
            ModuloEvidencias evidencias, Usuario usuario) {
        if (!PermisosTerminal.puedeAccederModulo(usuario, Modulo.EVIDENCIAS)) {
            System.out.println("No tiene permisos para acceder a Evidencias.");
            return;
        }
        int[] opciones = PermisosTerminal.opcionesModulo(usuario, Modulo.EVIDENCIAS);
        while (true) {
            Menus.menuPrincipalEvidencias(opciones);
            int seleccion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + opciones.length, 1, opciones.length);
            int opcion = opciones[seleccion - 1];
            switch (opcion) {
                case 1:
                    registrar(teclado, casos, evidencias);
                    break;
                case 2:
                    consultar(teclado, evidencias);
                    break;
                case 3:
                    revisar(teclado, evidencias, usuario);
                    break;
                case 4:
                    return;
                default:
                    break;
            }
        }
    }

    private static void registrar(Scanner teclado, ModuloCasos casos,
            ModuloEvidencias evidencias) {
        System.out.println("==== REGISTRAR EVIDENCIA ====");
        ArrayList<Caso> listaCasos = casos.consultar();
        if (listaCasos == null || listaCasos.isEmpty()) {
            System.out.println("No hay casos registrados para asociar la evidencia.");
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

        String tipo = LectorConsola.leerString(teclado, "Tipo de evidencia >> ");
        String descripcion = LectorConsola.leerString(teclado, "Descripcion >> ");
        String procedencia = LectorConsola.leerString(teclado, "Procedencia >> ");
        String fecha = LectorConsola.leerFecha(teclado, "Fecha (AAAA-MM-DD) >> ");
        String archivo = LectorConsola.leerString(teclado,
                "Archivo o referencia (opcional) >> ");
        int resultado = evidencias.registrar(casos, codigoCaso, tipo,
                descripcion, procedencia, fecha, archivo);
        System.out.println(resultado == 1
                ? "Evidencia registrada."
                : "No se pudo registrar la evidencia.");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void consultar(Scanner teclado, ModuloEvidencias evidencias) {
        System.out.println("==== EVIDENCIAS REGISTRADAS ====");

        ArrayList<Evidencia> lista = evidencias.gestion.consultar();

        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay evidencias registradas.");

        } else {
            System.out.printf(" %-7s %-16s %-12s %-12s %s%n",
                        "Caso", "Tipo", "Fecha", "Estado", "Procedencia");
            for (Evidencia evidencia : lista) {
                System.out.printf("\n ===== EVIDENCIA #%d ===== \n", evidencia.getCodigo());
                System.out.printf(" %-7d %-16.16s %-12s %-12s %s%n",
                        evidencia.getCodigoCaso(),
                        evidencia.getTipo(), evidencia.getFecha(),
                        evidencia.getEstado(), evidencia.getProcedencia());
                System.out.println("  Descripcion: " + evidencia.getDescripcion());
                if (evidencia.getArchivo() != null && !evidencia.getArchivo().isEmpty()) {
                    System.out.println("  Archivo: " + evidencia.getArchivo());
                }
                System.out.println("  Observacion: " + evidencia.getObservacion());
            }
            System.out.println("\n ========================================= ");
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void revisar(Scanner teclado, ModuloEvidencias evidencias,
            Usuario usuario) {
        System.out.println("==== REVISAR EVIDENCIA ====");
        ArrayList<Evidencia> lista = evidencias.gestion.consultar();
        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay evidencias registradas.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        for (Evidencia evidencia : lista) {
            System.out.printf("Codigo %d | Caso %d | %s%n", evidencia.getCodigo(),
                    evidencia.getCodigoCaso(), evidencia.getEstado());
        }
        int codigo = LectorConsola.leerInt(teclado, "Codigo de evidencia >> ");
        if (evidencias.buscar(codigo) == null) {
            System.out.println("No existe una evidencia con ese codigo.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        System.out.println("1. Verificada");
        System.out.println("2. Descartada");
        int opcion = LectorConsola.leerInt(teclado, "Estado >> ",
                "Seleccione una opcion entre 1 y 2", 1, 2);
        String estado = opcion == 1 ? "Verificada" : "Descartada";
        String justificacion = LectorConsola.leerString(teclado, "Justificacion >> ");
        int resultado = evidencias.actualizarEstado(codigo, estado, justificacion,
                usuario.getNombre());
        System.out.println(resultado == 1
                ? "Evidencia revisada."
                : "No se pudo actualizar la evidencia.");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }
}