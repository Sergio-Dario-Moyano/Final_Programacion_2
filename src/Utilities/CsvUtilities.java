/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Utilities;

/**
 *
 * @author sergio
 */

import Interfaces.ISerializableCsv;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CsvUtilities {

    private static final String CARPETA = "src/Files";
    private static final String ARCHIVO_CSV = CARPETA + File.separator + "vehiculos.csv";

    public static <T extends ISerializableCsv> void sobrescribirCSV(List<T> lista) throws Exception {
        File dir = new File(CARPETA);
        if (!dir.exists()) dir.mkdirs();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ARCHIVO_CSV, false))) {
            for (T entidad : lista) {
                bw.write(entidad.toCSV());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new Exception("Error al guardar CSV: " + e.getMessage(), e);
        }
    }

    public static ArrayList<String> leerLineasCSV() throws Exception {
        ArrayList<String> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_CSV);
        
        if (!archivo.exists()) return lista; 
        
        try (BufferedReader br = new BufferedReader(new FileReader(ARCHIVO_CSV))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) lista.add(linea);
            }
        } catch (IOException e) {
            throw new Exception("Error al leer CSV: " + e.getMessage(), e);
        }
        
        return lista;
    }
}
