/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Utilities;

/**
 *
 * @author sergio
 */

import Interfaces.IMapAbleJson;
import Exceptions.PersistenciaException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class JsonUtilities {

    private static final String CARPETA = "src/Files";
    private static final String ARCHIVO_JSON = CARPETA + File.separator + "vehiculos.json";

    public static <T extends IMapAbleJson> void sobrescribirJSON(List<T> lista) throws PersistenciaException {
        File dir = new File(CARPETA);
        if (!dir.exists()) dir.mkdirs();

        List<Map<String, String>> datosParaGuardar = new ArrayList<>();
        for (T entidad : lista) {
            datosParaGuardar.add(entidad.toMap());
        }

        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String json = gson.toJson(datosParaGuardar);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(ARCHIVO_JSON, false))) {
            writer.write(json);
        } catch (IOException e) {
            throw new PersistenciaException("Error al guardar el archivo JSON.", e);
        }
    }

    public static List<Map<String, String>> leerMapasJSON() throws PersistenciaException {
        File archivo = new File(ARCHIVO_JSON);
        if (!archivo.exists()) return new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO_JSON))) {
            Gson gson = new Gson();
            Type tipoLista = new TypeToken<List<Map<String, String>>>(){}.getType();
            List<Map<String, String>> lista = gson.fromJson(br, tipoLista);
            return lista != null ? lista : new ArrayList<>();
        } catch (Exception e) {
            throw new PersistenciaException("Error al leer el archivo JSON.", e);
        }
    }
}
