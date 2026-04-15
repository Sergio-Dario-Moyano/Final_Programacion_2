/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Exceptions;

/**
 *
 * @author sergi
 */
public class PersistenciaException extends Exception {
    // Constructor simple
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
    
    // Constructor que envuelve el error original (stack trace)
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
