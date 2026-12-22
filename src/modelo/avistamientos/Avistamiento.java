package modelo.avistamientos;
// ======================================================
// CLASE AVISTAMIENTO
// Representa un reporte ciudadano relacionado con un caso.
// ======================================================
public class Avistamiento {

    //* Atributos */
    private int codigo;
    private int codigoCaso;
    private String descripcion;
    private String lugar;
    private String fecha;
    private String hora;
    private String contacto;
    private String estado;

    //* Estados */
    public static enum estadoAvistamiento {
    
        PENDIENTE,
        VERIFICADO,
        DESCARTADO
        
    };

    //* Constructor */
    public Avistamiento(int codigo, int codigoCaso, String descripcion,
                        String lugar, String fecha, String hora, String contacto) {
        this.codigo = codigo;
        this.codigoCaso = codigoCaso;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.fecha = fecha;
        this.hora = hora;
        this.contacto = contacto;
        this.estado = "Pendiente";
    }

    //* Propiedades */

    public int getCodigo() { return codigo; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getCodigoCaso() {return codigoCaso;}

    public String getFecha() { return fecha; }

    public String getLugar() { return lugar; }

    public String getDescripcion() { return descripcion; }

    public String getHora() { return hora; }

    public String getContacto() { return contacto; }

}
