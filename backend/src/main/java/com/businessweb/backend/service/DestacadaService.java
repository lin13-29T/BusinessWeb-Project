package com.businessweb.backend.service;

import com.businessweb.backend.dto.DestacadaResponse;
import com.businessweb.backend.repository.DestacadaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DestacadaService {

    private final DestacadaRepository repo;

    @Autowired
    public DestacadaService(DestacadaRepository repo) {
        this.repo = repo;
    }

    public List<DestacadaResponse> listarTodas() {
        return repo.listarTodas();
    }
}