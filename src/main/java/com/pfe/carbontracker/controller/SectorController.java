package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.SectorDTO;
import com.pfe.carbontracker.mapper.SectorMapper;
import com.pfe.carbontracker.model.Sector;
import com.pfe.carbontracker.repository.SectorRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sectors")
public class SectorController {

    private static final Logger log = LoggerFactory.getLogger(SectorController.class);

    private final SectorRepository sectorRepo;

    public SectorController(SectorRepository sectorRepo) {
        this.sectorRepo = sectorRepo;
    }

    @GetMapping
    public ResponseEntity<List<SectorDTO>> getAllSectors() {

        log.info(">>> GET /api/sectors HIT");

        List<Sector> sectors = sectorRepo.findAll();

        List<SectorDTO> dtos = sectors.stream()
                .map(SectorMapper::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SectorDTO> getSectorById(@PathVariable Long id) {

        return sectorRepo.findById(id)
                .map(SectorMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}