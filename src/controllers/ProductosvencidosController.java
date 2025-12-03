package controllers;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ListView;
import models.ProductoLimpieza;

public class ProductosvencidosController implements Initializable {
    
    @FXML
    private ListView<ProductoLimpieza> listViewVencidos;
    
    @FXML
    private void cerrarVentana() {
    if (listViewVencidos != null && listViewVencidos.getScene() != null) {
        javafx.stage.Stage stage = (javafx.stage.Stage) listViewVencidos.getScene().getWindow();
        stage.close();
    }
}
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {

    }
    
    public void setProductos(List<ProductoLimpieza> productos) {
        if (productos != null && listViewVencidos != null) {
            listViewVencidos.getItems().clear();
            listViewVencidos.getItems().addAll(productos);
        }
    }
    
    
}