package models;

import exceptions.RestauracionObjetoException;
import java.time.LocalDate;
import java.util.Map;

/**
 *
 * @author yoivi
 */

public interface RestauracionObjeto {
    
    static ProductoLimpieza reconstruirProducto(Map<String, Object> d) throws RestauracionObjetoException {
        String tipo = (String) d.get("tipo");
        String nombreComercial = (String) d.get("nombreComercial");
        String concentracion = (String) d.get("concentracion");
        String fechaVencimientoStr = (String) d.get("fechaVencimiento");
        LocalDate fechaVencimiento = LocalDate.parse(fechaVencimientoStr);
        
        switch (tipo) {
            
            case "QUIMICO" -> {
                String tipoAdvertencia = (String) d.get("tipoAdvertencia");
                return new ProductoQuimico(nombreComercial, concentracion, fechaVencimiento, tipoAdvertencia);
            }
            case "ECOLOGICO" -> {
                String etiquetaEcologica = (String) d.get("etiquetaEcologica");
                return new ProductoEcologico(nombreComercial, concentracion, fechaVencimiento, etiquetaEcologica);
            }
            default -> throw new RestauracionObjetoException("Tipo de producto desconocido: " + tipo);
        }
    }
}