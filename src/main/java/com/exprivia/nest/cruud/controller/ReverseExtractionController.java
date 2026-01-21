package com.exprivia.nest.cruud.controller;

import com.exprivia.nest.cruud.dto.ReverseExtractionDto;
import com.exprivia.nest.cruud.exception.NotFoundException;
import com.exprivia.nest.cruud.service.ReverseExtractionService;
import com.exprivia.nest.cruud.utils.Endpoints;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST per gestire le estrazioni UDS -> CSV.
 */
@Slf4j
@RestController
@RequestMapping(Endpoints.REVERSE_EXTRACTION)
public class ReverseExtractionController {

    @Autowired
    private ReverseExtractionService extractionService;

    @PostMapping
    public ReverseExtractionDto create(@RequestBody ReverseExtractionDto dto) {
        log.debug("ReverseExtraction Controller: Create -> {}", dto);
        return extractionService.create(dto);
    }

    @GetMapping(Endpoints.ALL)
    public List<ReverseExtractionDto> getAll() {
        log.debug("ReverseExtraction Controller: getAll");
        return extractionService.getAll();
    }

    @GetMapping(Endpoints.SLASH + "{id}")
    public ResponseEntity<ReverseExtractionDto> getById(@PathVariable String id) {
        log.debug("ReverseExtraction Controller: getById -> {}", id);
        return extractionService.getById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("ReverseExtraction not found for id " + id));
    }

    @GetMapping(Endpoints.NAME + Endpoints.SLASH + "{extractionName}")
    public ResponseEntity<ReverseExtractionDto> getByExtractionName(@PathVariable String extractionName) {
        log.debug("ReverseExtraction Controller: getByExtractionName -> {}", extractionName);
        return extractionService.getByExtractionName(extractionName)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("ReverseExtraction not found for name " + extractionName));
    }

    @DeleteMapping(Endpoints.DELETE + Endpoints.SLASH + "{id}")
    public void remove(@PathVariable String id) {
        log.debug("ReverseExtraction Controller: remove -> {}", id);
        extractionService.remove(id);
    }
}
