package models;

import java.time.LocalDate;
import java.util.Objects;

/**
 * 
 * @author yoivi
 */

public abstract class ProductoLimpieza {
    
    protected String tipo;
    protected String nombreComercial;
    protected String concentracion;
    protected LocalDate fechaVencimiento;
    
    public ProductoLimpieza(String tipo, String nombreComercial, String concentracion, LocalDate fechaVencimiento) {
        this.tipo = tipo;
        this.nombreComercial = nombreComercial;
        this.concentracion = concentracion;
        this.fechaVencimiento = fechaVencimiento;
    }
    
    public ProductoLimpieza() {
    }
    
    public String getTipo() {
        return this.tipo;
    }
    
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
    
    public String getNombreComercial() {
        return this.nombreComercial;
    }
    
    public void setNombreComercial(String nombreComercial) {
        this.nombreComercial = nombreComercial;
    }
    
    public String getConcentracion() {
        return this.concentracion;
    }
    
    public void setConcentracion(String concentracion) {
        this.concentracion = concentracion;
    }
    
    public LocalDate getFechaVencimiento() {
        return this.fechaVencimiento;
    }
    
    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }
    
   
    public boolean estaVencido() {
        return this.fechaVencimiento.isBefore(LocalDate.now());
    }
    
    
    public long diasHastaVencimiento() {
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), this.fechaVencimiento);
    }
    
    @Override
    public int hashCode() {
    int hash = 7;
    hash = 83 * hash + Objects.hashCode(this.tipo);
    hash = 83 * hash + Objects.hashCode(this.nombreComercial);
    hash = 83 * hash + Objects.hashCode(this.concentracion);
    return hash;
}
    
    @Override
    public boolean equals(Object obj) {
    if (this == obj) {
        return true;
    }
    if (obj == null) {
        return false;
    }

    if (getClass() != obj.getClass()) {
        return false;
    }
    final ProductoLimpieza other = (ProductoLimpieza) obj;
    if (!Objects.equals(this.tipo, other.tipo)) {
        return false;
    }
    if (!Objects.equals(this.nombreComercial, other.nombreComercial)) {
        return false;
    }
    return Objects.equals(this.concentracion, other.concentracion);
}
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(this.tipo);
        sb.append(" - ").append(this.nombreComercial);
        sb.append(" (").append(this.concentracion).append(")");
        sb.append(" - Vence: ").append(this.fechaVencimiento);
        if (estaVencido()) {
            sb.append(" [VENCIDO]");
        }
        return sb.toString();
    }
    
}