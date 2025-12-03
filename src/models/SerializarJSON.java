/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package models;

import java.util.List;

/**
 *
 * @author yoivi
 * @param <T>
 */

public interface SerializarJSON<T> {
    
    void guardar(List<T> lista, String rutaArchivo);
    List<T> cargar(String rutaArchivo, Class<T> clase);

}
