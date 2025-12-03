package utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import models.ProductoLimpieza;
import models.SerializarJSON;
import models.RestauracionObjeto;

public class UtilJSON<T> implements SerializarJSON<T>, RestauracionObjeto {
    
    private final Gson gson;
    
    public UtilJSON() {
        this.gson = new GsonBuilder()
            .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
            .setPrettyPrinting()
            .create();
    }
    
    @Override
    public void guardar(List<T> lista, String rutaArchivo) {
        try (Writer w = new FileWriter(rutaArchivo)) {
            gson.toJson(lista, w);
        } catch (IOException e) {
            System.out.println("No se pudo GUARDAR el archivo JSON: " + e.getMessage());
        }
    }
    
    @Override
    @SuppressWarnings("unchecked")
    public List<T> cargar(String rutaArchivo, Class<T> clase) {
        File file = new File(rutaArchivo);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        
        try (Reader reader = new FileReader(file)) {
            StringBuilder content = new StringBuilder();
            int ch;
            while ((ch = reader.read()) != -1) {
                content.append((char) ch);
            }
            
            String jsonContent = content.toString().trim();
            
            
            //metodo de contingencia para asegurarme la viabilidad del archivo
            if (jsonContent.isEmpty() || jsonContent.equals("[") || jsonContent.equals("{")) {
                System.out.println("JSON vacío o corrupto. Retornando lista vacía.");
                return new ArrayList<>();
            }
            
            Type tipo = TypeToken.getParameterized(List.class, Map.class).getType();
            List<Map<String, Object>> datos = gson.fromJson(jsonContent, tipo);
            
            if (datos == null || datos.isEmpty()) {
                return new ArrayList<>();
            }
            
            List<T> objetos = new ArrayList<>();
            
            for (Map<String, Object> d : datos) {
                if (clase == ProductoLimpieza.class) {
                    ProductoLimpieza p = RestauracionObjeto.reconstruirProducto(d);
                    objetos.add(clase.cast(p));
                } else {
                    T objeto = gson.fromJson(gson.toJson(d), clase);
                    objetos.add(objeto);
                }
            }
            
            return objetos;
            
        } catch (Exception e) {
            System.out.println("Error cargando JSON: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    private static class LocalDateAdapter implements com.google.gson.JsonSerializer<LocalDate>, 
                                                     com.google.gson.JsonDeserializer<LocalDate> {
        private final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE;
        
        @Override
        public com.google.gson.JsonElement serialize(LocalDate date, 
                                                    java.lang.reflect.Type type,
                                                    com.google.gson.JsonSerializationContext context) {
            return new com.google.gson.JsonPrimitive(date.format(formatter));
        }
        
        @Override
        public LocalDate deserialize(com.google.gson.JsonElement json, 
                                    java.lang.reflect.Type type,
                                    com.google.gson.JsonDeserializationContext context) {
            return LocalDate.parse(json.getAsString(), formatter);
        }
    }
}