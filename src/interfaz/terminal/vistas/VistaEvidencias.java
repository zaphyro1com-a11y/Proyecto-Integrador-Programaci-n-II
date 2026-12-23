package interfaz.terminal.vistas;

import java.util.ArrayList;
import java.util.Scanner;

import modelo.casos.Caso;
import modelo.evidencias.Evidencia;
import modelo.utilidades.LectorConsola;
import negocio.ModuloCasos;
import negocio.ModuloEvidencias;

public class VistaEvidencias {

    public static void moduloEvidencias(Scanner teclado, ModuloCasos casos,
            ModuloEvidencias evidencias) {
        int opcion = 0;
        while (opcion != Menus.numOpcionesMenuEvidencias) {
            Menus.menuPrincipalEvidencias();
            opcion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + Menus.numOpcionesMenuEvidencias,
                    1, Menus.numOpcionesMenuEvidencias);
            switch (opcion) {
                case 1:
                    registrar(teclado, casos, evidencias);
                    break;
                case 2:
                    consultar(teclado, evidencias);
                    break;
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
}