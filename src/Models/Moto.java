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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;

public class Moto extends Vehiculo {

    private final float precioPorDia = 30.0f;
    
    public Moto(String marca, String modelo, String patente, float kilometros, EstadoVehiculo estadoVehiculo, LocalDate fechaAlquiler) {
        super(TiposDeVehiculo.MOTO, marca, modelo, patente, kilometros, 0, estadoVehiculo, fechaAlquiler);
    }

    public static Moto fromMap(Map<String, String> map) {
        return new Moto(
            map.get("marca"), map.get("modelo"), map.get("patente"), Float.parseFloat(map.get("kilometros")), 
            EstadoVehiculo.valueOf(map.get("estadoVehiculo")), 
            (map.get("fechaAlquiler") == null || map.get("fechaAlquiler").isEmpty()) ? null : LocalDate.parse(map.get("fechaAlquiler"))
        );
    }
    
    public static Moto fromCSV(String linea) {
        try {
            String[] parts = linea.split(",");
            String textoEstado = parts[6].toUpperCase().trim();
            
            EstadoVehiculo estadoLimpio = (textoEstado.contains("ALQUILADO")) ? EstadoVehiculo.ALQUILADO : 
                                         ( textoEstado.contains("EN_MANTENIMIENTO")) ? EstadoVehiculo.EN_MANTENIMIENTO : 
                                         EstadoVehiculo.DISPONIBLE;

            return new Moto(parts[1].trim(), parts[2].trim(), parts[3].trim(), 
                Float.parseFloat(parts[4].trim()), estadoLimpio, null);
        } catch (Exception e) {
            System.err.println("Error en Moto: " + e.getMessage());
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
        sb.append(String.format("%-25s %s%n", "Tipo de vehículo:", getTipo()));
        sb.append(String.format("%-25s %s %s%n", "Marca y Modelo:", getMarca(), getModelo()));
        sb.append(String.format("%-25s %s%n", "Patente:", getPatente()));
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
        sb.append("========== TICKET MOTO ==========\n"); 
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
}
