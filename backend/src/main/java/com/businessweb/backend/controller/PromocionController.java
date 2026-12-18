package com.businessweb.backend.controller;

import com.businessweb.backend.dto.PromocionRequest;
import com.businessweb.backend.dto.PromocionResponse;
import com.businessweb.backend.service.PromocionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/promociones")
@CrossOrigin(origins = "http://localhost:5173")
public class PromocionController {

    private final PromocionService service;

    @Autowired
    public PromocionController(PromocionService service) {
        this.service = service;
    }

    // GET /api/promociones  → SOLO VIGENTES (para PromocionesView global)
@GetMapping
public ResponseEntity<List<PromocionResponse>> listarTodas() {
    return ResponseEntity.ok(service.listarVigentes());  // ⬅️ cambia esto
}

    @GetMapping("/negocio/{idnegocio}")
    public ResponseEntity<List<PromocionResponse>> porNegocio(@PathVariable String idnegocio) {
        return ResponseEntity.ok(service.porNegocio(idnegocio));
    }

    @PostMapping
    public ResponseEntity<?> crear(@RequestBody PromocionRequest req) {
        try {
            service.crear(req);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "mensaje", "Promoción creada"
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

    @PutMapping("/{id}")
    public ResponseEntity<?> modificar(@PathVariable String id,
                                        @RequestBody PromocionRequest req) {
        try {
            service.modificar(id, req);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "mensaje", "Promoción actualizada"
            ));
        } catch (Exception e) {
            String msg = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            return ResponseEntity.badRequest().body(java.util.Map.of(
                "exito", false,
                "mensaje", msg
            ));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(@PathVariable String id) {
        try {
            service.eliminar(id);
            return ResponseEntity.ok(java.util.Map.of(
                "exito", true,
                "mensaje", "Promoción eliminada"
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