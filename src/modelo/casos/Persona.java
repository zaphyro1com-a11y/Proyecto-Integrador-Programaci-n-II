package modelo.casos;

// ======================================================
// CLASE PADRE
// Contiene los datos generales que puede tener una persona.
// ======================================================
public class Persona {

    //* Atributos */
    protected String nombre;
    protected int edad;

    //*  Constructor de la clase Persona. //
    public Persona(String nombre, int edad) {
        this.nombre = nombre;
        this.edad = edad;
    }

    //* Propiedades */

    public int getEdad() { return edad; }

    public String getNombre() { return nombre; }
}
