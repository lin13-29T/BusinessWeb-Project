package com.businessweb.backend.controller;

import com.businessweb.backend.dto.DestacadaResponse;
import com.businessweb.backend.service.DestacadaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/destacadas")
@CrossOrigin(origins = "http://localhost:5173")
public class DestacadaController {

    private final DestacadaService service;

    @Autowired
    public DestacadaController(DestacadaService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<DestacadaResponse>> listarTodas() {
        return ResponseEntity.ok(service.listarTodas());
    }
}