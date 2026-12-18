package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoResponse {
    private String idproducto;
    private String nombre;
    private String idnegocio;
    private String foto;
    private String descripcion;
    private Double precio;
    private String estado;
}