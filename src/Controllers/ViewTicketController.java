/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controllers;

/**
 *
 * @author sergio
 */

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class ViewTicketController {

    @FXML private TextArea txtTicketContent;

    public void setTicketTexto(String texto) {
        txtTicketContent.setText(texto);
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) txtTicketContent.getScene().getWindow();
        stage.close();
    }
}