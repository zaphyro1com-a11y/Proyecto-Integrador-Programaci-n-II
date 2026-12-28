package modelo.users;

public class Investigador extends Usuario {
    
    //* Constructor */
    public Investigador(int idUser, String nombre, String correo, String contrasena) {
        super(idUser, nombre, correo, contrasena);
    }

    @Override
    public String getUserClass(){ return "Investigador"; }

}
