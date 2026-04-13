/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controllers;

/**
 *
 * @author sergio
 */

import Models.Vehiculo;
import Enums.EstadoVehiculo;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ViewEstadoVehiculoController implements Initializable {

    @FXML private Label lblVehiculo, lblPatente, lblPrecioPorDia, lblFechaEmision, lblDiasTotales, lblTotalPagar; 
    @FXML private DatePicker dpEntrega, dpDevolucion;
    @FXML private Button btnConfirmar, btnCancelar;

    private Vehiculo v;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        lblFechaEmision.setText("Fecha: " + LocalDate.now());
        dpEntrega.setValue(LocalDate.now());
        dpDevolucion.setValue(LocalDate.now().plusDays(1));
        
        dpEntrega.valueProperty().addListener((ov, oldV, newV) -> calcularTotales());
        dpDevolucion.valueProperty().addListener((ov, oldV, newV) -> calcularTotales());
    }

    public void setVehiculo(Vehiculo v) {
        this.v = v;
        if (v != null) {
            lblVehiculo.setText("Vehículo: " + v.getMarca() + " " + v.getModelo());
            lblPatente.setText("Patente: " + v.getPatente());
            float precio = v.calcularCostoAlquiler(1);
            lblPrecioPorDia.setText("Precio por día: $" + precio);
            calcularTotales();
        }
    }

    private void calcularTotales() {
        if (v != null && dpEntrega.getValue() != null && dpDevolucion.getValue() != null) {
            LocalDate inicio = dpEntrega.getValue();
            LocalDate fin = dpDevolucion.getValue();
            long dias = ChronoUnit.DAYS.between(inicio, fin);

            if (dias > 0) {
                float total = v.calcularCostoAlquiler((int) dias);
                lblDiasTotales.setText("Días totales: " + dias);
                lblTotalPagar.setText(String.format("TOTAL A PAGAR: $%.2f", total));
                btnConfirmar.setDisable(false); 
            } else {
                lblDiasTotales.setText("Días totales: 0");
                lblTotalPagar.setText("TOTAL A PAGAR: $0.00");
                btnConfirmar.setDisable(true); 
            }
        }
    }

    public Vehiculo getVehiculo() { return v; }

    @FXML 
    void cancelar(ActionEvent event) { cerrar(); }

    private void cerrar() {
        Stage stage = (Stage) btnConfirmar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR); 
        alerta.setContentText(mensaje); 
        alerta.showAndWait();
    }
    
    @FXML
    private void confirmarAlquiler(ActionEvent event) {
        if (v != null && dpEntrega.getValue() != null && dpDevolucion.getValue() != null) {
            v.setEstadoVehiculo(EstadoVehiculo.ALQUILADO);
            v.setFechaAlquiler(dpEntrega.getValue());

            LocalDate fechaFin = dpDevolucion.getValue(); 
            String contenidoTicket = v.imprimirTicket(fechaFin);

            mostrarVentanaTicket(contenidoTicket);
            cerrar();
        } else {
            mostrarAlerta("Por favor, seleccione las fechas de entrega y devolución.");
        }
    }

    private void mostrarVentanaTicket(String texto) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/viewTicket.fxml"));
            Parent root = loader.load();

            ViewTicketController controller = loader.getController();
            controller.setTicketTexto(texto);

            Stage ticketStage = new Stage();
            ticketStage.setTitle("Ticket de Operación");
            ticketStage.initModality(Modality.APPLICATION_MODAL);
            ticketStage.setScene(new Scene(root));
            ticketStage.showAndWait();

        } catch (Exception e) {
            System.err.println("Error al abrir el ticket: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
