/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Controllers;

/**
 *
 * @author sergio
 */

import Enums.*;
import Gestor.AdministradorDeVehiculos;
import Models.*;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.Initializable;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.TextFormatter;

public class ViewFormularioController implements Initializable {

    @FXML private Button btnGuardar, btnCancelar;
    @FXML private ComboBox<TiposDeVehiculo> comboTipoVehiculo;
    @FXML private ComboBox<EstadoVehiculo> comboEstado;
    @FXML private TextField txtFormMarca, txtFormModelo, txtFormPatente, txtFormKilometraje, txtFormPuertas;

    private AdministradorDeVehiculos administrador;
    private String patenteOriginal = null;
    private Vehiculo v;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        comboTipoVehiculo.getItems().addAll(TiposDeVehiculo.AUTO, TiposDeVehiculo.CAMIONETA, TiposDeVehiculo.MOTO);
        comboEstado.setItems(FXCollections.observableArrayList(EstadoVehiculo.values()));
        
        // --- NUEVA LÓGICA: Listener para bloquear "Puertas" si es Moto ---
        comboTipoVehiculo.valueProperty().addListener((observable, oldValue, newValue) -> {
            // Solo aplicamos este cambio dinámico si estamos agregando un vehículo NUEVO
            if (newValue != null && patenteOriginal == null) {
                if (newValue == TiposDeVehiculo.MOTO) {
                    txtFormPuertas.setText("0");
                    txtFormPuertas.setDisable(true);
                } else {
                    txtFormPuertas.clear();
                    txtFormPuertas.setDisable(false);
                }
            }
            
            // ---> AQUÍ ESTÁ EL NUEVO CÓDIGO (FORMATEADOR DE MAYÚSCULAS) <---
            txtFormPatente.setTextFormatter(new TextFormatter<>((change) -> {
                change.setText(change.getText().toUpperCase());
                return change;
            }));
        });
        
        comboTipoVehiculo.setValue(TiposDeVehiculo.AUTO);
        comboEstado.setValue(EstadoVehiculo.DISPONIBLE);
    }

    public void setAdministrador(AdministradorDeVehiculos administrador) { this.administrador = administrador; }
    public void setPatenteOriginal(String patente) { this.patenteOriginal = patente; }
    public Vehiculo getVehiculo() { return this.v; }

    public void setVehiculo(Vehiculo v) {
        this.v = v;
        if (v != null) {
            // CARGA DE DATOS PARA EDICIÓN
            comboTipoVehiculo.setValue(v.getTipo());
            txtFormMarca.setText(v.getMarca());
            txtFormModelo.setText(v.getModelo());
            txtFormPatente.setText(v.getPatente());
            txtFormKilometraje.setText(String.valueOf(v.getKilometros()));
            txtFormPuertas.setText(String.valueOf(v.getCantidadDePuertas()));
            comboEstado.setValue(v.getEstadoVehiculo());

            // BLOQUEO ESTRICTO (Para modificaciones)
            comboTipoVehiculo.setDisable(true); 
            txtFormMarca.setDisable(true);      
            txtFormModelo.setDisable(true);     
            txtFormPatente.setDisable(true);    
            txtFormPuertas.setDisable(true); // Las puertas SIEMPRE se bloquean al editar, sea el vehículo que sea.
            
            txtFormKilometraje.setDisable(false);
            txtFormKilometraje.requestFocus(); 
            comboEstado.setDisable(false); 
        } else {
            limpiarCampos();
            habilitarCampos(true);
            // Si es nuevo, el combobox volverá a lanzar el evento y ajustará las puertas automáticamente
        }
    }
  
    @FXML
    void aceptar(ActionEvent event) {
        try {
            String patenteActual = txtFormPatente.getText().trim().toUpperCase();
            float nuevoKm = Float.parseFloat(txtFormKilometraje.getText().trim());
            
            if (patenteOriginal != null) {
                // MODO EDICIÓN
                v.setKilometros(nuevoKm);
                v.setEstadoVehiculo(comboEstado.getValue()); 
                if (administrador.modificar(patenteOriginal, v)) cerrar();
                else mostrarAlerta("Error crítico al intentar actualizar el vehículo.");
            } else {
                // MODO NUEVO
                TiposDeVehiculo tipo = comboTipoVehiculo.getValue();
                String marca = txtFormMarca.getText().trim();
                String modelo = txtFormModelo.getText().trim();
                
                // Si es moto forzamos el 0, sino leemos la caja de texto
                int puertas = (tipo == TiposDeVehiculo.MOTO) ? 0 : Integer.parseInt(txtFormPuertas.getText().trim());

                Vehiculo nuevo;
                if (tipo == TiposDeVehiculo.AUTO) nuevo = new Auto(marca, modelo, patenteActual, nuevoKm, puertas, EstadoVehiculo.DISPONIBLE, null);
                else if (tipo == TiposDeVehiculo.CAMIONETA) nuevo = new Camioneta(marca, modelo, patenteActual, nuevoKm, puertas, EstadoVehiculo.DISPONIBLE, null);
                else nuevo = new Moto(marca, modelo, patenteActual, nuevoKm, EstadoVehiculo.DISPONIBLE, null);

                try {
                    administrador.agregar(nuevo);
                    this.v = nuevo;
                    cerrar();
                } catch (Exceptions.PatenteRepetidaException ex) {
                    mostrarAlerta(ex.getMessage());
                }
            }
        } catch (NumberFormatException e) {
            mostrarAlerta("Error: Verifique que el kilometraje y las puertas sean números válidos.");
        } catch (Exception e) {
            e.printStackTrace(); 
            mostrarAlerta("Error inesperado: " + e.getMessage());
        }
    }

    @FXML void cancelar(ActionEvent event) { cerrar(); }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR); 
        alerta.setContentText(mensaje); 
        alerta.showAndWait();
    }

    private void cerrar() {
        Stage stage = (Stage)btnCancelar.getScene().getWindow();
        stage.close();
    }
    
    private void habilitarCampos(boolean estado) {
        comboTipoVehiculo.setDisable(!estado);
        txtFormMarca.setDisable(!estado);
        txtFormModelo.setDisable(!estado);
        txtFormPatente.setDisable(!estado);
        txtFormPuertas.setDisable(!estado);
        txtFormKilometraje.setDisable(!estado);
    }
    
    private void limpiarCampos() {
        txtFormMarca.clear();
        txtFormModelo.clear();
        txtFormPatente.clear();
        txtFormKilometraje.clear();
        txtFormPuertas.clear();
        comboTipoVehiculo.getSelectionModel().clearSelection();
    }
}











