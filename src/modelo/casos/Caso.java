package modelo.casos;

import java.util.Arrays;

// ======================================================
// CLASE HIJA: CASO
// Utiliza extends para heredar nombre y edad de Persona.
// ======================================================
public class Caso extends Persona {

    private static final int TAMANO_HISTORIAL = 6;

    //* Atributos */
    private int codigo;
    private String caracteristicas;
    private String fechaDesaparicion;
    private String lugar;
    private String contactoFamiliar;
    private String provincia;
    private String estado;
    private String[] fechaUltimaActualizacion;
    private String[] motivoUltimaActualizacion;

    //* Estados */
    public static enum estadoCasos {
        
        ABIERTO,
        EN_SEGUIMIENTO,
        CERRADO
        
    }; 

    //* Constructor //
    public Caso(int codigo, String nombre, int edad, String caracteristicas,
                String fechaDesaparicion, String lugar,
                String contactoFamiliar, String provincia) {

        this(codigo, nombre, edad, caracteristicas, fechaDesaparicion, lugar,
                contactoFamiliar, provincia, "Abierto", new String[0], new String[0]);
    }

    public Caso(int codigo, String nombre, int edad, String caracteristicas,
                String fechaDesaparicion, String lugar, String contactoFamiliar,
                String provincia, String estado, String[] fechaUltimaActualizacion,
                String[] motivoUltimaActualizacion) {

        super(nombre, edad);
        this.codigo = codigo;
        this.caracteristicas = caracteristicas;
        this.fechaDesaparicion = fechaDesaparicion;
        this.lugar = lugar;
        this.contactoFamiliar = contactoFamiliar;
        this.provincia = provincia;
        this.estado = estado;

        String[][] historial = normalizarHistorial(fechaUltimaActualizacion, motivoUltimaActualizacion);
        this.fechaUltimaActualizacion = historial[0];
        this.motivoUltimaActualizacion = historial[1];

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

    public String[] getFechaUltimaActualizacion() { return fechaUltimaActualizacion.clone(); }

    public String[] getMotivoUltimaActualizacion() { return motivoUltimaActualizacion.clone(); }

    public void setUltimaActualizacion(String fecha, String motivo) {
        for (int i = 0; i < TAMANO_HISTORIAL; i++) {
            if (estaVacio(fechaUltimaActualizacion[i]) && estaVacio(motivoUltimaActualizacion[i])) {
                fechaUltimaActualizacion[i] = fecha;
                motivoUltimaActualizacion[i] = motivo;
                return;
            }
        }

        System.arraycopy(fechaUltimaActualizacion, 1, fechaUltimaActualizacion, 0, TAMANO_HISTORIAL - 1);
        System.arraycopy(motivoUltimaActualizacion, 1, motivoUltimaActualizacion, 0, TAMANO_HISTORIAL - 1);
        fechaUltimaActualizacion[TAMANO_HISTORIAL - 1] = fecha;
        motivoUltimaActualizacion[TAMANO_HISTORIAL - 1] = motivo;
    }

    //* Metodos */

    private static String[][] normalizarHistorial(String[] fechas, String[] motivos) {
        String[] fechasNormalizadas = new String[TAMANO_HISTORIAL];
        String[] motivosNormalizados = new String[TAMANO_HISTORIAL];
        Arrays.fill(fechasNormalizadas, "");
        Arrays.fill(motivosNormalizados, "");
        int cantidad = Math.max(fechas == null ? 0 : fechas.length, motivos == null ? 0 : motivos.length);
        int destino = 0;

        for (int i = 0; i < cantidad; i++) {
            String fecha = fechas != null && i < fechas.length ? fechas[i] : null;
            String motivo = motivos != null && i < motivos.length ? motivos[i] : null;
            if (!estaVacio(fecha) || !estaVacio(motivo)) {
                if (destino == TAMANO_HISTORIAL) {
                    System.arraycopy(fechasNormalizadas, 1, fechasNormalizadas, 0, TAMANO_HISTORIAL - 1);
                    System.arraycopy(motivosNormalizados, 1, motivosNormalizados, 0, TAMANO_HISTORIAL - 1);
                    destino--;
                }
                fechasNormalizadas[destino] = fecha;
                motivosNormalizados[destino] = motivo;
                destino++;
            }
        }

        return new String[][] { fechasNormalizadas, motivosNormalizados };
    }

    private static boolean estaVacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    public String getCaracteristicas() { return caracteristicas; }

    public String getContactoFamiliar() { return contactoFamiliar; }

}
