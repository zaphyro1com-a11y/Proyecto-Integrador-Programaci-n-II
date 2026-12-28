package interfaz.terminal.vistas;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

import modelo.avistamientos.Avistamiento;
import modelo.avistamientos.Avistamiento.estadoAvistamiento;
import modelo.casos.Caso;
import modelo.users.Usuario;
import negocio.ModuloAvistamientos;
import negocio.ModuloCasos;
import utilidades.LectorConsola;

public class VistaAvistamientos {

    public static void moduloAvistamientos(Scanner teclado, ModuloCasos casos,
            ModuloAvistamientos avistamientos, Usuario usuario) {
        if (!PermisosTerminal.puedeAccederModulo(usuario, Modulo.AVISTAMIENTOS)) {
            System.out.println("No tiene permisos para acceder a Avistamientos.");
            return;
        }
        int[] opciones = PermisosTerminal.opcionesModulo(usuario, Modulo.AVISTAMIENTOS);
        while (true) {
            Menus.menuPrincipalAvistamientos(opciones);
            int seleccion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + opciones.length, 1, opciones.length);
            int opcion = opciones[seleccion - 1];

            switch (opcion) {
                case 1:
                    registrar(teclado, casos, avistamientos);
                    break;
                case 2:
                    consultar(teclado, avistamientos);
                    break;
                case 3:
                    actualizar(teclado, avistamientos);
                    break;
                case 4:
                    descartarDuplicados(teclado, casos, avistamientos);
                    break;
                case 5:
                    eliminarDescartado(teclado, avistamientos);
                    break;
                case 6:
                    consultarPorCaso(teclado, casos, avistamientos);
                    break;
                case 7:
                    return;
                default:
                    break;
            }
        }
    }

    private static void registrar(Scanner teclado, ModuloCasos casos,
            ModuloAvistamientos avistamientos) {
        System.out.println("==== REGISTRAR AVISTAMIENTO ====");
        if (!mostrarCasos(casos)) {
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        int codigoCaso = LectorConsola.leerInt(teclado, "Codigo de caso >> ");
        if (casos.buscarCaso(codigoCaso) == null) {
            System.out.println("No existe un caso con ese codigo.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        String descripcion = LectorConsola.leerString(teclado, "Descripcion >> ");
        String lugar = LectorConsola.leerString(teclado, "Lugar >> ");
        String fecha = LectorConsola.leerFecha(teclado, "Fecha (AAAA-MM-DD) >> ");
        String hora = leerHoraOpcional(teclado);
        String contacto = leerContactoOpcional(teclado);
        int codigo = avistamientos.registrar(casos, codigoCaso, descripcion,
                lugar, fecha, hora, contacto);
        System.out.println(codigo > 0
                ? "Avistamiento registrado con codigo: " + codigo
                : "No se pudo registrar el avistamiento.");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void consultar(Scanner teclado, ModuloAvistamientos avistamientos) {
        System.out.println("==== AVISTAMIENTOS ====");
        ArrayList<Avistamiento> lista = avistamientos.consultar();
        mostrarLista(lista);
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void actualizar(Scanner teclado, ModuloAvistamientos avistamientos) {
        System.out.println("==== REVISAR AVISTAMIENTO ====");
        ArrayList<Avistamiento> lista = avistamientos.consultar();
        if (lista == null) {
            System.out.println("No hay avistamientos registrados.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        mostrarLista(lista);
        int codigo = LectorConsola.leerInt(teclado, "Codigo de avistamiento >> ");
        if (avistamientos.buscar(codigo) == null) {
            System.out.println("No existe un avistamiento con ese codigo.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }

        System.out.println("1. Pendiente");
        System.out.println("2. Verificado");
        System.out.println("3. Descartado");
        int opcion = LectorConsola.leerInt(teclado, "Estado >> ",
                "Seleccione una opcion entre 1 y 3", 1, 3);
        estadoAvistamiento estado = opcion == 1 ? estadoAvistamiento.PENDIENTE
                : opcion == 2 ? estadoAvistamiento.VERIFICADO
                : estadoAvistamiento.DESCARTADO;
        System.out.println(avistamientos.actualizar(codigo, estado) == 0
                ? "Estado actualizado."
                : "No se pudo actualizar el estado.");
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void descartarDuplicados(Scanner teclado, ModuloCasos casos,
            ModuloAvistamientos avistamientos) {
        System.out.println("==== DESCARTAR DUPLICADOS ====");
        if (!mostrarCasos(casos)) {
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        int codigoCaso = LectorConsola.leerInt(teclado, "Codigo de caso >> ");
        if (casos.buscarCaso(codigoCaso) == null) {
            System.out.println("No existe un caso con ese codigo.");
        } else {
            ArrayList<Avistamiento> duplicados = avistamientos.descartarDuplicados(codigoCaso);
            if (duplicados == null) {
                System.out.println("No se encontraron avistamientos duplicados para ese caso.");
            } else {
                System.out.println("Duplicados descartados:");
                mostrarLista(duplicados);
            }
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void eliminarDescartado(Scanner teclado,
            ModuloAvistamientos avistamientos) {
        System.out.println("==== ELIMINAR AVISTAMIENTO DESCARTADO ====");
        ArrayList<Avistamiento> descartados = new ArrayList<>();
        ArrayList<Avistamiento> lista = avistamientos.consultar();
        if (lista != null) {
            for (Avistamiento avistamiento : lista) {
                if ("Descartado".equalsIgnoreCase(avistamiento.getEstado())) {
                    descartados.add(avistamiento);
                }
            }
        }
        if (descartados.isEmpty()) {
            System.out.println("No hay avistamientos descartados para eliminar.");
            LectorConsola.pausar(teclado, "Presione ENTER para continuar");
            return;
        }
        mostrarLista(descartados);
        int codigo = LectorConsola.leerInt(teclado, "Codigo a eliminar >> ");
        Avistamiento seleccionado = avistamientos.buscar(codigo);
        if (seleccionado == null || !"Descartado".equalsIgnoreCase(seleccionado.getEstado())) {
            System.out.println("El codigo no corresponde a un avistamiento descartado.");
        } else if (avistamientos.eliminarAvistamiento(codigo) == 1) {
            System.out.println("Avistamiento eliminado.");
        } else {
            System.out.println("No se pudo eliminar el avistamiento.");
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static void consultarPorCaso(Scanner teclado, ModuloCasos casos,
            ModuloAvistamientos avistamientos) {
        System.out.println("==== AVISTAMIENTOS POR CASO ====");
        int codigoCaso = LectorConsola.leerInt(teclado, "Codigo de caso >> ");
        if (casos.buscarCaso(codigoCaso) == null) {
            System.out.println("No existe un caso con ese codigo.");
        } else {
            ArrayList<Avistamiento> lista = avistamientos.buscarPorCaso(codigoCaso);
            if (lista == null) {
                System.out.println("Ese caso aun no tiene avistamientos.");
            } else {
                mostrarLista(lista);
            }
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }

    private static boolean mostrarCasos(ModuloCasos casos) {
        ArrayList<Caso> lista = casos.consultar();

        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay casos registrados.");
            return false;
        }

        System.out.println("Casos disponibles:");

        for (Caso caso : lista) {
            System.out.printf("Codigo %d | %s | %s%n",
                    caso.getCodigo(), caso.getNombre(), caso.getEstado());
        }

        return true;
    }

    private static void mostrarLista(ArrayList<Avistamiento> lista) {
        if (lista == null || lista.isEmpty()) {
            System.out.println("No hay avistamientos registrados.");
            return;
        }

        System.out.printf("%-8s %-7s %-12s %-12s %-12s %s%n",
                "Codigo", "Caso", "Fecha", "Hora", "Estado", "Lugar");

        for (Avistamiento avistamiento : lista) {
            System.out.printf("%-8d %-7d %-12s %-12s %-12s %s%n",
                    avistamiento.getCodigo(), avistamiento.getCodigoCaso(),
                    avistamiento.getFecha(), valor(avistamiento.getHora()),
                    avistamiento.getEstado(), avistamiento.getLugar());
            System.out.println("Descripcion: " + avistamiento.getDescripcion()+ "\n");
        }
    }

    private static String leerHoraOpcional(Scanner teclado) {
        while (true) {
            String hora = LectorConsola.leerString(teclado,
                    "Hora (HH:mm, ENTER si no se conoce) >> ");
            if (hora.isEmpty()) {
                return "";
            }
            try {
                return LocalTime.parse(hora).withSecond(0).withNano(0).toString();
            } catch (DateTimeParseException e) {
                System.out.println("Ingrese una hora valida en formato HH:mm.");
            }
        }
    }

    private static String leerContactoOpcional(Scanner teclado) {
        while (true) {
            String contacto = LectorConsola.leerString(teclado,
                    "Contacto (10 digitos, ENTER si no se conoce) >> ");
            if (contacto.isEmpty() || contacto.matches("[0-9]{10}")) {
                return contacto;
            }
            System.out.println("El contacto debe tener exactamente 10 digitos.");
        }
    }

    private static String valor(String texto) {
        return texto == null || texto.isEmpty() ? "No informado" : texto;
    }
}