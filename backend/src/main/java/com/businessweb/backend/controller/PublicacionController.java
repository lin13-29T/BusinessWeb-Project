package com.businessweb.backend.controller;

import com.businessweb.backend.dto.PublicacionRequest;
import com.businessweb.backend.dto.PublicacionResponse;
import com.businessweb.backend.service.PublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publicaciones")
@CrossOrigin(origins = "http://localhost:5173")
public class PublicacionController {

    private final PublicacionService service;

    @Autowired
    public PublicacionController(PublicacionService service) {
        this.service = service;
    }

    // ========== LECTURA ==========
    @GetMapping("/negocio/{idnegocio}")
    public ResponseEntity<List<PublicacionResponse>> porNegocio(@PathVariable String idnegocio) {
        return ResponseEntity.ok(service.porNegocio(idnegocio));
    }

    @GetMapping("/recientes")
    public ResponseEntity<List<PublicacionResponse>> recientes(
            @RequestParam(value = "limite", defaultValue = "20") int limite) {
        return ResponseEntity.ok(service.recientes(limite));
    }

    // ========== LIKE ==========
    @PostMapping("/{idpublicacion}/like")
    public ResponseEntity<?> darLike(@PathVariable String idpublicacion) {
        try {
            Integer nuevosLikes = service.darLike(idpublicacion);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "likes", nuevosLikes
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(java.util.Map.of(
                "exito", false,
                "mensaje", e.getMessage()
            ));
        }
    }

    // ========== CREAR ==========
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody PublicacionRequest req) {
        try {
            service.crear(req);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "mensaje", "Publicación creada exitosamente"
            ));
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            if (msg != null && msg.contains("ERROR:")) {
                msg = msg.substring(msg.indexOf("ERROR:") + 6).trim();
            }
            return ResponseEntity.badRequest().body(java.util.Map.of(
                "exito", false,
                "mensaje", msg
            ));
        }
    }

    // ========== MODIFICAR ==========
    @PutMapping("/{id}")
    public ResponseEntity<?> modificar(@PathVariable String id,
                                        @RequestBody PublicacionRequest req) {
        try {
            service.modificar(id, req);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "mensaje", "Publicación actualizada"
            ));
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            return ResponseEntity.badRequest().body(java.util.Map.of(
                "exito", false,
                "mensaje", msg
            ));
        }
    }

    // ========== ELIMINAR ==========
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        try {
            service.eliminar(id);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "mensaje", "Publicación eliminada"
            ));
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            return ResponseEntity.badRequest().body(java.util.Map.of(
                "exito", false,
                "mensaje", msg
            ));
        }
    }
}