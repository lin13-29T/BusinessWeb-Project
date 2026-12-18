package com.businessweb.backend.controller;

import com.businessweb.backend.dto.ResennaResponse;
import com.businessweb.backend.service.ResennaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.businessweb.backend.dto.ResennaRequest;

import java.util.List;

@RestController
@RequestMapping("/api/resennas")
@CrossOrigin(origins = "http://localhost:5173")
public class ResennaController {

    private final ResennaService service;

    @Autowired
    public ResennaController(ResennaService service) {
        this.service = service;
    }

    @GetMapping("/negocio/{idnegocio}")
    public ResponseEntity<List<ResennaResponse>> porNegocio(@PathVariable String idnegocio) {
        return ResponseEntity.ok(service.porNegocio(idnegocio));
    }
    
    @PostMapping
public ResponseEntity<?> crear(@RequestBody ResennaRequest req) {
    try {
        service.crear(req);
        return ResponseEntity.ok(java.util.Map.of(
            "exito", true,
            "mensaje", "Reseña creada exitosamente"
        ));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(java.util.Map.of(
            "exito", false,
            "mensaje", "Error: " + e.getMessage()
        ));
    }
}

@PutMapping("/{id}")
public ResponseEntity<?> modificar(@PathVariable String id,
                                    @RequestBody ResennaRequest req) {
    try {
        service.modificar(id, req);
        return ResponseEntity.ok(java.util.Map.of(
            "exito", true,
            "mensaje", "Reseña actualizada"
        ));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(java.util.Map.of(
            "exito", false,
            "mensaje", "Error: " + e.getMessage()
        ));
    }
}

@DeleteMapping("/{id}")
public ResponseEntity<?> eliminar(@PathVariable String id) {
    try {
        service.eliminar(id);
        return ResponseEntity.ok(java.util.Map.of(
            "exito", true,
            "mensaje", "Reseña eliminada"
        ));
    } catch (Exception e) {
        return ResponseEntity.badRequest().body(java.util.Map.of(
            "exito", false,
            "mensaje", "Error: " + e.getMessage()
        ));
    }
}
}