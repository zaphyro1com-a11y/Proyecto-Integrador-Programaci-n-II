package modelo.users;

import javax.swing.JOptionPane;

public class Administrador extends Usuario {


    public Administrador(int idUser, String nombre, String correo, String contrasena) {
        super(idUser, nombre, correo, contrasena);
    }


    public void gestionarCasos() {
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión como administrador para gestionar casos.");
            return;
        }
        String opcion = JOptionPane.showInputDialog(null,
                "Gestión de casos:\n1. Registrar caso\n2. Actualizar estado\nIngrese una opción:");
        if (opcion != null && !opcion.isBlank()) {
            JOptionPane.showMessageDialog(null, "Operación de casos (" + opcion.trim() + ") ejecutada.");
        }
    }

    public void gestionarEvidencias() {
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión como administrador para gestionar evidencias.");
            return;
        }
        String idEvidencia = JOptionPane.showInputDialog(null, "Ingrese el ID de la evidencia a evaluar:");
        if (idEvidencia != null && !idEvidencia.isBlank()) {
            JOptionPane.showMessageDialog(null, "Evidencia #" + idEvidencia.trim() + " gestionada.");
        }
    }

    public void gestionarAccionesBusqueda() {
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión como administrador para gestionar acciones de búsqueda.");
            return;
        }
        String accion = JOptionPane.showInputDialog(null, "Ingrese la acción o zona de búsqueda a actualizar:");
        if (accion != null && !accion.isBlank()) {
            JOptionPane.showMessageDialog(null, "Acción de búsqueda '" + accion.trim() + "' actualizada.");
        }
    }

    public void gestionarPermisos() {
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión como administrador para gestionar permisos.");
            return;
        }
        String usuarioId = JOptionPane.showInputDialog(null, "Ingrese el ID del usuario para actualizar permisos:");
        if (usuarioId != null && !usuarioId.isBlank()) {
            JOptionPane.showMessageDialog(null, "Permisos actualizados para el usuario [" + usuarioId.trim() + "].");
        }
    }

    @Override
    public String getUserClass(){ return "Administrador"; }

}