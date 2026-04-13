/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package Models;

/**
 *
 * @author sergio
 */

import Enums.EstadoVehiculo;
import Enums.TiposDeVehiculo;
import Interfaces.IMapAbleJson;
import Interfaces.ISerializableCsv;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public abstract class Vehiculo implements Comparable<Vehiculo>, Serializable, IMapAbleJson, ISerializableCsv {
    
    // Usamos private para máxima seguridad, accediendo vía getters en las hijas
    private TiposDeVehiculo tipo; 
    private String marca;        
    private String modelo;       
    private String patente;
    private float kilometros;    
    private int cantidadDePuertas; 
    private EstadoVehiculo estadoVehiculo;
    private LocalDate fechaAlquiler;

    public Vehiculo(TiposDeVehiculo tipo, String marca, String modelo, String patente, float kilometros, int cantidadDePuertas, EstadoVehiculo estadoVehiculo, LocalDate fechaAlquiler) {
        // Centralizamos la inicialización en los setters para validar datos
        this.setTipo(tipo);
        this.setMarca(marca);
        this.setModelo(modelo);
        this.setPatente(patente);
        this.setKilometros(kilometros);
        this.setCantidadDePuertas(cantidadDePuertas);
        this.setEstadoVehiculo(estadoVehiculo);
        this.setFechaAlquiler(fechaAlquiler);
    }

    // --- Getters y Setters ---
    public TiposDeVehiculo getTipo() { return tipo; }
    public void setTipo(TiposDeVehiculo tipo) { this.tipo = tipo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { 
        if(marca == null || marca.trim().isEmpty()) throw new IllegalArgumentException("Marca inválida");
        this.marca = marca; 
    }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }

    public float getKilometros() { return kilometros; }
    public void setKilometros(float kilometros) { 
        if(kilometros < 0) throw new IllegalArgumentException("Kms negativos");
        this.kilometros = kilometros; 
    }

    public int getCantidadDePuertas() { return cantidadDePuertas; }
    public void setCantidadDePuertas(int cantidadDePuertas) { this.cantidadDePuertas = cantidadDePuertas; }

    public EstadoVehiculo getEstadoVehiculo() { return estadoVehiculo; }
    public void setEstadoVehiculo(EstadoVehiculo estadoVehiculo) { this.estadoVehiculo = estadoVehiculo; }

    public LocalDate getFechaAlquiler() { return fechaAlquiler; }
    public void setFechaAlquiler(LocalDate fechaAlquiler) { this.fechaAlquiler = fechaAlquiler; }

    // --- Métodos de Persistencia ---
    public String toCSV() {
        return String.format(java.util.Locale.US, "%s,%s,%s,%s,%.2f,%d,%s,%s",
            tipo.name(),
            marca, modelo,
            patente, kilometros,
            cantidadDePuertas,
            estadoVehiculo.name(),
            (fechaAlquiler != null ? fechaAlquiler.toString() : "null")
        );
    }

    public Map<String, String> toMap() {
        Map<String, String> map = new HashMap<>();
        map.put("tipo", tipo.name());
        map.put("marca", marca);
        map.put("modelo", modelo);
        map.put("patente", patente);
        map.put("kilometros", String.valueOf(kilometros));
        map.put("cantidadDePuertas", String.valueOf(cantidadDePuertas));
        map.put("estadoVehiculo", estadoVehiculo.name());
        map.put("fechaAlquiler", (fechaAlquiler != null ? fechaAlquiler.toString() : ""));
        return map;
    }

    // --- Métodos Abstractos ---
    public abstract String mostrarDetalles();
    public abstract float calcularCostoAlquiler(int dias);
    public abstract String imprimirTicket(LocalDate fechaAlquiler); // Nombre corregido
    
    @Override
    public int compareTo(Vehiculo otro) {
        if (otro == null) return 1; 
        return this.patente.compareToIgnoreCase(otro.patente); 
    }
}


