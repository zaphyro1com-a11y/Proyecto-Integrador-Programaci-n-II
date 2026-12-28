package modelo.users;

import javax.swing.*;

public class Cliente extends Usuario{


    public Cliente(int idUser, String nombre, String correo, String contrasena) {
        super(idUser, nombre, correo, contrasena);
    
    }

    public boolean verConsultarInformacion(){
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión para consultar información.");
            return false;
        }
        String idCaso = JOptionPane.showInputDialog(null, "Ingrese el ID del caso para consultar información pública:");
        if (idCaso == null || idCaso.isBlank()) {
            return false;
        }
        JOptionPane.showMessageDialog(null, "Información pública consultada para el caso #" + idCaso.trim() + ".");
        return true;
    }

    public boolean registrarAvistamiento() {
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión para registrar un avistamiento.");
            return false;
        }
        String detalle = JOptionPane.showInputDialog(null, "Ingrese lugar, fecha y detalle del avistamiento:");
        if (detalle == null || detalle.isBlank()) {
            JOptionPane.showMessageDialog(null, "No se registró el avistamiento: datos incompletos.");
            return false;
        }
        JOptionPane.showMessageDialog(null, "Avistamiento registrado y enviado a revisión.");
        return true;
    }

    public void solicitarAvistamiento() {
        if (!isActivo()) {
            JOptionPane.showMessageDialog(null, "Debe iniciar sesión para solicitar información de avistamientos.");
            return;
        }
        String idCaso = JOptionPane.showInputDialog(null, "Ingrese el ID del caso para solicitar actualización de avistamientos:");
        if (idCaso != null && !idCaso.isBlank()) {
            JOptionPane.showMessageDialog(null, "Solicitud de avistamientos registrada para el caso #" + idCaso.trim() + ".");
        }
    }

    @Override
    public String getUserClass(){ return "Cliente"; }

}
