package persistencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import modelo.avistamientos.Avistamiento;
import modelo.busquedas.AccionBusqueda;
import modelo.casos.Caso;
import modelo.evidencias.Evidencia;
import modelo.users.Administrador;
import modelo.users.Analista;
import modelo.users.Cliente;
import modelo.users.Investigador;
import modelo.users.Usuario;

public class GestorArchivos {

    public static ArrayList<Usuario> cargarUsuarios() {
        Type tipoLista = new TypeToken<ArrayList<Usuario>>() {}.getType();
        Path rutaArchivo = Path.of("recursos", "usuarios.json");
        if (Files.notExists(rutaArchivo)) return new ArrayList<>();

        try {
            String json = Files.readString(rutaArchivo, StandardCharsets.UTF_8);
            JsonElement contenido = JsonParser.parseString(json);
            if (!contenido.isJsonArray()) {
                throw new IllegalStateException("El archivo de usuarios debe contener una lista JSON.");
            }
            return crearGsonUsuarios().fromJson(contenido, tipoLista);
        } catch (IOException | JsonParseException e) {
            throw new IllegalStateException("No se pudieron cargar los usuarios.", e);
        }
    }

    public static boolean guardarUsuarios(ArrayList<Usuario> usuarios) {
        Type tipoLista = new TypeToken<ArrayList<Usuario>>() {}.getType();
        Path rutaArchivo = Path.of("recursos", "usuarios.json");

        try {
            Files.createDirectories(rutaArchivo.getParent());
            String json = crearGsonUsuarios().toJson(usuarios, tipoLista);
            Files.write(rutaArchivo, json.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static Gson crearGsonUsuarios() {
        return new GsonBuilder()
                .registerTypeAdapter(Usuario.class, new JsonSerializer<Usuario>() {
                    @Override
                    public JsonElement serialize(Usuario usuario, Type tipo,
                                                JsonSerializationContext contexto) {
                        JsonObject objeto = contexto.serialize(usuario, usuario.getClass()).getAsJsonObject();
                        objeto.addProperty("tipoUsuario", obtenerTipoUsuario(usuario));
                        return objeto;
                    }
                })
                .registerTypeAdapter(Usuario.class, new JsonDeserializer<Usuario>() {
                    @Override
                    public Usuario deserialize(JsonElement elemento, Type tipo,
                                              JsonDeserializationContext contexto) throws JsonParseException {
                        JsonObject objeto = elemento.getAsJsonObject();
                        JsonElement tipoUsuario = objeto.get("tipoUsuario");
                        if (tipoUsuario == null || tipoUsuario.isJsonNull()) {
                            throw new JsonParseException("Falta el tipo de usuario en usuarios.json");
                        }

                        Class<? extends Usuario> clase = obtenerClaseUsuario(tipoUsuario.getAsString());
                        return contexto.deserialize(elemento, clase);
                    }
                })
                .setPrettyPrinting()
                .create();
    }

    private static String obtenerTipoUsuario(Usuario usuario) {
        if (usuario instanceof Administrador) return "ADMINISTRADOR";
        if (usuario instanceof Investigador) return "INVESTIGADOR";
        if (usuario instanceof Analista) return "ANALISTA";
        if (usuario instanceof Cliente) return "CLIENTE";
        throw new IllegalArgumentException("Tipo de usuario no soportado: " + usuario.getClass().getName());
    }

    private static Class<? extends Usuario> obtenerClaseUsuario(String tipoUsuario) {
        switch (tipoUsuario) {
            case "ADMINISTRADOR": return Administrador.class;
            case "INVESTIGADOR": return Investigador.class;
            case "ANALISTA": return Analista.class;
            case "CLIENTE": return Cliente.class;
            default: throw new JsonParseException("Tipo de usuario desconocido: " + tipoUsuario);
        }
    }

    public static ArrayList<Caso> cargarCasos() {
        Type tipoLista = new TypeToken<ArrayList<Caso>>() {}.getType();
        Gson gson = new GsonBuilder()
            .registerTypeAdapter(Caso.class, (JsonDeserializer<Caso>) GestorArchivos::deserializarCaso)
            .create();
        return cargarLista(Path.of("recursos", "casos.json"), tipoLista, gson);
    }

    public static ArrayList<AccionBusqueda> cargarAcciones() {
        Type tipoLista = new TypeToken<ArrayList<AccionBusqueda>>() {}.getType();
        return cargarLista(Path.of("recursos", "acciones.json"), tipoLista);
    }

    public static ArrayList<Avistamiento> cargarAvistamientos() {
        Type tipoLista = new TypeToken<ArrayList<Avistamiento>>() {}.getType();
        return cargarLista(Path.of("recursos", "avistamientos.json"), tipoLista);
    }

    public static ArrayList<Evidencia> cargarEvidencias() {
        Type tipoLista = new TypeToken<ArrayList<Evidencia>>() {}.getType();
        return cargarLista(Path.of("recursos", "evidencias.json"), tipoLista);
    }

    private static <T> ArrayList<T> cargarLista(Path rutaArchivo, Type tipoLista) {
        return cargarLista(rutaArchivo, tipoLista, new Gson());
    }

    private static <T> ArrayList<T> cargarLista(Path rutaArchivo, Type tipoLista, Gson gson) {
        try {
            String json = Files.readString(rutaArchivo, StandardCharsets.UTF_8);
            ArrayList<T> lista = gson.fromJson(json, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException | JsonParseException e) {
            return new ArrayList<>();
        }
    }

    private static Caso deserializarCaso(JsonElement elemento, Type tipo,
                                         JsonDeserializationContext contexto) throws JsonParseException {
        JsonObject objeto = elemento.getAsJsonObject();
        String[] fechas = contexto.deserialize(objeto.get("fechaUltimaActualizacion"), String[].class);
        String[] motivos = contexto.deserialize(objeto.get("motivoUltimaActualizacion"), String[].class);

        Caso caso = new Caso(
                objeto.get("codigo").getAsInt(),
                objeto.get("nombre").getAsString(),
                objeto.get("edad").getAsInt(),
                objeto.get("caracteristicas").getAsString(),
                objeto.get("fechaDesaparicion").getAsString(),
                obtenerTextoOpcional(objeto, "horaDesaparicion"),
                obtenerTextoOpcional(objeto, "fechaHoraRegistro"),
                obtenerTextoOpcional(objeto, "salud"),
                objeto.get("lugar").getAsString(),
                objeto.get("contactoFamiliar").getAsString(),
                objeto.get("provincia").getAsString(),
                objeto.get("estado").getAsString(),
                fechas,
                motivos);
        return caso;
    }

    private static String obtenerTextoOpcional(JsonObject objeto, String campo) {
        JsonElement valor = objeto.get(campo);
        return valor == null || valor.isJsonNull() ? null : valor.getAsString();
    }

    public static boolean saveArrayList(ArrayList<?> lista, String nombreArchivo) {
        Path directorio = Path.of("recursos");
        Path rutaArchivo = directorio.resolve(nombreArchivo + ".json");

        try {
            Files.createDirectories(directorio);
            String json = new GsonBuilder().setPrettyPrinting().create().toJson(lista);
            Files.write(rutaArchivo, json.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean saveString(String contenido, Path rutaArchivo) {
    
        try {
            // Convertir el contenido a JSON
            Gson gson = new Gson();
            String json = gson.toJson(contenido);

            // Guardar el contenido en el archivo
            Files.write(rutaArchivo, json.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            return true; // Guardado exitoso
        } catch (IOException e) {
            e.printStackTrace();
            return false; // Error al guardar
        }

    }
    
}
