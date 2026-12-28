package interfaz.terminal;

import modelo.evidencias.GestionEvidencias;
import modelo.users.Usuario;
import negocio.*;
import persistencia.GestorArchivos;
import utilidades.GestorUsuarios;
import utilidades.LectorConsola;
import java.util.Scanner;
import interfaz.terminal.vistas.Menus;
import interfaz.terminal.vistas.VistaAcciones;
import interfaz.terminal.vistas.VistaAvistamientos;
import interfaz.terminal.vistas.VistaCasos;
import interfaz.terminal.vistas.VistaEstadisticas;
import interfaz.terminal.vistas.VistaEvidencias;
import interfaz.terminal.vistas.VistaUsuarios;

// Responsable: integracion grupal de los cinco modulos.
// Punto de entrada del Sistema de Gestion de Busqueda de Personas.

public class Terminal {
    public static void main(String[] args) {

        // Inicializacion de modulos y objetos necesarios para la ejecucion del sistema
        Scanner teclado = new Scanner(System.in);
        GestorUsuarios gestorUsuarios = new GestorUsuarios();
        Usuario usuario;
        //Modulos
        ModuloCasos casos = new ModuloCasos();
        ModuloAvistamientos avistamientos = new ModuloAvistamientos();
        GestionEvidencias gestionEvidencias = new GestionEvidencias();
        ModuloEvidencias evidencias = new ModuloEvidencias(gestionEvidencias);
        ModuloAcciones acciones = new ModuloAcciones();
        ModuloEstadisticas estadisticas = new ModuloEstadisticas();

        // iniciar sesion
        do{
            usuario = accesoUsuario(teclado, gestorUsuarios);

            if (usuario == null){
            System.out.println("Correo electronico o contraseña incorrectos.");

            }
        }while(usuario == null);

        // Cargar datos desde archivos JSON.
        casos.cargarCasos(persistencia.GestorArchivos.cargarCasos());
        avistamientos.cargarAvistamientos(persistencia.GestorArchivos.cargarAvistamientos());
        evidencias.cargarEvidencias(persistencia.GestorArchivos.cargarEvidencias());
        acciones.cargarAcciones(persistencia.GestorArchivos.cargarAcciones());

        int[] opciones = PermisosTerminal.opcionesMenuPrincipal(usuario);
        boolean salir = false;
        while (!salir) {
            Menus.mostrarMenuPrincipal(usuario);
            int seleccion = LectorConsola.leerInt(teclado, "Opcion >> ",
                    "Ingrese un numero entre 1-" + opciones.length, 1, opciones.length);
            int opcion = opciones[seleccion - 1];

            switch (opcion) {

                //  MODULO CASOS
                case 1: VistaCasos.moduloCasos(teclado, casos, usuario); break;

                case 2: VistaAvistamientos.moduloAvistamientos(teclado, casos, avistamientos, usuario); break;

                case 3: VistaEvidencias.moduloEvidencias(teclado, casos, evidencias, usuario); break;

                case 4: VistaAcciones.moduloAcciones(teclado, casos, acciones, usuario); break;

                case 5: VistaEstadisticas.moduloEstadisticas(teclado, estadisticas, casos,
                    avistamientos, acciones, gestionEvidencias, usuario); break;

                case 6:
                    VistaUsuarios.registrarUsuario(teclado, gestorUsuarios, usuario);
                    break;

                case 7:
                    if (GuardarDatos(casos, acciones, avistamientos, gestionEvidencias)) {
                        System.out.println("Hasta luego.");
                        salir = true;
                    }
                    break;

                default: System.out.println("Opcion incorrecta.");
            }
        }

        teclado.close();
    }

    private static Usuario accesoUsuario(Scanner teclado, GestorUsuarios gestorUsuarios){

        Menus.accesoUsuarioTitulo();

        Usuario resultado;
        String correo;
        String password;

        if (gestorUsuarios.getCantidadUsuarios() >= 1){

            // obtener correo
            System.out.println("Ingrese su correo electronico.");
            correo = LectorConsola.leerCorreo(teclado, "Correo >> ");

            // obtener contraseña
            System.out.println("Ingrese su contraseña.");
            password = LectorConsola.leerString(teclado, "Contraseña >> ");

        } else {

            System.out.println("Registre el primer usuario -Admin-");

            // obtener nombre
            System.out.println("Nombre del usuario");
            String nombre = LectorConsola.leerString(teclado, "Nombre >> ");
            // obtener correo
            System.out.println("Ingrese su correo electronico.");
            correo = LectorConsola.leerCorreo(teclado, "Correo >> ");
            // obtener contraseña
            System.out.println("Ingrese su contraseña.");
            password = LectorConsola.leerString(teclado, "Contraseña >> ");

            //registrar usuario como admin
            if(gestorUsuarios.registrarAdministradorInicial(correo, password, nombre) < 0){
                System.out.println("Error al registrar usuario.");

            }else{
                System.out.println("Usuario registrado con exito");

            }
        }

        // validar usuario
        resultado = gestorUsuarios.validarUsuario(correo, password);

        return resultado;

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
