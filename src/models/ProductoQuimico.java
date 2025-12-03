package models;

import java.time.LocalDate;

/**
 * 
 * @author yoivi
 */
public class ProductoQuimico extends ProductoLimpieza {
    
    private String tipoAdvertencia;
    
    public ProductoQuimico(String nombreComercial, String concentracion, 
                          LocalDate fechaVencimiento, String tipoAdvertencia) {
        super("QUIMICO", nombreComercial, concentracion, fechaVencimiento);
        this.tipoAdvertencia = tipoAdvertencia;
    }
    
    public ProductoQuimico() {
        super();
        this.tipo = "QUIMICO";
    }
    
    public String getTipoAdvertencia() {
        return this.tipoAdvertencia;
    }
    
    public void setTipoAdvertencia(String tipoAdvertencia) {
        this.tipoAdvertencia = tipoAdvertencia;
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("QUIMICO | ");
        sb.append(super.toString());
        sb.append(" - Advertencia: ⚠️ ").append(this.tipoAdvertencia);
        return sb.toString();
    }
    
  
}