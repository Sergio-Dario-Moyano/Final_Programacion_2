/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Utilities;

/**
 *
 * @author sergio
 */

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TxtUtilities {
    private static final String CARPETA = "src/Files";

    // MÉTODO PARA GUARDAR (Acepta el nombre del archivo dinámicamente)
    public static void guardarTexto(String nombreArchivo, String contenido, boolean anexar) throws IOException {
        File dir = new File(CARPETA);
        if (!dir.exists()) dir.mkdirs();
        
        String rutaCompleta = CARPETA + File.separator + nombreArchivo;
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(rutaCompleta, anexar))) { 
            writer.write(contenido);
            // Ya no ponemos writer.newLine() aquí para no generar saltos extra si el StringBuilder ya los tiene
        }
        System.out.println("Archivo guardado en: " + rutaCompleta);
    }

    // MÉTODO PARA RECUPERAR (Para tu persistencia de datos)
    public static List<String> leerTexto(String nombreArchivo) throws IOException {
        List<String> lineas = new ArrayList<>();
        String rutaCompleta = CARPETA + File.separator + nombreArchivo;
        File archivo = new File(rutaCompleta);
        
        if (!archivo.exists()) return lineas;

        try (BufferedReader reader = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (!linea.trim().isEmpty()) lineas.add(linea);
            }
        }
        return lineas;
    }
}
