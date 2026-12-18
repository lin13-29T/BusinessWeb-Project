package com.businessweb.backend.controller;

import com.businessweb.backend.dto.ServicioNegocioRequest;
import com.businessweb.backend.dto.ServicioResponse;
import com.businessweb.backend.service.ServicioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/servicios")
@CrossOrigin(origins = "http://localhost:5173")
public class ServicioController {

    private final ServicioService service;

    @Autowired
    public ServicioController(ServicioService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ServicioResponse>> listarTodos() {
        return ResponseEntity.ok(service.listarTodos());
    }

    @GetMapping("/negocio/{idnegocio}")
    public ResponseEntity<List<ServicioResponse>> porNegocio(@PathVariable String idnegocio) {
        return ResponseEntity.ok(service.porNegocio(idnegocio));
    }

    @PostMapping("/negocio")
    public ResponseEntity<Map<String, Object>> agregar(
            @Valid @RequestBody ServicioNegocioRequest req) {
        service.agregar(req.getIdservicio(), req.getIdnegocio());
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Servicio asignado correctamente"));
    }

    @DeleteMapping("/negocio/{idnegocio}/{idservicio}")
    public ResponseEntity<Map<String, Object>> quitar(
            @PathVariable String idnegocio,
            @PathVariable String idservicio) {
        service.quitar(idservicio, idnegocio);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Servicio quitado correctamente"));
    }
}