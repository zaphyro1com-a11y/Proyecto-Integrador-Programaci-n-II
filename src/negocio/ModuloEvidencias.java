package negocio;

// Responsable de la clase y sus metodos: Sebastian Paredes Pacheco.
// Modulo 3: RF05 registro y RF06 revision de evidencias.

import java.util.ArrayList;
import java.util.Scanner;

import modelo.evidencias.GestionEvidencias;
import modelo.utilidades.Entrada;
import modelo.evidencias.Evidencia;

public class ModuloEvidencias {

    public GestionEvidencias gestion;

    public ModuloEvidencias(GestionEvidencias gestion) { this.gestion = gestion; }
 
    public void registrar(Scanner teclado, ModuloCasos casos) {
        int codigoCaso = Entrada.numero(teclado, "Codigo del caso: ");
        if (casos.buscarCaso(codigoCaso) == null) { System.out.println("El caso no existe."); return; }
        String tipo = Entrada.texto(teclado, "Tipo (fotografia, documento, testimonio, video): ");
        String descripcion = Entrada.texto(teclado, "Descripcion: ");
        String procedencia = Entrada.texto(teclado, "Procedencia: ");
        String fecha = Entrada.texto(teclado, "Fecha (AAAA-MM-DD): ");
        String archivo = Entrada.texto(teclado, "Nombre o ruta del archivo (opcional): ");
        gestion.registrar(codigoCaso, tipo, descripcion, procedencia, fecha, archivo);
    }
    
    public void revisar(Scanner teclado) {
        int codigo = Entrada.numero(teclado, "Codigo de la evidencia: ");
        if (gestion.buscar(codigo) == null) { System.out.println("No se encontro la evidencia."); return; }
        System.out.println("1. Verificada\n2. Descartada");
        int opcion = Entrada.numero(teclado, "Nuevo estado: ");
        String estado;
        if (opcion == 1) estado = "Verificada";
        else if (opcion == 2) estado = "Descartada";
        else { System.out.println("Opcion incorrecta."); return; }
        String justificacion = Entrada.texto(teclado, "Justificacion: ");
        String revisor = Entrada.texto(teclado, "Nombre del revisor: ");
        String fecha = Entrada.texto(teclado, "Fecha de revision (AAAA-MM-DD): ");
        gestion.revisarConDatos(codigo, estado, justificacion, revisor, fecha);
    }

    public int cargarEvidencias(ArrayList<Evidencia> evidenciasCargadas) {
        return gestion.cargarEvidencias(evidenciasCargadas);
    }

}
