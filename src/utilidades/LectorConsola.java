package utilidades;

// Responsable: integracion grupal.
// Metodos de lectura compartidos por los cinco modulos.

import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class LectorConsola {

    //* Leer Enteros */

    // Devuelve cualquier numero ingresado
    public static int leerInt(Scanner teclado, String mensaje) {
        
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine();
            try { return Integer.parseInt(texto.trim()); }
            catch (NumberFormatException e) { System.out.println("Ingrese un numero valido."); }
        }

    }

    // Devuelve un numero ingresado siempre que este en el rango
    public static int leerInt(Scanner teclado, String mensaje, String msjError, int min, int max){

        int num;

         while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine();
            try { num = Integer.parseInt(texto.trim()); }
            catch (NumberFormatException e) { System.out.println("Ingrese un numero valido."); continue; }
            
            if (num >= min && num <= max){ return num; }
            else { System.out.println(msjError); }

        }

    }

    //* Leer Strings */
    public static String leerString(Scanner teclado, String mensaje) {
        System.out.print(mensaje);
        return teclado.nextLine().trim();
    }
    
    //* Leer Fechas */
    // Lee una fecha valida en formato ISO AAAA-MM-DD, compatible con LocalDate.
    public static String leerFecha(Scanner teclado, String mensaje){
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine().trim();
            try {
                return LocalDate.parse(texto).toString();
            } catch (DateTimeParseException e) {
                System.out.println("Ingrese una fecha valida en formato AAAA-MM-DD (por ejemplo, 2026-12-22).");
            }
        }
    }

    public static String leerHora(Scanner teclado, String mensaje){
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine().trim();
            try {
                return LocalTime.parse(texto).withSecond(0).withNano(0).toString();
            } catch (DateTimeParseException e) {
                System.out.println("Ingrese una hora valida en formato HH:mm (por ejemplo, 14:30).");
            }
        }
    }

    //* Leer numeros moviles */
    // Lee un numero de 10 digitos en String
    public static String leerNumeroMovil(Scanner teclado, String mensaje){
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine().trim();
            if (texto.matches("[0-9]{10}")) {
                return texto;
            }
            System.out.println("Ingrese exactamente 10 digitos numericos, sin signos.");
        }
    }

    //* Leer opciones de si o no */
    // devuelve false o true en funcion de si la entrada es si o no
    public static boolean elegirOpcion(Scanner teclado, String mensaje){

        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine();
            if(texto.equalsIgnoreCase("si") || texto.equalsIgnoreCase("s")){
                return true;
            }else if(texto.equalsIgnoreCase("no") || texto.equalsIgnoreCase("n")){
                return false;
            }
        System.out.println("Ingrese exactamente (si) o (no).");
        
        }
    }

    //* Espera antes de continuar */
    public static void pausar(Scanner teclado, String mensaje) {
        System.out.print(mensaje);
        if (teclado.hasNextLine()) {
            teclado.nextLine(); 
        }
    }

    public static void pausar(Scanner teclado){

        System.out.print("Presione Enter Para Continuar...");
        if (teclado.hasNextLine()) {
            teclado.nextLine(); 
        }

    }

    //* Leer correos electronicos */
    public static String leerCorreo(Scanner teclado, String mensaje) {
    while (true) {
        System.out.print(mensaje);
        String texto = teclado.nextLine().trim();
        if (texto.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return texto;
        }
        System.out.println("Ingrese un correo electronico valido (por ejemplo, usuario@correo.com).");
    }
}

}
