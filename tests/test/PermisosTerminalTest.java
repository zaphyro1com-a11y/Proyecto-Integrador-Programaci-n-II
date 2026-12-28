package test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

import interfaz.terminal.PermisosTerminal;
import interfaz.terminal.PermisosTerminal.Modulo;
import interfaz.terminal.vistas.VistaCasos;
import modelo.casos.Caso;
import modelo.evidencias.Evidencia;
import modelo.evidencias.GestionEvidencias;
import modelo.users.Administrador;
import modelo.users.Analista;
import modelo.users.Cliente;
import modelo.users.Investigador;
import modelo.users.Usuario;
import negocio.ModuloCasos;
import negocio.ModuloEvidencias;

public final class PermisosTerminalTest {

    private PermisosTerminalTest() { }

    public static void main(String[] args) {
        verificarMenuPrincipalPorRol();
        verificarAccionesDeAnalista();
        verificarResumenDeCliente();
        verificarRevisionDeEvidencia();
        System.out.println("Pruebas de permisos de terminal correctas.");
    }

    private static void verificarMenuPrincipalPorRol() {
        verificarArray(new int[] { 1, 5, 7 },
                PermisosTerminal.opcionesMenuPrincipal(new Cliente(1, "Cliente", "c@a.com", "x")));
        verificarArray(new int[] { 1, 4 }, PermisosTerminal.opcionesModulo(
                new Cliente(1, "Cliente", "c@a.com", "x"), Modulo.ESTADISTICAS));
        verificarArray(new int[] { 1, 2, 3, 5, 7 },
                PermisosTerminal.opcionesMenuPrincipal(new Analista(2, "Analista", "a@a.com", "x")));
        verificarArray(new int[] { 1, 2, 3, 4 }, PermisosTerminal.opcionesModulo(
                new Analista(2, "Analista", "a@a.com", "x"), Modulo.ESTADISTICAS));
        verificarArray(new int[] { 1, 2, 3, 4, 5, 7 },
                PermisosTerminal.opcionesMenuPrincipal(new Investigador(3, "Investigador", "i@a.com", "x")));
        verificarArray(new int[] { 1, 2, 3, 4, 5, 6, 7 },
                PermisosTerminal.opcionesMenuPrincipal(new Administrador(4, "Admin", "d@a.com", "x")));
    }

    private static void verificarAccionesDeAnalista() {
        Usuario analista = new Analista(2, "Analista", "a@a.com", "x");
        verificarArray(new int[] { 1, 2, 6, 7 },
                PermisosTerminal.opcionesModulo(analista, Modulo.AVISTAMIENTOS));
        verificarArray(new int[] { 1, 2, 4 },
                PermisosTerminal.opcionesModulo(analista, Modulo.EVIDENCIAS));
        verificar(!PermisosTerminal.puedeAccederModulo(analista, Modulo.ACCIONES),
                "Analista no debe acceder a Acciones.");
        verificar(PermisosTerminal.puedeCrearUsuarios(new Administrador(4, "Admin", "d@a.com", "x")),
                "Administrador debe poder crear usuarios.");
        verificar(!PermisosTerminal.puedeCrearUsuarios(analista),
                "Analista no debe poder crear usuarios.");
    }

    private static void verificarResumenDeCliente() {
        ArrayList<Caso> registros = new ArrayList<>();
        registros.add(new Caso(31, "Nombre Publico", 44, "Rasgo publico", "2026-01-02",
                "12:00", "2026-01-02 12:30:00", "SALUD PRIVADA", "DIRECCION PRIVADA",
                "0999999999", "Provincia publica", "Abierto",
                new String[] { "2026-01-03" }, new String[] { "HISTORIAL PRIVADO" }));

        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        PrintStream salidaAnterior = System.out;
        try {
            System.setOut(new PrintStream(salida));
            VistaCasos.mostrarCasosCliente(new Scanner("\n"), new ModuloCasos(registros));
        } finally {
            System.setOut(salidaAnterior);
        }

        String texto = salida.toString();
        verificar(texto.contains("Nombre Publico") && texto.contains("Rasgo publico")
                && texto.contains("Provincia publica"), "El resumen debe mostrar los campos permitidos.");
        verificar(!texto.contains("SALUD PRIVADA") && !texto.contains("DIRECCION PRIVADA")
                && !texto.contains("0999999999") && !texto.contains("HISTORIAL PRIVADO"),
                "El resumen no debe filtrar datos privados del caso.");
    }

    private static void verificarRevisionDeEvidencia() {
        GestionEvidencias gestion = new GestionEvidencias();
        int codigo = gestion.registrar(1, "Fotografia", "Descripcion", "Procedencia",
                "2026-01-02", "referencia");
        ModuloEvidencias modulo = new ModuloEvidencias(gestion);

        verificar(modulo.actualizarEstado(codigo, "Descartada", "No corresponde", "Investigador") == 1,
                "Debe aceptar el estado Descartada y devolver exito.");
        Evidencia evidencia = modulo.buscar(codigo);
        verificar("Descartada".equals(evidencia.getEstado()), "Debe persistir el nuevo estado.");
        verificar(modulo.actualizarEstado(999, "Verificada", "Revisada", "Investigador") == -1,
                "Debe devolver error cuando el codigo de evidencia no existe.");
    }

    private static void verificarArray(int[] esperado, int[] actual) {
        verificar(Arrays.equals(esperado, actual), "Opciones esperadas "
                + Arrays.toString(esperado) + " pero se obtuvo " + Arrays.toString(actual));
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}