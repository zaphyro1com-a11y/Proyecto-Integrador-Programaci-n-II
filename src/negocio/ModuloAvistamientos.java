package negocio;

// Responsable de la clase y sus metodos: Gabriel Rivera.
// Modulo 2: registro, consulta y revision de avistamientos.
import javax.swing.*;

import modelo.avistamientos.Avistamiento;
import modelo.utilidades.LectorConsola;

import java.util.ArrayList;
import java.util.Scanner;

public class ModuloAvistamientos {

    private ArrayList<Avistamiento> avistamientos = new ArrayList<>();
    private int cantidad = 0;
    
    public void registrar(Scanner teclado, ModuloCasos casos) {
        if (cantidad >= avistamientos.size()) { System.out.println("Sin espacio."); return; }
        int codigoCaso = LectorConsola.numero(teclado, "Codigo del caso: ");
        if (casos.buscarCaso(codigoCaso) == null) { System.out.println("El caso no existe."); return; }
        String descripcion = LectorConsola.texto(teclado, "Descripcion: ");
        String lugar = LectorConsola.texto(teclado, "Lugar: ");
        String fecha = LectorConsola.texto(teclado, "Fecha (AAAA-MM-DD): ");
        String hora = LectorConsola.texto(teclado, "Hora: ");
        String contacto = LectorConsola.texto(teclado, "Contacto: ");
        if (descripcion.equals("") || lugar.equals("") || fecha.equals("")) { System.out.println("Faltan datos obligatorios."); return; }
        avistamientos.add(new Avistamiento(cantidad + 1, codigoCaso, descripcion, lugar, fecha, hora, contacto));
        cantidad++;
        System.out.println("Avistamiento registrado. Codigo: " + cantidad);
    }
    
    public Avistamiento buscar(int codigo) {
        for (int i = 0; i < cantidad; i++) if (avistamientos.get(i).getCodigo() == codigo) return avistamientos.get(i);
        return null;
    }

    // Devuelve un arreglo Estatico de avistamientos.
    public Avistamiento[] consultar() {
        if (cantidad == 0) return null;

        Avistamiento[] resultado = avistamientos.toArray(new Avistamiento[0]);
        return resultado;
    }
    
    public void revisar(Scanner teclado) {
        int codigo = LectorConsola.numero(teclado, "Codigo del avistamiento: ");
        Avistamiento a = buscar(codigo);
        if (a == null) { System.out.println("No se encontro el avistamiento."); return; }
        System.out.println("1. Pendiente\n2. Verificado\n3. Descartado");
        int opcion = LectorConsola.numero(teclado, "Estado: ");
        if (opcion == 1) a.setEstado("Pendiente");
        else if (opcion == 2) a.setEstado("Verificado");
        else if (opcion == 3) a.setEstado("Descartado");
        else { System.out.println("Opcion incorrecta."); return; }
        System.out.println("Avistamiento actualizado.");
    }

    public void descartarDuplicados(Scanner teclado){
        int codigoCaso = LectorConsola.numero(teclado, "Codigo del caso que desea revisar: ");
        int descartados = 0;

        for (Avistamiento base : avistamientos) {
            if (base == null
                    || base.getCodigoCaso() != codigoCaso
                    || base.getEstado().equalsIgnoreCase("Descartado"))
                continue;

            for (Avistamiento candidato : avistamientos) {
                if (candidato == null
                        || base == candidato
                        || candidato.getCodigoCaso() != codigoCaso
                        || candidato.getEstado().equalsIgnoreCase("Descartado")) {
                    continue;
                }

                if (base.getFecha().equalsIgnoreCase(candidato.getFecha())
                        && base.getLugar().equalsIgnoreCase(candidato.getLugar())) {
                    candidato.setEstado("Descartado");
                    descartados++;
                    JOptionPane.showMessageDialog(null, "Reporte Duplicado Detectado\nCodigo: " + candidato.getCodigo());
                }
            }
        }

        if (descartados == 0)
            System.out.println("No existen reportes duplicados\n");
        else
            System.out.println("Total de casos duplicados: " + descartados);

    }

    public void limpiarDescartados(){
        if (cantidad == 0)
            return;

        int eliminados = 0;
        int i = 0;

        while (i < cantidad) {
            if (avistamientos.get(i) != null
                && avistamientos.get(i).getEstado().equalsIgnoreCase("Descartado")) {

                for (int j = i; j < cantidad - 1; j++) {
                    avistamientos.set(j, avistamientos.get(j + 1));
                }
                avistamientos.remove(cantidad - 1);
                cantidad--;
                eliminados++;
            } else {
                i++;
            }
        }

        if (eliminados == 0)
            JOptionPane.showMessageDialog(null, "No habia avistamientos descartados para eliminar");
        else
            JOptionPane.showMessageDialog(null, "Avistamientos descartados eliminados: " + eliminados);
    }

    public int getCantidad() { return cantidad; }

    public Avistamiento obtener(int posicion) {
        if (posicion >= 0 && posicion < cantidad) return avistamientos.get(posicion);
        return null;
    }

    public int cargarAvistamientos(ArrayList<Avistamiento> avistamientosCargados) {
        if (avistamientosCargados == null) return -1;
        avistamientos.clear();
        avistamientos.addAll(avistamientosCargados);
        cantidad = avistamientos.size();
        return cantidad;
    }

}
