package interfaz.terminal.vistas;

import java.util.Scanner;

import interfaz.terminal.PermisosTerminal;
import modelo.users.Usuario;
import utilidades.GestorUsuarios;
import utilidades.GestorUsuarios.ClasificacionUsuarios;
import utilidades.LectorConsola;

public final class VistaUsuarios {

    private VistaUsuarios() { }

    public static void registrarUsuario(Scanner teclado, GestorUsuarios gestor,
            Usuario usuario) {
        if (!PermisosTerminal.puedeCrearUsuarios(usuario)) {
            System.out.println("Solo un Administrador puede crear usuarios.");
            return;
        }

        System.out.println("==== CREAR USUARIO ====");
        System.out.println("1. Administrador");
        System.out.println("2. Investigador");
        System.out.println("3. Analista");
        System.out.println("4. Cliente");
        int opcionTipo = LectorConsola.leerInt(teclado, "Tipo de usuario >> ",
                "Seleccione una opcion entre 1 y 4", 1, 4);
        ClasificacionUsuarios tipo = opcionTipo == 1 ? ClasificacionUsuarios.ADMINISTRADOR
                : opcionTipo == 2 ? ClasificacionUsuarios.INVESTIGADOR
                : opcionTipo == 3 ? ClasificacionUsuarios.ANALISTA
                : ClasificacionUsuarios.CLIENTE;

        String nombre = LectorConsola.leerString(teclado, "Nombre >> ");
        String correo = LectorConsola.leerCorreo(teclado, "Correo >> ");
        String contrasena = LectorConsola.leerString(teclado, "Contrasena >> ");
        int resultado = gestor.registrarUsuario(correo, contrasena, nombre, tipo);

        if (resultado == GestorUsuarios.REGISTRO_EXITOSO) {
            System.out.println("Usuario creado correctamente.");
        } else if (resultado == GestorUsuarios.ERROR_CORREO_DUPLICADO) {
            System.out.println("Ya existe un usuario con ese correo.");
        } else if (resultado == GestorUsuarios.ERROR_PERSISTENCIA) {
            System.out.println("No se pudo guardar el usuario. No se conservo el alta.");
        } else {
            System.out.println("Los datos del usuario no son validos.");
        }
        LectorConsola.pausar(teclado, "Presione ENTER para continuar");
    }
}