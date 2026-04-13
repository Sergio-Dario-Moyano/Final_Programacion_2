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
//import static Enums.TiposDeVehiculo.AUTO;
//import static Enums.TiposDeVehiculo.CAMIONETA;
//import static Enums.TiposDeVehiculo.MOTO;
import Models.*;
import Gestor.AdministradorDeVehiculos;
//import Utilities.CsvUtilities;
//import Utilities.DatUtilities;
//import Utilities.JsonUtilities;
//import Utilities.TxtUtilities;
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
import javafx.scene.control.ComboBox;


public class MainViewController implements Initializable {

    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> txtVehiculo, txtMarca, txtModelo, txtPatente, txtEstado;
    @FXML private TableColumn<Vehiculo, Float> txtKilometrajeActual;
    @FXML private TableColumn<Vehiculo, Integer> txtCantidadDePuertas;
    @FXML private TextField txtBuscador;
    @FXML private ComboBox<String> comboFiltroTipo; // Usamos String para que sea fácil manejar el "TODOS"

    private AdministradorDeVehiculos administrador;
    private ObservableList<Vehiculo> masterData = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        administrador = new AdministradorDeVehiculos();
        configurarColumnas();
        // Cargamos las opciones en el ComboBox
        comboFiltroTipo.getItems().addAll("TODOS", "AUTO", "MOTO", "CAMIONETA");
        comboFiltroTipo.setValue("TODOS"); // Opción por defecto
        administrador.cargarCSV();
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

    @FXML 
    private void agregar() { abrirVentana(null, "ViewFormulario"); }

    @FXML 
    private void modificar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel != null) abrirVentana(sel, "ViewFormulario");
        else mostrarAlerta("Selección requerida", "Por favor, seleccione un vehículo para editar.");
    }

    
    @FXML 
    private void alquilar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        
        if (sel != null) {
            try {
                // 1. VALIDACIÓN CRÍTICA: ¿El vehículo está disponible?
                if (sel.getEstadoVehiculo() == EstadoVehiculo.ALQUILADO) {
                    throw new Exceptions.VehiculoAlquiladoException("Este vehículo ya se encuentra alquilado actualmente.");
                }
                if (sel.getEstadoVehiculo() == EstadoVehiculo.EN_MANTENIMIENTO) {
                    throw new Exceptions.VehiculoAlquiladoException("Este vehículo se encuentra en mantenimiento y no puede ser alquilado.");
                }

                // 2. Si pasa las validaciones, abrimos la ventana normal
                abrirVentana(sel, "ViewEstadoVehiculo");
                
            } catch (Exceptions.VehiculoAlquiladoException e) {
                // 3. Si atrapamos el error, mostramos la alerta y bloqueamos la acción
                mostrarAlerta("Operación Denegada", e.getMessage());
            }
        } else {
            mostrarAlerta("Selección requerida", "Seleccione un vehículo para procesar el alquiler.");
        }
    }
    

    @FXML 
    private void eliminar() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel != null) {
            
            // VALIDACIÓN: No borrar autos alquilados
            if (sel.getEstadoVehiculo() == EstadoVehiculo.ALQUILADO) {
                mostrarAlerta("Operación Denegada", "No se puede eliminar un vehículo que se encuentra alquilado actualmente.");
                return; // Cortamos la ejecución aquí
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
    private void cargarArchivos() {
        try { 
            administrador.cargarCSV(); 
            refrescarVista(); 
            mostrarAlerta("Éxito", "Los datos han sido recargados desde el archivo.");
        } catch (Exception e) { mostrarAlerta("Error", "No se pudo cargar el archivo: " + e.getMessage()); }
    }

    @FXML 
    private void guardarArchivos() { 
        if (administrador != null) {
            administrador.guardarCSV();
            mostrarAlerta("Guardado", "Se guardó la lista actual en el archivo CSV.");
        }
    }
    
    @FXML 
    private void exportarReporteTXT() { 
        try {
            // 1. Obtenemos exactamente los vehículos que se ven en la tabla ahora mismo
            List<Vehiculo> listaActualEnPantalla = tablaVehiculos.getItems();
            
            // 2. Generamos el nombre del reporte
            String nombreReporte = "Reporte_Flota_" + System.currentTimeMillis() + ".txt";
            
            // 3. Le pasamos AMBOS parámetros al administrador (¡Esto soluciona el error!)
            administrador.exportarReporteTXT(nombreReporte, listaActualEnPantalla);
            
            mostrarAlerta("Exportación", "Reporte generado con éxito. Revise la carpeta src/Files/");
        } catch (Exception e) { 
            mostrarAlerta("Error", "Error al exportar: " + e.getMessage()); 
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
    
    
    // Este método es el que LLAMA el ComboBox según el FXML
    @FXML
    private void filtrarPorTipo(ActionEvent event) {
        String seleccion = comboFiltroTipo.getValue();

        if (seleccion == null || seleccion.equals("TODOS")) {
            actualizarTabla(administrador.listarTodo());
//            administrador.cargarCSV();
        } else {
            // Convertimos el String seleccionado al Enum TiposDeVehiculo
            TiposDeVehiculo tipoEnum = TiposDeVehiculo.valueOf(seleccion);
            // Filtramos usando el método que ya tienes en el gestor
            actualizarTabla(administrador.buscarPorTipos(tipoEnum, EstadoVehiculo.TODOS));
        }
    }

    // Función auxiliar para refrescar la vista de la tabla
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
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo cargar el archivo TXT: " + e.getMessage());
        }
    }

    @FXML
    private void guardarDatosEnTXT() {
        try {
            administrador.guardarDatosEnTXT();
            mostrarAlerta("Guardado", "Se guardó la base de datos en formato TXT.");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo guardar el archivo TXT: " + e.getMessage());
        }
    }
    
    @FXML
    private void cargarDatosJSON() {
        try {
            administrador.cargarDatosDesdeJSON();
            refrescarVista();
            mostrarAlerta("Éxito", "Datos recuperados desde JSON.");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo cargar JSON: " + e.getMessage());
        }
    }

    @FXML
    private void guardarDatosJSON() {
        try {
            administrador.guardarDatosEnJSON();
            mostrarAlerta("Éxito", "Respaldo JSON creado correctamente.");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo guardar JSON.");
        }
    }

    @FXML
    private void cargarDatosDAT() {
        try {
            administrador.cargarDatosDesdeDAT();
            refrescarVista();
            mostrarAlerta("Éxito", "Datos recuperados desde archivo binario (.dat).");
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al cargar .dat: " + e.getMessage());
        }
    }

    @FXML
    private void guardarDatosDAT() {
        try {
            administrador.guardarDatosEnDAT();
            mostrarAlerta("Éxito", "Respaldo binario (.dat) creado correctamente.");
        } catch (Exception e) {
            mostrarAlerta("Error", "Error al guardar .dat.");
        }
    }
    
 
}
