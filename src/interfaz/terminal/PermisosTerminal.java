package interfaz.terminal;

import modelo.users.Administrador;
import modelo.users.Analista;
import modelo.users.Cliente;
import modelo.users.Investigador;
import modelo.users.Usuario;

public final class PermisosTerminal {

    public enum Modulo {
        CASOS,
        AVISTAMIENTOS,
        EVIDENCIAS,
        ACCIONES,
        ESTADISTICAS
    }

    private PermisosTerminal() { }

    public static int[] opcionesMenuPrincipal(Usuario usuario) {
        if (usuario instanceof Administrador) {
            return new int[] { 1, 2, 3, 4, 5, 6, 7 };
        }
        if (usuario instanceof Investigador) {
            return new int[] { 1, 2, 3, 4, 5, 7 };
        }
        if (usuario instanceof Analista) {
            return new int[] { 1, 2, 3, 5, 7 };
        }
        if (usuario instanceof Cliente) {
            return new int[] { 1, 5, 7 };
        }
        return new int[] { 7 };
    }

    public static int[] opcionesModulo(Usuario usuario, Modulo modulo) {
        if (!puedeAccederModulo(usuario, modulo)) {
            return new int[0];
        }

        if (modulo == Modulo.CASOS) {
            return usuario instanceof Cliente
                    ? new int[] { 2, 6 }
                    : new int[] { 1, 2, 3, 4, 5, 6 };
        }
        if (modulo == Modulo.AVISTAMIENTOS) {
            return usuario instanceof Analista
                    ? new int[] { 1, 2, 6, 7 }
                    : new int[] { 1, 2, 3, 4, 5, 6, 7 };
        }
        if (modulo == Modulo.EVIDENCIAS) {
            return usuario instanceof Analista
                    ? new int[] { 1, 2, 4 }
                    : new int[] { 1, 2, 3, 4 };
        }
        if (modulo == Modulo.ACCIONES) {
            return new int[] { 1, 2, 3, 4 };
        }
        if (modulo == Modulo.ESTADISTICAS) {
            return usuario instanceof Cliente
                    ? new int[] { 1, 4 }
                    : new int[] { 1, 2, 3, 4 };
        }
        return new int[0];
    }

    public static boolean puedeAccederModulo(Usuario usuario, Modulo modulo) {
        if (usuario == null || modulo == null) {
            return false;
        }
        if (usuario instanceof Administrador || usuario instanceof Investigador) {
            return true;
        }
        if (usuario instanceof Analista) {
            return modulo != Modulo.ACCIONES;
        }
        return usuario instanceof Cliente
                && (modulo == Modulo.CASOS || modulo == Modulo.ESTADISTICAS);
    }

    public static boolean puedeCrearUsuarios(Usuario usuario) {
        return usuario instanceof Administrador;
    }

    public static boolean esCliente(Usuario usuario) {
        return usuario instanceof Cliente;
    }
}