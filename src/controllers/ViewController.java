package controllers;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import models.ProductoLimpieza;
import models.ProductoQuimico;
import models.ProductoEcologico;
import utils.UtilJSON;

/**
 * FXML Controller class
 *
 * @author yoivi
 */
public class ViewController implements Initializable {

    private static final String ARCHIVO_JSON = "productos_limpieza.json";
    
    @FXML
    private ListView<ProductoLimpieza> listviewProductos;
    
    @FXML
    private Button botonAgregar;
    
    @FXML
    private Button botonEliminar;
    
    @FXML
    private Button botonModificar;
    
    @FXML
    private Button btnProductosVencidos;
    
    private ArrayList<ProductoLimpieza> listaProductos;
    private UtilJSON<ProductoLimpieza> jsonUtils;
    
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.listaProductos = new ArrayList<>();
        this.jsonUtils = new UtilJSON<>();
        

        List<ProductoLimpieza> listaTemp = jsonUtils.cargar(ARCHIVO_JSON, ProductoLimpieza.class);
        
        if (listaTemp != null && !listaTemp.isEmpty()) {
            this.listaProductos = new ArrayList<>(listaTemp);
        }

        this.actualizarListView();
    }  
    
    @FXML
    private void agregar(ActionEvent a) {
        this.abrirFormulario(null);
    }
    
    private void abrirFormulario(ProductoLimpieza productoExistente) {
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/formulario.fxml"));
        Parent root = loader.load();
        
        Scene scene = new Scene(root, 550, 450);
        
        FormularioController controller = loader.getController();
        controller.setListaProductos(listaProductos);
        controller.setProducto(productoExistente);
        
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.setTitle(productoExistente == null ? "Agregar Producto" : "Modificar Producto");
        stage.initModality(Modality.APPLICATION_MODAL);
        
        stage.showAndWait();
        
        ProductoLimpieza resultado = controller.getProducto();
        if (resultado != null) {
            if (productoExistente == null) {
                if (!listaProductos.contains(resultado)) {
                    listaProductos.add(resultado);
                }
            } else {
                int index = listaProductos.indexOf(productoExistente);
                if (index != -1) {
                    listaProductos.set(index, resultado);
                }
            }
            
            jsonUtils.guardar(listaProductos, ARCHIVO_JSON);
            
            actualizarListView();
        }
        
    } catch (IOException e) {
        mostrarAlerta("Error", "Error al abrir formulario.");
    }
}
    
    private void actualizarListView() {
        this.listviewProductos.getItems().clear();
        this.listviewProductos.getItems().addAll(this.listaProductos);
    }
    
    @FXML
    private void modificar(ActionEvent a) {
        ProductoLimpieza seleccionado = this.listviewProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            this.abrirFormulario(seleccionado);
        } else {
            mostrarAlerta("Selección requerida", "Por favor, seleccione un producto para modificar.");
        }
    }
    
    @FXML
    private void eliminar(ActionEvent a) {
        ProductoLimpieza seleccionado = this.listviewProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Optional<ButtonType> resultado = mostrarConfirmacion(
                "Eliminar Producto", 
                "¿Está seguro de eliminar el producto: " + seleccionado.getNombreComercial() + "?"
            );
            
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                this.listaProductos.remove(seleccionado);
                
                // Guardar cambios SOLO en JSON
                this.jsonUtils.guardar(this.listaProductos, ARCHIVO_JSON);
                
                this.actualizarListView();
            }
        } else {
            mostrarAlerta("Selección requerida", "Por favor, seleccione un producto para eliminar.");
        }
    }
    
    @FXML
private void mostrarProductosVencidos() {
    // CAMBIO: Ahora busca productos que vencen en los próximos 60 días
    LocalDate hoy = LocalDate.now();
    LocalDate limite = hoy.plusDays(60);
    
    List<ProductoLimpieza> productosProximos = listaProductos.stream()
            .filter(p -> {
                LocalDate fecha = p.getFechaVencimiento();
                // NO está vencido (fecha >= hoy) Y vence dentro de 60 días (fecha <= hoy+60)
                return !fecha.isBefore(hoy) && !fecha.isAfter(limite);
            })
            .sorted(Comparator.comparing(ProductoLimpieza::getFechaVencimiento))
            .toList();

    if (productosProximos.isEmpty()) {
        mostrarAlerta("Sin productos próximos a vencer", 
            "No hay productos que venzan en los próximos 60 días.");
        
        // Eliminar archivo anterior si no hay productos
        File archivoProximos = new File("productos_proximos_vencer.json");
        if (archivoProximos.exists()) {
            archivoProximos.delete();
        }
        
        return;
    }

    // GUARDAR en archivo JSON
    try {
        UtilJSON<ProductoLimpieza> jsonUtils = new UtilJSON<>();
        jsonUtils.guardar(productosProximos, "productos_proximos_vencer.json");
        
        System.out.println("Productos próximos a vencer guardados en 'productos_proximos_vencer.json'");
        
    } catch (Exception e) {
        System.out.println("Error guardando productos próximos a vencer: " + e.getMessage());
    }

    // Mostrar mensaje informativo
    mostrarAlerta("Productos Próximos a Vencer", 
        "Se encontraron " + productosProximos.size() + " productos que vencen en los próximos 60 días.\n" +
        "Se guardaron en 'productos_proximos_vencer.json'");

    // Mostrar en ventana
    try {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/productosvencidos.fxml"));
        Parent root = loader.load();

        ProductosvencidosController controller = loader.getController();
        controller.setProductos(productosProximos);

        Stage stage = new Stage();
        stage.setTitle("Productos Próximos a Vencer (60 días) - " + productosProximos.size() + " productos");
        stage.setScene(new Scene(root));
        stage.show();

    } catch (IOException e) {
        mostrarAlerta("Error", "No se pudo abrir la ventana de productos próximos a vencer.");
    }
}
    
    @FXML
    private void mostrarProductosPorTipo() {
        // Contar productos por tipo
        long quimicos = listaProductos.stream()
                .filter(p -> p instanceof ProductoQuimico)
                .count();
        
        long ecologicos = listaProductos.stream()
                .filter(p -> p instanceof ProductoEcologico)
                .count();
        
        String mensaje = String.format(
            "Productos Químicos: %d\nProductos Ecológicos: %d\nTotal: %d",
            quimicos, ecologicos, listaProductos.size()
        );
        
        mostrarAlerta("Estadísticas por Tipo", mensaje);
    }
    
    @FXML
    private void exportarReporteJSON() {
        try {
            // Crear nombre con timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String nombreArchivo = "productos_backup_" + timestamp + ".json";
            
            // Guardar copia de seguridad
            UtilJSON<ProductoLimpieza> jsonBackup = new UtilJSON<>();
            jsonBackup.guardar(listaProductos, nombreArchivo);
            
            mostrarAlerta("Exportación Exitosa", 
                "Se exportaron " + listaProductos.size() + " productos a:\n" +
                nombreArchivo);
            
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo exportar el reporte: " + e.getMessage());
        }
    }
    
    @FXML
    private void exportarVencidosJSON() {
        List<ProductoLimpieza> productosVencidos = listaProductos.stream()
                .filter(ProductoLimpieza::estaVencido)
                .toList();

        if (productosVencidos.isEmpty()) {
            mostrarAlerta("Sin productos vencidos", "No hay productos vencidos para exportar.");
            return;
        }

        try {
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String nombreArchivo = "productos_vencidos_" + timestamp + ".json";
            
            UtilJSON<ProductoLimpieza> jsonUtils = new UtilJSON<>();
            jsonUtils.guardar(productosVencidos, nombreArchivo);
            
            mostrarAlerta("Productos Vencidos Exportados", 
                "Se exportaron " + productosVencidos.size() + " productos vencidos a:\n" +
                nombreArchivo);
            
        } catch (Exception e) {
            mostrarAlerta("Error de Exportación", "No se pudo exportar: " + e.getMessage());
        }
    }
    
    private Optional<ButtonType> mostrarConfirmacion(String titulo, String mensaje) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.CONFIRMATION
        );
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        return alert.showAndWait();
    }
    
    private void mostrarAlerta(String titulo, String mensaje) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
            javafx.scene.control.Alert.AlertType.INFORMATION
        );
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}