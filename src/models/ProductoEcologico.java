package models;

import java.time.LocalDate;

/**

 * 
 * @author yoivi
 */

public class ProductoEcologico extends ProductoLimpieza {
    
    private String etiquetaEcologica; 
    
    public ProductoEcologico(String nombreComercial, String concentracion, 
                            LocalDate fechaVencimiento, String etiquetaEcologica) {
        super("ECOLOGICO", nombreComercial, concentracion, fechaVencimiento);
        this.etiquetaEcologica = etiquetaEcologica;
    }
    
    public ProductoEcologico() {
        super();
        this.tipo = "ECOLOGICO";
    }
    
    public String getEtiquetaEcologica() {
        return this.etiquetaEcologica;
    }
    
    public void setEtiquetaEcologica(String etiquetaEcologica) {
        this.etiquetaEcologica = etiquetaEcologica;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ECOLOGICO | ");
        sb.append(super.toString());
        sb.append(" - Etiqueta: ").append(this.etiquetaEcologica);
        return sb.toString();
    }
    
    
    public static ProductoEcologico fromCSV(String linea) {
        String[] p = linea.split(";");
        
        String nombreComercial = p[1];
        String concentracion = p[2];
        LocalDate fechaVencimiento = LocalDate.parse(p[3]);
        String etiquetaEcologica = p[4];
        
        return new ProductoEcologico(
                nombreComercial,
                concentracion,
                fechaVencimiento,
                etiquetaEcologica
        );
    }
}