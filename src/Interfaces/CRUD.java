/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Interfaces;

/**
 *
 * @author sergio
 */

import Enums.EstadoVehiculo;
import Enums.TiposDeVehiculo;
import Exceptions.PatenteRepetidaException;
import Models.Vehiculo;
import java.util.List;

public interface CRUD<T extends Vehiculo> {
    void agregar(T entidad) throws PatenteRepetidaException;
    boolean modificar(String patenteVieja, T vehiculoNuevo);
    boolean eliminar(String patente); 
    List<T> buscarPorTipos(TiposDeVehiculo tipoVehiculo, EstadoVehiculo estado);
    List<T> listarTodo();
}
