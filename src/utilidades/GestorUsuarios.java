package utilidades;

import java.util.ArrayList;

import modelo.users.Administrador;
import modelo.users.Analista;
import modelo.users.Cliente;
import modelo.users.Investigador;
import modelo.users.Usuario;
import persistencia.GestorArchivos;

public class GestorUsuarios {
    
    public static final int REGISTRO_EXITOSO = 0;
    public static final int ERROR_DATOS_INVALIDOS = -1;
    public static final int ERROR_CORREO_DUPLICADO = -2;
    public static final int ERROR_NO_ES_PRIMER_USUARIO = -3;
    public static final int ERROR_PERSISTENCIA = -4;

    ArrayList<Usuario> usuarios;

    //* Estados (Tipos de usuarios) */
    public enum ClasificacionUsuarios {
        ADMINISTRADOR,
        INVESTIGADOR,
        ANALISTA,
        CLIENTE
    };

    //*Constructor */
    public GestorUsuarios(){
        usuarios = cargarDatos();

    }

    //*Propiedades */
    public int getCantidadUsuarios() { return usuarios.size(); }
    public ArrayList<Usuario> getUsuarios(){ return usuarios; }

    //*Metodos */
    public int registrarUsuario(String correo, String password, String nombre,ClasificacionUsuarios tipoUsuario ) {

        if (correo == null || correo.isBlank() || password == null || password.isBlank()
                || tipoUsuario == null) {
            return ERROR_DATOS_INVALIDOS;
        }

        for (Usuario usuario : usuarios) {
            if (usuario.getCorreo().equals(correo)) return ERROR_CORREO_DUPLICADO;
        }

        int userID = getSiguienteID();

        if (nombre == null || nombre.isEmpty()){
            nombre = "User_" + userID;

        }

        // Registrar usuario segun su tipo
        switch (tipoUsuario) {

            // admin
            case ClasificacionUsuarios.ADMINISTRADOR :
                usuarios.add(new Administrador(userID, nombre, correo, password));
                
                break;
            //investifgador
            case ClasificacionUsuarios.INVESTIGADOR:
                usuarios.add(new Investigador(userID, nombre, correo, password));

                break;
            // analista
            case ClasificacionUsuarios.ANALISTA:
                usuarios.add(new Analista(userID, nombre, correo, password));

                break;
            // Cliente
            case ClasificacionUsuarios.CLIENTE:
                usuarios.add(new Cliente(userID, nombre, correo, password));

                break;
            default:
                break;
        }

        Usuario usuarioRegistrado = usuarios.get(usuarios.size() - 1);
        if (!guardarDatos()) {
            usuarios.remove(usuarioRegistrado);
            return ERROR_PERSISTENCIA;
        }
        return REGISTRO_EXITOSO;
    }

    public int registrarAdministradorInicial(String correo, String password, String nombre) {
        if (!usuarios.isEmpty()) return ERROR_NO_ES_PRIMER_USUARIO;
        return registrarUsuario(correo, password, nombre, ClasificacionUsuarios.ADMINISTRADOR);

    }

    public Usuario validarUsuario(String correo, String password){

        for (Usuario usuario : usuarios){
            if (usuario.iniciarSesion(correo, password)){
                return usuario; 

            }
        }

        return null;

    }

    public boolean eliminarUsuario(String correo, String password){

        //no eliminar el ultimo usuario (asi mismo)
        if (usuarios.size() == 1){ return false; }

        Usuario usuarioEliminar = validarUsuario(correo, password); 
        boolean eliminado = usuarios.remove(usuarioEliminar);
        if (!eliminado) return false;
        if (guardarDatos()) return true;
        usuarios.add(usuarioEliminar);
        return false;

    }

    private int getSiguienteID(){
        
        int codigoMayor = 0;

        for (Usuario usuario : usuarios) {
            if (usuario.getIdUser() > codigoMayor) codigoMayor = usuario.getIdUser();
        }

        return codigoMayor + 1;

    }

    private boolean guardarDatos(){

        return GestorArchivos.guardarUsuarios(usuarios);

    }

    private ArrayList<Usuario> cargarDatos(){
        return GestorArchivos.cargarUsuarios();
    }

}
