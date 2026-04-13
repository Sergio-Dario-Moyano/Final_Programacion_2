/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Gestor;

/**
 *
 * @author sergio
 */

import Enums.EstadoVehiculo;
import Enums.TiposDeVehiculo;
import Exceptions.PatenteRepetidaException;
//import Exceptions.PatenteRepetidaException;
import Interfaces.CRUD;
import Models.Auto;
import Models.Camioneta;
import Models.Moto;
import Models.Vehiculo;
import Utilities.CsvUtilities;
import Utilities.DatUtilities;
import Utilities.JsonUtilities;
import Utilities.TxtUtilities;
import java.util.ArrayList;
import java.util.List;


//public class AdministradorDeVehiculos implements CRUD<Vehiculo>, Iterable<Vehiculo> {
    public class AdministradorDeVehiculos implements CRUD<Vehiculo>{
    
    private Vehiculo[] vehiculos;
    
    private int cantidadActual;
    
    private final int CAPACIDAD_INICIAL = 50;

    public AdministradorDeVehiculos() {
        this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
        this.cantidadActual = 0;
    }

    private void asegurarCapacidad() {
        if (cantidadActual >= vehiculos.length) {
            Vehiculo[] nuevoArray = new Vehiculo[vehiculos.length * 2];
            System.arraycopy(vehiculos, 0, nuevoArray, 0, vehiculos.length);
            this.vehiculos = nuevoArray;
        }
    }

    @Override
    public void agregar(Vehiculo entidad) throws PatenteRepetidaException {
        if (buscarPorPatente(entidad.getPatente()) != null) {
            throw new PatenteRepetidaException("La patente " + entidad.getPatente() + " ya existe en el sistema.");
        }
        asegurarCapacidad();
        vehiculos[cantidadActual] = entidad;
        cantidadActual++;
    }

    public Vehiculo leer(String patente) {
        return buscarPorPatente(patente);
    }

    @Override
    public boolean modificar(String patenteVieja, Vehiculo vehiculoNuevo) {
        for (int i = 0; i < cantidadActual; i++) {
            if (vehiculos[i].getPatente().equalsIgnoreCase(patenteVieja)) {
                if (!patenteVieja.equalsIgnoreCase(vehiculoNuevo.getPatente()) && 
                    buscarPorPatente(vehiculoNuevo.getPatente()) != null) {
                    return false; 
                }
                vehiculos[i] = vehiculoNuevo;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean eliminar(String patente) {
        for (int i = 0; i < cantidadActual; i++) {
            if (vehiculos[i].getPatente().equalsIgnoreCase(patente)) {
                for (int j = i; j < cantidadActual - 1; j++) {
                    vehiculos[j] = vehiculos[j + 1];
                }
                vehiculos[cantidadActual - 1] = null; 
                cantidadActual--;
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Vehiculo> buscarPorTipos(TiposDeVehiculo tipoVehiculo, EstadoVehiculo estado) {
        List<Vehiculo> filtrados = new ArrayList<>();
        for (int i = 0; i < cantidadActual; i++) {
            Vehiculo v = vehiculos[i];
            boolean coincideTipo = (tipoVehiculo == TiposDeVehiculo.TODOS || v.getTipo() == tipoVehiculo);
            boolean coincideEstado = (estado == EstadoVehiculo.TODOS || v.getEstadoVehiculo() == estado);
            
            if (coincideTipo && coincideEstado) {
                filtrados.add(v);
            }
        }
        return filtrados;
    }

    @Override
    public List<Vehiculo> listarTodo() {
        List<Vehiculo> lista = new ArrayList<>();
        for (int i = 0; i < cantidadActual; i++) {
            lista.add(vehiculos[i]);
        }
        return lista;
    }

    private Vehiculo buscarPorPatente(String patente) {
        for (int i = 0; i < cantidadActual; i++) {
            if (vehiculos[i].getPatente().equalsIgnoreCase(patente)) {
                return vehiculos[i];
            }
        }
        return null;
    }

    // --- ************ ARCHIVOS *********** ---
    
    //***************** MANEJO DE CSV ************
   
    public void guardarCSV() {
        try {
            CsvUtilities.sobrescribirCSV(listarTodo());
            System.out.println("Cambios guardados en CSV.");
        } catch (Exception e) {
            System.err.println("Error al escribir el archivo: " + e.getMessage());
        }
    }
  
    public void cargarCSV() {
        try {
            List<String> lineas = CsvUtilities.leerLineasCSV();
            this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
            this.cantidadActual = 0;
            
            for(String linea : lineas) {
                String[] parts = linea.split(",");
                String tipo = parts[0].toUpperCase().trim();
                Vehiculo v = null;

                if (tipo.equals("AUTO")) v = Auto.fromCSV(linea);
                else if (tipo.equals("MOTO")) v = Moto.fromCSV(linea);
                else if (tipo.equals("CAMIONETA")) v = Camioneta.fromCSV(linea);

                if (v != null) agregar(v);
            }
        } catch (Exception e) {
            System.err.println("Error al procesar el archivo CSV: " + e.getMessage());
        }
    }
    
    //***************** MANEJO DE TXT ************
   
    public void guardarDatosEnTXT() throws Exception {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantidadActual; i++) {
            // Guardamos usando el formato toCSV() para que sea fácil de recuperar luego
            sb.append(vehiculos[i].toCSV()).append("\n"); 
        }
        // Lo guardamos en un archivo dedicado a datos, sobrescribiendo (false)
        Utilities.TxtUtilities.guardarTexto("base_datos_vehiculos.txt", sb.toString(), false);
    }

 
    public void cargarDatosDesdeTXT() throws Exception {
        List<String> lineas = Utilities.TxtUtilities.leerTexto("base_datos_vehiculos.txt");
        
        // Limpiamos la memoria actual para cargar lo del archivo
        this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
        this.cantidadActual = 0;
        
        for (String linea : lineas) {
            String[] parts = linea.split(",");
            if (parts.length < 7) continue; // Evita líneas en blanco o corruptas
            
            String tipo = parts[0].toUpperCase().trim();
            Vehiculo v = null;

            if (tipo.equals("AUTO")) v = Auto.fromCSV(linea);
            else if (tipo.equals("MOTO")) v = Moto.fromCSV(linea);
            else if (tipo.equals("CAMIONETA")) v = Camioneta.fromCSV(linea);

            if (v != null) {
                try { 
                    agregar(v); 
                } catch (Exceptions.PatenteRepetidaException e) { 
                    // Si ya existe, lo ignoramos para no romper el ciclo
                }
            }
        }
    }
    
 
     public void exportarReporteTXT(String nombreArchivo, List<Vehiculo> listaFiltrada) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("==========================================\n");
        sb.append("      REPORTE DE FLOTA - ").append(java.time.LocalDate.now()).append("\n");
        sb.append("==========================================\n");
        
        if (listaFiltrada.isEmpty()) {
            sb.append("No hay vehículos que mostrar para este filtro.\n");
        } else {
            for (Vehiculo v : listaFiltrada) {
                sb.append(v.mostrarDetalles()).append("\n");
                sb.append("------------------------------------------\n");
            }
        }
        sb.append("Total de vehículos en el reporte: ").append(listaFiltrada.size()).append("\n");

        // Llamamos a tu clase utilitaria pasándole: Nombre, Texto y 'false' (para crear archivo nuevo)
        TxtUtilities.guardarTexto(nombreArchivo, sb.toString(), false); 
    }
    
   
    public void cargarDatosJSON() {
        try {
            List<java.util.Map<String, String>> datos = JsonUtilities.leerMapasJSON();
            for (java.util.Map<String, String> map : datos) {
                TiposDeVehiculo tipo = TiposDeVehiculo.valueOf(map.get("tipo"));
                Vehiculo v = null;
                switch (tipo) {
                    case AUTO: v = Auto.fromMap(map); break;
                    case MOTO: v = Moto.fromMap(map); break;
                    case CAMIONETA: v = Camioneta.fromMap(map); break;
                }
                
                if (v != null) {
                    if (leer(v.getPatente()) != null) modificar(v.getPatente(), v);
                    else agregar(v);
                }
            }
        } catch (Exception e) {
             System.err.println("Error al procesar el archivo JSON: " + e.getMessage());
        }
    }
    
    //***************** MANEJO DE JSON ************
    
   
    public void guardarDatosEnJSON() throws Exception {
        JsonUtilities.sobrescribirJSON(listarTodo());
    }

   
    public void cargarDatosDesdeJSON() throws Exception {
        List<java.util.Map<String, String>> datos = JsonUtilities.leerMapasJSON();
        this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
        this.cantidadActual = 0;

        for (java.util.Map<String, String> map : datos) {
            TiposDeVehiculo tipo = TiposDeVehiculo.valueOf(map.get("tipo"));
            Vehiculo v = null;
            if (tipo == TiposDeVehiculo.AUTO) v = Auto.fromMap(map);
            else if (tipo == TiposDeVehiculo.MOTO) v = Moto.fromMap(map);
            else if (tipo == TiposDeVehiculo.CAMIONETA) v = Camioneta.fromMap(map);
            
            if (v != null) agregar(v);
        }
    }

    //***************** MANEJO DE .DAT ************
    
    
   
    public void guardarDatosEnDAT() throws Exception {
        // Serializamos la lista completa como un solo objeto
        DatUtilities.guardarObjetos("respaldo_vehiculos.dat", listarTodo());
    }


    @SuppressWarnings("unchecked")
    public void cargarDatosDesdeDAT() throws Exception {
        Object objeto = DatUtilities.cargarObjetos("respaldo_vehiculos.dat");
        if (objeto instanceof List) {
            List<Vehiculo> listaRecuperada = (List<Vehiculo>) objeto;
            this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
            this.cantidadActual = 0;
            for (Vehiculo v : listaRecuperada) {
                agregar(v);
            }
        }
    }  
}
