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
//import java.util.ArrayList;
//import java.util.List;

public class DatUtilities {
    private static final String CARPETA = "src/Files";

    public static void guardarObjetos(String nombreArchivo, Object contenido) throws IOException {
        File dir = new File(CARPETA);
        if (!dir.exists()) dir.mkdirs();
        
        String rutaCompleta = CARPETA + File.separator + nombreArchivo;
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(rutaCompleta))) {
            oos.writeObject(contenido);
        }
    }

    public static Object cargarObjetos(String nombreArchivo) throws IOException, ClassNotFoundException {
        String rutaCompleta = CARPETA + File.separator + nombreArchivo;
        File archivo = new File(rutaCompleta);
        
        if (!archivo.exists()) return null;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(archivo))) {
            return ois.readObject();
        }
    }
}