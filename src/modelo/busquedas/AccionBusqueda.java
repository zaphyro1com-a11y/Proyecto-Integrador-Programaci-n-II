package modelo.busquedas;

// ======================================================
// CLASE ACCION DE BUSQUEDA
// Representa una actividad que se realiza para buscar a alguien.
// ======================================================
public class AccionBusqueda {

    //* Atributos */
    private int codigo;
    private int codigoCaso;
    private String actividad;
    private String zona;
    private String responsable;
    private String fechaPrevista;
    private String estado;
    private String resultado;


    //* Estados */
    public static  enum estadosAcciones {
    
        PENDIENTE,
        EN_PROCESO,
        FINALIZADA
        
    }

    //* Constructor */
    public AccionBusqueda(int codigo, int codigoCaso, String actividad, String zona,
                          String responsable, String fechaPrevista) {
        this.codigo = codigo;
        this.codigoCaso = codigoCaso;
        this.actividad = actividad;
        this.zona = zona;
        this.responsable = responsable;
        this.fechaPrevista = fechaPrevista;
        this.estado = "Pendiente";
        this.resultado = "Sin resultado";
    }

    //* Propiedades */

    public int getCodigo() { return codigo; }

    public int getCodigoCaso() { return codigoCaso; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public String getActividad() { return actividad; }

    public String getZona() { return zona; }

    public String getResponsable() { return responsable; }

    public  String getFechaPrevista() { return fechaPrevista; }

}
