package com.businessweb.backend.controller;

import com.businessweb.backend.dto.ProductoRequest;
import com.businessweb.backend.dto.ProductoResponse;
import com.businessweb.backend.service.ProductoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductoController {

    private final ProductoService service;

    @Autowired
    public ProductoController(ProductoService service) {
        this.service = service;
    }

    @GetMapping("/negocio/{idnegocio}")
    public ResponseEntity<List<ProductoResponse>> porNegocio(@PathVariable String idnegocio) {
        return ResponseEntity.ok(service.porNegocio(idnegocio));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> buscarPorId(@PathVariable String id) {
        ProductoResponse prod = service.buscarPorId(id);
        if (prod == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(prod);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody ProductoRequest req) {
        service.crear(req);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Producto creado exitosamente"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> modificar(
            @PathVariable String id,
            @Valid @RequestBody ProductoRequest req) {
        service.modificar(id, req);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Producto actualizado"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable String id) {
        service.eliminar(id);
        return ResponseEntity.ok(Map.of("exito", true, "mensaje", "Producto eliminado"));
    }
}