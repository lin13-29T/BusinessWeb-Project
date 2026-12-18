package com.businessweb.backend.controller;

import com.businessweb.backend.dto.NegocioResponse;
import com.businessweb.backend.service.NegocioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reportes")
@CrossOrigin(origins = "http://localhost:5173")
public class ReporteController {

    private final NegocioService negocioService;

    @Autowired
    public ReporteController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    // ========== REPORTES DE NEGOCIOS ==========

    /** Negocios de un tipo específico (ej: Restaurant, Cafetería) */
    @GetMapping("/negocios-por-tipo/{tipo}")
    public ResponseEntity<List<NegocioResponse>> porTipo(@PathVariable String tipo) {
        return ResponseEntity.ok(negocioService.porTipo(tipo));
    }

    /** Negocios en una ubicación (búsqueda parcial) */
    @GetMapping("/negocios-por-ubicacion")
    public ResponseEntity<List<NegocioResponse>> porUbicacion(@RequestParam("q") String ubicacion) {
        return ResponseEntity.ok(negocioService.porUbicacion(ubicacion));
    }

    /** Negocios por ubicación Y tipo (ambos filtros) */
    @GetMapping("/negocios-por-ubicacion-tipo")
    public ResponseEntity<List<NegocioResponse>> porUbicacionTipo(
            @RequestParam("ubicacion") String ubicacion,
            @RequestParam("tipo") String tipo) {
        return ResponseEntity.ok(negocioService.porUbicacionTipo(ubicacion, tipo));
    }

    /** Top N negocios mejor valorados (por estrellas) */
    @GetMapping("/negocios-mas-valorados")
    public ResponseEntity<List<Map<String, Object>>> masValorados(
            @RequestParam(value = "limite", defaultValue = "10") int limite) {
        return ResponseEntity.ok(negocioService.masValorados(limite));
    }

    /** Todos los negocios con su promedio de estrellas y total de reseñas */
    @GetMapping("/negocios-con-resennas")
    public ResponseEntity<List<Map<String, Object>>> conResennas() {
        return ResponseEntity.ok(negocioService.conResennas());
    }

    /** Negocios que ofrecen un servicio específico (ej: Delivery) */
    @GetMapping("/negocios-por-servicio/{idservicio}")
    public ResponseEntity<List<NegocioResponse>> porServicio(@PathVariable String idservicio) {
        return ResponseEntity.ok(negocioService.porServicio(idservicio));
    }
    
    // ========== REPORTES DE RESEÑAS ==========

/** Reseñas de un negocio específico, ordenadas por estrellas */
@GetMapping("/resennas-por-negocio/{idnegocio}")
public ResponseEntity<List<Map<String, Object>>> resennasPorNegocio(@PathVariable String idnegocio) {
    return ResponseEntity.ok(negocioService.resennasPorNegocio(idnegocio));
}

// ========== REPORTES DE PROMOCIONES ==========

/** Promociones activas entre dos fechas */
@GetMapping("/promociones-entre-fechas")
public ResponseEntity<List<Map<String, Object>>> promocionesEntreFechas(
        @RequestParam("inicio") String inicio,
        @RequestParam("fin") String fin) {
    return ResponseEntity.ok(negocioService.promocionesEntreFechas(inicio, fin));
}
}