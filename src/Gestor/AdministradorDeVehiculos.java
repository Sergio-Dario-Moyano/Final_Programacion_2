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
import Interfaces.CRUD;
import Models.Auto;
import Models.Camioneta;
import Models.Moto;
import Models.Vehiculo;
import Utilities.CsvUtilities;
import Utilities.TxtUtilities;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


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
    
    public void guardarCSV() throws Exceptions.PersistenciaException {
        CsvUtilities.sobrescribirCSV(listarTodo());
    }
  
    public void cargarCSV() throws Exceptions.PersistenciaException {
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

            if (v != null) {
                try { agregar(v); } catch (PatenteRepetidaException ignored) {}
            }
        }
    }
    
    public void guardarDatosEnTXT() throws Exceptions.PersistenciaException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantidadActual; i++) {
            sb.append(vehiculos[i].toCSV()).append("\n"); 
        }
        try {
            Utilities.TxtUtilities.guardarTexto("base_datos_vehiculos.txt", sb.toString(), false);
        } catch (IOException e) {
            throw new Exceptions.PersistenciaException("Fallo la escritura del archivo TXT.", e);
        }
    }

    public void cargarDatosDesdeTXT() throws Exceptions.PersistenciaException {
        try {
            List<String> lineas = Utilities.TxtUtilities.leerTexto("base_datos_vehiculos.txt");
            this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
            this.cantidadActual = 0;
            
            for (String linea : lineas) {
                String[] parts = linea.split(",");
                if (parts.length < 7) continue; 
                
                String tipo = parts[0].toUpperCase().trim();
                Vehiculo v = null;

                if (tipo.equals("AUTO")) v = Auto.fromCSV(linea);
                else if (tipo.equals("MOTO")) v = Moto.fromCSV(linea);
                else if (tipo.equals("CAMIONETA")) v = Camioneta.fromCSV(linea);

                if (v != null) {
                    try { agregar(v); } catch (Exceptions.PatenteRepetidaException ignored) {}
                }
            }
        } catch (IOException e) {
            throw new Exceptions.PersistenciaException("Fallo la lectura del archivo TXT.", e);
        }
    }
    
    public void exportarReporteTXT(String nombreArchivo, List<Vehiculo> listaFiltrada) throws Exceptions.PersistenciaException {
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

        try {
            TxtUtilities.guardarTexto(nombreArchivo, sb.toString(), false); 
        } catch (IOException e) {
            throw new Exceptions.PersistenciaException("No se pudo exportar el reporte TXT.", e);
        }
    }
    
    
    //***************** MANEJO DE .DAT ************
    
    public void guardarDatosEnDAT() throws Exceptions.PersistenciaException {
        try {
            Utilities.DatUtilities.guardarObjetos("respaldo_vehiculos.dat", listarTodo());
        } catch (Exception e) {
            throw new Exceptions.PersistenciaException("Error al intentar guardar el respaldo binario (.dat).", e);
        }
    }

    @SuppressWarnings("unchecked")
    public void cargarDatosDesdeDAT() throws Exceptions.PersistenciaException {
        try {
            Object objeto = Utilities.DatUtilities.cargarObjetos("respaldo_vehiculos.dat");
            if (objeto instanceof java.util.List) {
                java.util.List<Vehiculo> listaRecuperada = (java.util.List<Vehiculo>) objeto;
                
                this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
                this.cantidadActual = 0;
                
                for (Vehiculo v : listaRecuperada) {
                    try { 
                        agregar(v); 
                    } catch (Exceptions.PatenteRepetidaException ignored) {
                        // Ignoramos si la patente ya existe al cargar el backup
                    }
                }
            }
        } catch (Exception e) {
            throw new Exceptions.PersistenciaException("Error al intentar recuperar el respaldo binario (.dat).", e);
        }
    }
    
    
    //***************** MANEJO DE JSON ************
    
    public void guardarDatosJSON() throws Exceptions.PersistenciaException {
        Utilities.JsonUtilities.sobrescribirJSON(listarTodo());
    }

    public void cargarDatosJSON() throws Exceptions.PersistenciaException {
        List<java.util.Map<String, String>> datos = Utilities.JsonUtilities.leerMapasJSON();
        this.vehiculos = new Vehiculo[CAPACIDAD_INICIAL];
        this.cantidadActual = 0;

        for (java.util.Map<String, String> map : datos) {
            Enums.TiposDeVehiculo tipo = Enums.TiposDeVehiculo.valueOf(map.get("tipo"));
            Vehiculo v = null;
            if (tipo == Enums.TiposDeVehiculo.AUTO) v = Auto.fromMap(map);
            else if (tipo == Enums.TiposDeVehiculo.MOTO) v = Moto.fromMap(map);
            else if (tipo == Enums.TiposDeVehiculo.CAMIONETA) v = Camioneta.fromMap(map);
            
            if (v != null) {
                try { 
                    agregar(v); 
                } catch (Exceptions.PatenteRepetidaException ignored) {
                    // Si ya existe al cargar, lo omitimos
                }
            }
        }
    }
}    