package modelo.casos;

// ======================================================
// CLASE HIJA: CASO
// Utiliza extends para heredar nombre y edad de Persona.
// ======================================================
public class Caso extends Persona {

    //* Atributos */
    private int codigo;
    private String caracteristicas;
    private String fechaDesaparicion;
    private String lugar;
    private String contactoFamiliar;
    private String provincia;
    private String estado;
    private String motivoUltimaActualizacion;
    //private int codigoCaso;

    //* Constructor //
    public Caso(int codigo, String nombre, int edad, String caracteristicas,
                String fechaDesaparicion, String lugar,
                String contactoFamiliar, String provincia) {

        super(nombre, edad);
        this.codigo = codigo;
        this.caracteristicas = caracteristicas;
        this.fechaDesaparicion = fechaDesaparicion;
        this.lugar = lugar;
        this.contactoFamiliar = contactoFamiliar;
        this.provincia = provincia;
        this.estado = "Abierto";
        this.motivoUltimaActualizacion = "";

    }

    //* Propiedades */

    public int getCodigo() { return codigo; }

    public String getNombre() { return nombre; }

    public int getEdad() { return edad; }

    public String getFechaDesaparicion() { return fechaDesaparicion; }

    public String getLugar() { return lugar; }

    public String getProvincia() { return provincia; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getMotivoUltimaActualizacion() { return motivoUltimaActualizacion; }
    public void setMotivoUltimaActualizacion(String motivo) { this.motivoUltimaActualizacion = motivo; }

    public String getCaracteristicas() { return caracteristicas; }

    public String getContactoFamiliar() { return contactoFamiliar; }

}
