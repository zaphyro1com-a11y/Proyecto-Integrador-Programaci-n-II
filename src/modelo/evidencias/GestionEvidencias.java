
package modelo.evidencias;

// AUTOR: SEBASTIAN PAREDES PACHECO
// MODULO 3: ORGANIZACION Y REVISION DE EVIDENCIAS
// REGISTRAR EVIDENCIAS
// REVISAR EVIDENCIAS

import java.util.ArrayList;

public class GestionEvidencias {

    private ArrayList<Evidencia> evidencias;
    private int cantidad;

    //* Constructor */
    public GestionEvidencias() {
        evidencias = new ArrayList<>();

        cantidad = 0;
    }

    public void registrar(int codigoCaso, String tipo,
                          String descripcion, String procedencia,
                          String fecha, String archivo) {

        if (cantidad < 20) {

            if (codigoCaso > 0 && tipo != null && !tipo.equals("") &&
                    descripcion != null && !descripcion.equals("") &&
                    procedencia != null && !procedencia.equals("") &&
                    fecha != null && !fecha.equals("")) {

                Evidencia nueva = new Evidencia(
                        cantidad + 1,
                        codigoCaso,
                        tipo,
                        descripcion,
                        procedencia,
                        fecha,
                        archivo
                );

                evidencias.add(nueva);
                cantidad++;

                System.out.println("Evidencia registrada correctamente.");

            } else {
                System.out.println("Faltan datos de la evidencia.");
            }

        } else {
            System.out.println("No hay espacio para mas evidencias.");
        }
    }

    public Evidencia buscar(int codigo) {

        for (int i = 0; i < cantidad; i++) {

            if (evidencias.get(i).getCodigo() == codigo) {
                return evidencias.get(i);
            }
        }

        return null;
    }

    public void mostrarTodas() {

        if (cantidad == 0) {
            System.out.println("No hay evidencias registradas.");
            return;
        }

        for (int i = 0; i < cantidad; i++) {
            evidencias.get(i).mostrarEvidencia();
        }
    }

    public void revisar(int codigo, String estado,
                        String observacion) {

        Evidencia encontrada = buscar(codigo);

        if (encontrada != null) {

            if (estado != null &&
                    (estado.equals("Verificada") ||
                            estado.equals("Descartada"))) {

                if (observacion != null && !observacion.equals("")) {

                    encontrada.setEstado(estado);
                    encontrada.setObservacion(observacion);

                    System.out.println("Evidencia revisada correctamente.");

                } else {
                    System.out.println("Debes escribir una observacion.");
                }

            } else {
                System.out.println("Estado incorrecto.");
            }

        } else {
            System.out.println("No se encontro la evidencia.");
        }
    }

    public int getCantidad() {
        return cantidad;
    }

    public void revisarConDatos(int codigo, String estado,
                                String justificacion, String revisor,
                                String fecha) {

        Evidencia encontrada = buscar(codigo);

        if (encontrada != null) {

            if (estado != null &&
                    (estado.equals("Verificada") ||
                            estado.equals("Descartada"))) {

                if (justificacion != null && !justificacion.equals("") &&
                        revisor != null && !revisor.equals("") &&
                        fecha != null && !fecha.equals("")) {

                    encontrada.setEstado(estado);

                    encontrada.setObservacion(
                            justificacion + " | Revisor: " +
                                    revisor + " | Fecha: " + fecha
                    );

                    System.out.println("Evidencia revisada correctamente.");

                } else {
                    System.out.println("Faltan datos para la revision.");
                }

            } else {
                System.out.println("Estado incorrecto.");
            }

        } else {
            System.out.println("No se encontro la evidencia.");
        }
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
