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
import Interfaces.ICambiarEstado;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class Auto extends Vehiculo implements ICambiarEstado {
    private final float precioPorDia = 50.0f;

    // --- CONSTRUCTOR OPTIMIZADO ---
    public Auto(String marca, String modelo, String patente, float kilometros, int cantidadDePuertas, EstadoVehiculo estadoVehiculo, LocalDate fechaAlquiler) {
        // Delegamos todo al constructor de Vehiculo. 
        // Como Vehiculo ya usa sus setters internamente, se dispararán tus validaciones allí.
        super(TiposDeVehiculo.AUTO, marca, modelo, patente, kilometros, cantidadDePuertas, estadoVehiculo, fechaAlquiler);
    }

    public static Auto fromMap(Map<String, String> map) {
        return new Auto(
            map.get("marca"), 
            map.get("modelo"), 
            map.get("patente"), 
            Float.parseFloat(map.get("kilometros")), 
            Integer.parseInt(map.get("cantidadDePuertas")), 
            EstadoVehiculo.valueOf(map.get("estadoVehiculo")), 
            (map.get("fechaAlquiler") == null || map.get("fechaAlquiler").isEmpty()) ? null : LocalDate.parse(map.get("fechaAlquiler"))
        );
    }

    public static Auto fromCSV(String linea) {
        try {
            String[] parts = linea.split(",");
            String textoEstado = parts[6].toUpperCase().trim();
            EstadoVehiculo estadoLimpio = (textoEstado.contains("ALQUILADO")) ? EstadoVehiculo.ALQUILADO : 
                                         (textoEstado.contains("REPARAC") || textoEstado.contains("MANTEN")) ? EstadoVehiculo.EN_MANTENIMIENTO : 
                                         EstadoVehiculo.DISPONIBLE;

            // Al llamar a "new Auto", invocamos el constructor de arriba que ya está corregido
            return new Auto(parts[1].trim(), parts[2].trim(), parts[3].trim(), 
                Float.parseFloat(parts[4].trim()), Integer.parseInt(parts[5].trim()), estadoLimpio, null);
        } catch (Exception e) {
            System.err.println("Error en línea Auto: " + e.getMessage());
            return null;
        }
    }

    @Override
    public float calcularCostoAlquiler(int dias) { 
        return dias * this.precioPorDia; 
    }

    @Override
    public String mostrarDetalles() {
        StringBuilder sb = new StringBuilder();
        // Usamos los getters heredados
        sb.append(String.format("%-25s %s%n", "Tipo de vehículo:", getTipo()));
        sb.append(String.format("%-25s %s %s%n", "Marca y Modelo:", getMarca(), getModelo()));
        sb.append(String.format("%-25s %s%n", "Patente:", getPatente()));
        sb.append(String.format("%-25s %d%n", "Cantidad de Puertas:", getCantidadDePuertas()));
        sb.append(String.format("%-25s %s%n", "Estado Actual:", getEstadoVehiculo()));
        return sb.toString();
    }

    @Override
    public String imprimirTicket(LocalDate fechaFin) {
        LocalDate fechaInicio = getFechaAlquiler() != null ? getFechaAlquiler() : LocalDate.now();
        int diasInt = (int) Math.abs(ChronoUnit.DAYS.between(fechaInicio, fechaFin));
        if (diasInt == 0) diasInt = 1; 
        float precioTotalAlquiler = this.calcularCostoAlquiler(diasInt);

        StringBuilder sb = new StringBuilder();
        sb.append("========== TICKET AUTO ==========\n");
        sb.append(String.format("%-25s %s%n", "Fecha de Inicio:", fechaInicio));
        sb.append(String.format("%-25s %s%n", "Fecha Devolución:", fechaFin)); 
        sb.append("---------------------------------\n");
        sb.append(this.mostrarDetalles());
        sb.append("---------------------------------\n");
        sb.append(String.format("%-25s %d días x %.2f%n", "Tarifa aplicada:", diasInt, precioPorDia));
        sb.append(String.format("%-25s $%.2f%n", "TOTAL A PAGAR:", precioTotalAlquiler));
        sb.append("=================================\n");
        return sb.toString();
    }
    
    @Override
    public void realizarMantenimiento() { setEstadoVehiculo(EstadoVehiculo.EN_MANTENIMIENTO); }

    @Override
    public void alquilarVehiculo() { setEstadoVehiculo(EstadoVehiculo.ALQUILADO); }

    @Override
    public void disponerVehiculo() { setEstadoVehiculo(EstadoVehiculo.DISPONIBLE); }
}





