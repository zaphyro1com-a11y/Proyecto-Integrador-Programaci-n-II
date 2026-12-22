
package modelo.evidencias;

// AUTOR: SEBASTIAN PAREDES PACHECO
// MODULO 3: ORGANIZACION Y REVISION DE EVIDENCIAS
// REGISTRAR EVIDENCIAS
// REVISAR EVIDENCIAS

import java.util.ArrayList;

public class GestionEvidencias {

    //* Atributos */
    private ArrayList<Evidencia> evidencias;
    private int cantidad;

    //* Constructor */
    public GestionEvidencias() {
        evidencias = new ArrayList<>();

        cantidad = 0;
    }

    // Permite registrar una nueva evidencia y devuelve el codigo de la misma una vez este registrada
    public int registrar(int codigoCaso, String tipo,
                          String descripcion, String procedencia,
                          String fecha, String archivo) {

        if (codigoCaso > 0 && tipo != null && !tipo.equals("") &&
                    descripcion != null && !descripcion.equals("") &&
                    procedencia != null && !procedencia.equals("") &&
                    fecha != null && !fecha.equals("")) {

            int codigoEvidencia = getSiguienteCodigo();    
            
            evidencias.add(new Evidencia(codigoEvidencia, codigoCaso, tipo, descripcion,
                                        procedencia, fecha, archivo));
            cantidad++;

            return codigoEvidencia;

        } else { return -1; }

    }

    private int getSiguienteCodigo(){

        int codigoMayor = 0;

        for (Evidencia evidencia : evidencias) {
            if (evidencia.getCodigo() > codigoMayor) codigoMayor = evidencia.getCodigo();
        }

        return codigoMayor + 1;

    }

    public Evidencia buscar(int codigo) {

        for (int i = 0; i < cantidad; i++) {
            if (evidencias.get(i).getCodigo() == codigo) {
                return evidencias.get(i);
            }
        }

        return null;
    }

    // Devuelve una lista con todas las evidencias
    public Evidencia[] consultar() {

        if (cantidad == 0) { return null; }

        Evidencia[] resultado = evidencias.toArray(new Evidencia[0]);

        return resultado;

    }

    public int revisar(int codigo, String estado, String observacion) {

        Evidencia encontrada = buscar(codigo);

        if (encontrada != null) {

            if (estado != null &&
                    (estado.equals("Verificada") ||
                            estado.equals("Descartada"))) {

                if (observacion != null && !observacion.equals("")) {

                    encontrada.setEstado(estado);
                    encontrada.setObservacion(observacion);

                    return 1;
                }
            }
        }

        return -1;
    }

    public int getCantidad() { return cantidad; }

    public int revisar(int codigo, String estado, String justificacion, String revisor, String fecha) {

        Evidencia encontrada = buscar(codigo);

        if (encontrada != null) {

            if (estado != null &&
                    (estado.equals("Verificada") ||
                            estado.equals("Descartada"))) {

                if (justificacion != null && !justificacion.equals("") &&
                        revisor != null && !revisor.equals("") &&
                        fecha != null && !fecha.equals("")) {

                    encontrada.setEstado(estado);

                    encontrada.setObservacion( justificacion + " | Revisor: " + revisor + " | Fecha: " + fecha);

                    return 1;
                } 
            } 
        } 

        return -1;
    }

    public Evidencia obtenerEvidencia(int i) {

        if (i >= 0 && i < cantidad) {
            return evidencias.get(i);
        }

        return null;
    }

    public int cargarEvidencias(ArrayList<Evidencia> evidenciasCargadas) {

        if (evidenciasCargadas != null) {

            evidencias.clear();
            evidencias.addAll(evidenciasCargadas);
            cantidad = evidencias.size();

        } else { return -1; }

        return cantidad;
    }

}
