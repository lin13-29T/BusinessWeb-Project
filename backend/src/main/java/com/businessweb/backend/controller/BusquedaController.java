package com.businessweb.backend.controller;

import com.businessweb.backend.dto.BusquedaResponse;
import com.businessweb.backend.service.NegocioService;
import com.businessweb.backend.service.PromocionService;
import com.businessweb.backend.service.PublicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/buscar")
@CrossOrigin(origins = "http://localhost:5173")
public class BusquedaController {

    private final NegocioService negocioService;
    private final PublicacionService publicacionService;
    private final PromocionService promocionService;

    @Autowired
    public BusquedaController(NegocioService negocioService,
                              PublicacionService publicacionService,
                              PromocionService promocionService) {
        this.negocioService = negocioService;
        this.publicacionService = publicacionService;
        this.promocionService = promocionService;
    }

    @GetMapping
    public ResponseEntity<BusquedaResponse> buscar(@RequestParam("q") String texto) {
        BusquedaResponse resp = new BusquedaResponse(
            negocioService.buscarGlobal(texto),
            publicacionService.buscar(texto),
            promocionService.buscar(texto)
        );
        return ResponseEntity.ok(resp);
    }
}