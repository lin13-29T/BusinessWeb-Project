package com.businessweb.backend.controller;

import com.businessweb.backend.dto.NegocioRequest;
import com.businessweb.backend.dto.NegocioResponse;
import com.businessweb.backend.service.NegocioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/negocios")
@CrossOrigin(origins = "http://localhost:5173")
public class NegocioController {

    private final NegocioService negocioService;

    @Autowired
    public NegocioController(NegocioService negocioService) {
        this.negocioService = negocioService;
    }

    @GetMapping
    public ResponseEntity<List<NegocioResponse>> listarTodos() {
        return ResponseEntity.ok(negocioService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NegocioResponse> buscarPorId(@PathVariable String id) {
        NegocioResponse negocio = negocioService.buscarPorId(id);
        if (negocio == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(negocio);
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<NegocioResponse>> listarPorTipo(@PathVariable String tipo) {
        return ResponseEntity.ok(negocioService.listarPorTipo(tipo));
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<NegocioResponse>> buscar(@RequestParam("q") String texto) {
        return ResponseEntity.ok(negocioService.buscarPorNombre(texto));
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody NegocioRequest req) {
        negocioService.crear(req);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Negocio creado exitosamente"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> modificar(
            @PathVariable String id,
            @Valid @RequestBody NegocioRequest req) {
        negocioService.modificar(id, req);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Negocio actualizado"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable String id) {
        negocioService.eliminar(id);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Negocio eliminado"));
    }
}