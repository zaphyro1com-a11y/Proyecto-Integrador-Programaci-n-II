package modelo.users;

public class Analista extends Usuario {

    public Analista(int idUser, String nombre, String correo, String contrasena) {
        super(idUser, nombre, correo, contrasena);
    }

    @Override
    public String getUserClass(){ return "Analista"; }
    
}
