package com.businessweb.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BusquedaResponse {
    private List<NegocioResponse> negocios;
    private List<PublicacionResponse> publicaciones;
    private List<PromocionResponse> promociones;
}