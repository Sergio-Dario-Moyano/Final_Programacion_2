/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controllers;

/**
 *
 * @author sergio
 */

//package Controllers;

import Enums.*;
import Models.*;
import Gestor.AdministradorDeVehiculos;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleFloatProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainViewController implements Initializable {

    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> txtVehiculo, txtMarca, txtModelo, txtPatente, txtEstado;
    @FXML private TableColumn<Vehiculo, Float> txtKilometrajeActual;
    @FXML private TableColumn<Vehiculo, Integer> txtCantidadDePuertas;
    @FXML private ComboBox<String> comboFiltroTipo; 

    private AdministradorDeVehiculos administrador;
    private ObservableList<Vehiculo> masterData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        administrador = new AdministradorDeVehiculos();
        configurarColumnas();
        comboFiltroTipo.getItems().addAll("TODOS", "AUTO", "MOTO", "CAMIONETA");
        comboFiltroTipo.setValue("TODOS"); 
        try {
            administrador.cargarCSV();
        } catch( Exceptions.PersistenciaException e ) {
            mostrarAlerta("Aviso de Inicio", "No se encontró un archivo CSV previo o hubo un error al leerlo. Se iniciará con una lista vacía.");
        }
        
        administrador.listarTodo();
        refrescarVista();
    }

    private void configurarColumnas() {
        txtVehiculo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo().name()));
        txtMarca.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMarca()));
        txtModelo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getModelo()));
        txtPatente.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getPatente()));
        txtKilometrajeActual.setCellValueFactory(cell -> new SimpleFloatProperty(cell.getValue().getKilometros()).asObject());
        txtCantidadDePuertas.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getCantidadDePuertas()).asObject());
        txtEstado.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEstadoVehiculo().name()));
    }

    @FXML private void agregar() { abrirVentana(null, "ViewFormulario"); }

    @FXML private void modificar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel != null) abrirVentana(sel, "ViewFormulario");
        else mostrarAlerta("Selección requerida", "Por favor, seleccione un vehículo para editar.");
    }
    
    
    @FXML 
    private void alquilar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        
        if (sel != null) {
            // Lógica directa y limpia, sin lanzar excepciones.
            if (sel.getEstadoVehiculo() == EstadoVehiculo.ALQUILADO || sel.getEstadoVehiculo() == EstadoVehiculo.EN_MANTENIMIENTO) {
                mostrarAlerta("Operación Denegada", "Este vehículo no se encuentra disponible para ser alquilado en este momento.");
            } else {
                abrirVentana(sel, "ViewEstadoVehiculo");
            }
        } else {
            mostrarAlerta("Selección requerida", "Seleccione un vehículo para procesar el alquiler.");
        }
    }
    

    @FXML private void eliminar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel != null) {
            if (sel.getEstadoVehiculo() == EstadoVehiculo.ALQUILADO) {
                mostrarAlerta("Operación Denegada", "No se puede eliminar un vehículo que se encuentra alquilado actualmente.");
                return;
            }
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION, "¿Está seguro de eliminar el vehículo con patente " + sel.getPatente() + "?", ButtonType.YES, ButtonType.NO);
            confirmacion.showAndWait();
            if (confirmacion.getResult() == ButtonType.YES) {
                if (administrador.eliminar(sel.getPatente())) refrescarVista();
                else mostrarAlerta("Error", "No se pudo eliminar el vehículo. Intente nuevamente.");
            }
        } else {
            mostrarAlerta("Selección requerida", "Por favor, seleccione un vehículo para eliminar.");
        }
    }
    
    @FXML 
    private void exportarReporteTXT() { 
        try {
            List<Vehiculo> listaActualEnPantalla = tablaVehiculos.getItems();
            String nombreReporte = "Reporte_Flota_" + System.currentTimeMillis() + ".txt";
            administrador.exportarReporteTXT(nombreReporte, listaActualEnPantalla);
            mostrarAlerta("Exportación", "Reporte generado con éxito. Revise la carpeta src/Files/");
        } catch (Exceptions.PersistenciaException e) { 
            mostrarAlerta("Error de Exportación", e.getMessage()); 
        }
    }

    private void abrirVentana(Vehiculo v, String name) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Views/" + name + ".fxml"));
            Parent root = loader.load();
            
            if (name.equals("ViewFormulario")) {
                ViewFormularioController ctrl = loader.getController();
                ctrl.setAdministrador(administrador);
                if (v != null) ctrl.setPatenteOriginal(v.getPatente());
                ctrl.setVehiculo(v);
            } else if (name.equals("ViewEstadoVehiculo")) {
                ViewEstadoVehiculoController ctrl = loader.getController();
                ctrl.setVehiculo(v);
            }

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            refrescarVista(); 
        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta("Error de Vista", "No se pudo abrir la ventana solicitada.");
        }
    }

    private void refrescarVista() {
        if (administrador != null) {
            masterData.setAll(administrador.listarTodo());
            tablaVehiculos.setItems(masterData);
            tablaVehiculos.refresh();
        }
    }

    private void mostrarAlerta(String titulo, String contenido) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
    
    
    
  
    
    @FXML private void filtrarPorTipo(ActionEvent event) {
        String seleccion = comboFiltroTipo.getValue();
        if (seleccion == null || seleccion.equals("TODOS")) {
            actualizarTabla(administrador.listarTodo());
        } else {
            TiposDeVehiculo tipoEnum = TiposDeVehiculo.valueOf(seleccion);
            actualizarTabla(administrador.buscarPorTipos(tipoEnum, EstadoVehiculo.TODOS));
        }
    }

    private void actualizarTabla(List<Vehiculo> lista) {
        ObservableList<Vehiculo> data = FXCollections.observableArrayList(lista);
        tablaVehiculos.setItems(data);
        tablaVehiculos.refresh();
    }

    
    @FXML
    private void cargarDatosDesdeTXT() {
        try {
            administrador.cargarDatosDesdeTXT();
            refrescarVista();
            mostrarAlerta("Éxito", "Los datos han sido recuperados desde el archivo TXT.");
        } catch (Exceptions.PersistenciaException e) {
            mostrarAlerta("Error de Archivo", e.getMessage());
        }
    }

    @FXML
    private void guardarDatosEnTXT() {
        try {
            administrador.guardarDatosEnTXT();
            mostrarAlerta("Guardado", "Se guardó la base de datos en formato TXT.");
        } catch (Exceptions.PersistenciaException e) {
            mostrarAlerta("Error de Archivo", e.getMessage());
        }
    }
    

    @FXML private void cargarDatosDAT() {
        try {
            administrador.cargarDatosDesdeDAT();
            refrescarVista();
            mostrarAlerta("Éxito", "Datos recuperados desde archivo binario (.dat).");
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al cargar .dat: " + e.getMessage());
        }
    }

    @FXML private void guardarDatosDAT() {
        try {
            administrador.guardarDatosEnDAT();
            mostrarAlerta("Éxito", "Respaldo binario (.dat) creado correctamente.");
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al guardar .dat.");
        }
    }
    
    
    
    //codigo para el csv
        
    
    @FXML
    private void cargarArchivos() {
        try {
            // 1. Intentamos la carga masiva desde el CSV
            administrador.cargarCSV();

            // 2. Actualizamos la tabla 
            refrescarVista();

            mostrarAlerta("Éxito", "Los datos han sido cargados correctamente desde el archivo CSV.");
        } catch (Exceptions.PersistenciaException e) {
            // Si CsvUtilities lanza un error, lo atrapamos aquí
            mostrarAlerta("Error de Carga", e.getMessage());
        }
    }

    @FXML
    private void guardarArchivos() {
        try {
            // Intentamos sobrescribir el archivo con la lista actual de memoria
            administrador.guardarCSV();

            mostrarAlerta("Guardado Exitoso", "Se han persistido todos los cambios en el archivo vehiculos.csv.");
        } catch (Exceptions.PersistenciaException e) {
            // Si el archivo está bloqueado o no existe la ruta, se muestra este error
            mostrarAlerta("Error de Guardado", e.getMessage());
        }
    }
    
    
    @FXML
    private void cargarDatosJSON() {
        try {
            administrador.cargarDatosJSON();
            refrescarVista();
            mostrarAlerta("Éxito", "Datos recuperados correctamente desde el respaldo JSON.");
        } catch (Exceptions.PersistenciaException e) {
            mostrarAlerta("Error al cargar JSON", e.getMessage());
        }
    }

    @FXML
    private void guardarDatosJSON() {
        try {
            administrador.guardarDatosJSON();
            mostrarAlerta("Respaldo Creado", "Se guardó la base de datos en formato JSON exitosamente.");
        } catch (Exceptions.PersistenciaException e) {
            mostrarAlerta("Error al guardar JSON", e.getMessage());
        }
    }
}
