package modelo.evidencias;
// AUTOR: SEBASTIAN PAREDES PACHECO
// MODULO 3: ORGANIZACION Y REVISION DE EVIDENCIAS
//REGISTRAR EVIDENCIAS
// REVISAR EVIDENCIAS

public class Evidencia {

    //* Atributos */
    private int codigo;
    private int codigoCaso;
    private String tipo;
    private String descripcion;
    private String procedencia;
    private String fecha;
    private String archivo;
    private String estado;
    private String observacion;

    //* Constructor */
    public Evidencia(int codigo, int codigoCaso, String tipo,
                     String descripcion, String procedencia,
                     String fecha, String archivo) {

        this.codigo = codigo;
        this.codigoCaso = codigoCaso;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.procedencia = procedencia;
        this.fecha = fecha;
        this.archivo = archivo;
        // Predeterminados //
        this.estado = "Pendiente";
        this.observacion = "Sin observacion";

    }

    //* Propiedades */
    
    public int getCodigo() { return codigo; }

    public int getCodigoCaso() { return codigoCaso; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    protected String getEvidencia() { return estado; }

    public String getArchivo() { return archivo; }

    public String getDescripcion() { return descripcion; }

    public String getFecha() { return fecha; }

    public String getProcedencia() { return procedencia; }

    public String getTipo() { return tipo; }

}
