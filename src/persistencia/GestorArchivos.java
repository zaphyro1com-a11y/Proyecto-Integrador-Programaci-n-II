package persistencia;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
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

public class GestorArchivos {

    public static ArrayList<Caso> cargarCasos() {
        Type tipoLista = new TypeToken<ArrayList<Caso>>() {}.getType();
        return cargarLista(Path.of("recursos", "casos.json"), tipoLista);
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
        try {
            String json = Files.readString(rutaArchivo, StandardCharsets.UTF_8);
            ArrayList<T> lista = new Gson().fromJson(json, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (IOException | JsonParseException e) {
            return new ArrayList<>();
        }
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
