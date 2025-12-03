/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package controllers;

import exceptions.DatosFaltantes;
import exceptions.ProductoYaRepetido;
import exceptions.ErrorDeRango;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Stage;
import models.ProductoQuimico;
import models.ProductoEcologico;
import models.ProductoLimpieza;

/**
 * FXML Controller class
 *
 * @author yoivi
 */

public class FormularioController implements Initializable {

    /**
     * Initializes the controller class.
     */
    
    @FXML
    private Button btnConfirmar;
    
    @FXML
    private Button btnCancelar;
    
    @FXML
    private TextField txfNombreComercial;
    
    @FXML
    private TextField txfConcentracion;
    
    @FXML
    private TextField txfFechaVencimiento;
    
    @FXML
    private RadioButton rbQuimico;

    @FXML
    private RadioButton rbEcologico;

    @FXML
    private TextField txtDatoEspecifico;
    
    @FXML
    private ToggleGroup grupoProducto;
    
    @FXML
    private void actualizarLabel() {
        if (rbQuimico.isSelected()) {
            this.lblActividad.setText("Cantidad de Tareas: ");
        } else if (rbEcologico.isSelected()) {
           this.lblActividad.setText("Capacidad de Carga Maxima (kg): ");
        }
}
    
    @FXML
    private Label lblActividad;

    
    private ProductoLimpieza producto;
    
    private boolean confirmado;
    
    private List<ProductoLimpieza> listaProductos;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        this.grupoProducto.selectToggle(this.rbQuimico); 
        this.actualizarLabel();

    }    
    
    
    public ProductoLimpieza getProducto(){
        
        return this.confirmado? this.producto : null;
    }
    

    
    public void setProducto(ProductoLimpieza p){
        this.producto = p;
        String datoEspecifico = null;
        if(p !=null){
            
            this.txfNombreComercial.setText(String.valueOf(p.getNombreComercial()));
            this.txfConcentracion.setText(String.valueOf(p.getConcentracion()));
            this.txfFechaVencimiento.setText(String.valueOf(p.getFechaVencimiento()));
            this.txfFechaVencimiento.setDisable(true);
            
            switch (p) {
                case ProductoQuimico q -> {
                    datoEspecifico = String.valueOf(q.getTipoAdvertencia());
                    
                    this.grupoProducto.selectToggle(this.rbQuimico);
                    
                }
                case ProductoEcologico e -> {
                    datoEspecifico = String.valueOf(e.getEtiquetaEcologica()); 
                    
                    this.grupoProducto.selectToggle(this.rbEcologico);
                }
                default -> {
                }
            }
            this.rbQuimico.setDisable(true);
            this.rbEcologico.setDisable(true);
            this.txtDatoEspecifico.setText(String.valueOf(datoEspecifico));
        }
    }
    
    
    @FXML
    private void confirmar() throws DatosFaltantes, ProductoYaRepetido, ErrorDeRango {
    try {
        if (this.validadCamposVacios()) {
            throw new DatosFaltantes("Campos Incompletos.");
        }
        
        String nombreComercial = this.txfNombreComercial.getText();
        String concentracion = this.txfConcentracion.getText();
        LocalDate fechaVencimiento = LocalDate.parse(this.txfFechaVencimiento.getText());
        
        String datoEspecifico = txtDatoEspecifico.getText();

        ProductoLimpieza productoProcesado = null;
        
        if (this.producto == null) {
            // CREAR NUEVO PRODUCTO
            if (rbQuimico.isSelected()) {
                String tipoAdvertencia = datoEspecifico;
                productoProcesado = new ProductoQuimico(
                    nombreComercial, 
                    concentracion, 
                    fechaVencimiento, 
                    tipoAdvertencia
                );
                
            } else if (rbEcologico.isSelected()) {
                String etiquetaEcologica = datoEspecifico;
                productoProcesado = new ProductoEcologico(
                    nombreComercial, 
                    concentracion, 
                    fechaVencimiento, 
                    etiquetaEcologica
                );
            }
            
            if (this.estaAgregado(productoProcesado)) {
                throw new ProductoYaRepetido("Este producto ya se encuentra en el sistema");
            }
            
            this.producto = productoProcesado;
            
        } else {

            this.producto.setNombreComercial(nombreComercial);
            this.producto.setConcentracion(concentracion);
            this.producto.setFechaVencimiento(fechaVencimiento);
            
            switch (this.producto) {
                case ProductoQuimico productoQuimico -> productoQuimico.setTipoAdvertencia(datoEspecifico);
                case ProductoEcologico productoEcologico -> productoEcologico.setEtiquetaEcologica(datoEspecifico);
                default -> {
                }
            }
            
            productoProcesado = this.producto;
            
            for (ProductoLimpieza p : this.listaProductos) {
                if (p != this.producto && p.equals(productoProcesado)) {
                    throw new ProductoYaRepetido("Ya existe otro producto con los mismos datos en el sistema");
                }
            }
        }
                
        confirmado = true;
        this.cerrarVentana();
        
    } catch (DateTimeParseException e) {
        mostrarAlerta("Error de fecha", "Formato de fecha incorrecto. Use YYYY-MM-DD");
    } catch (DatosFaltantes e) {
        mostrarAlerta("Campos incompletos", e.getMessage());
    } catch (ProductoYaRepetido e) {
        mostrarAlerta("Producto duplicado", e.getMessage());
    } catch (Exception e) {
        mostrarAlerta("Error inesperado", e.getMessage());
    }
}
    
    @FXML
    private void cancelar(){
        this.cerrarVentana();
    }
    
    
    private void cerrarVentana(){
        
        Stage stage = (Stage)btnCancelar.getScene().getWindow();
        
        stage.close();
    }
    
    
    private void mostrarAlerta(String titulo, String mensaje) {
    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
    alert.setTitle(titulo);
    alert.setHeaderText(null);
    alert.setContentText(mensaje);
    alert.showAndWait();
}
    
    private void cargarDatosComunes (ProductoLimpieza producto, String nombreComercial, 
                                String concentracion, LocalDate fechaVencimiento) {
    producto.setNombreComercial(nombreComercial);
    producto.setConcentracion(concentracion);
    producto.setFechaVencimiento(fechaVencimiento);
}
    
    private boolean estaAgregado(ProductoLimpieza productoNuevo) {
    if (this.listaProductos == null) return false;
    
    if (this.producto != null) {
        for (ProductoLimpieza p : this.listaProductos) {
            if (p != this.producto && p.equals(productoNuevo)) {
                return true;
            }
        }
        return false;
    } else {
        for (ProductoLimpieza p : this.listaProductos) {
            if (p.equals(productoNuevo)) {
                return true;
            }
        }
        return false;
    }
}
    
    public void setListaProductos(List<ProductoLimpieza> listaProductos) {
    this.listaProductos = listaProductos;
}
    
    private boolean validarRango(){
    try {
        String concentracionText = this.txfConcentracion.getText().replace("%", "");
        double valor = Double.parseDouble(concentracionText);
        return valor < 0 || valor > 100;
        
    } catch (NumberFormatException e) {
        return false; 
    }
}
    
private boolean validadCamposVacios(){
    return this.txfNombreComercial.getText().trim().isEmpty() || 
           this.txfFechaVencimiento.getText().trim().isEmpty() || 
           this.txfConcentracion.getText().trim().isEmpty() ||
           this.txtDatoEspecifico.getText().trim().isEmpty();
}
    

private boolean validarFechaVencimiento(){
    try {
        LocalDate fecha = LocalDate.parse(this.txfFechaVencimiento.getText());

        return fecha.isBefore(LocalDate.now());
    } catch (Exception e) {
        return true; 
    }
}
}      
    

