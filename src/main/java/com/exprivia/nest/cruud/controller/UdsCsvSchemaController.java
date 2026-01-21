package com.exprivia.nest.cruud.controller;

import com.exprivia.nest.cruud.dto.UdsCsvSchemaDto;
import com.exprivia.nest.cruud.exception.NotFoundException;
import com.exprivia.nest.cruud.service.UdsCsvSchemaService;
import com.exprivia.nest.cruud.utils.Endpoints;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST per gestire gli schemi di mapping UDS -> CSV.
 */
@Slf4j
@RestController
@RequestMapping(Endpoints.UDS_CSV_SCHEMA)
public class UdsCsvSchemaController {

    @Autowired
    private UdsCsvSchemaService schemaService;

    @PostMapping
    public UdsCsvSchemaDto create(@RequestBody UdsCsvSchemaDto dto) {
        log.debug("UdsCsvSchema Controller: Create -> {}", dto);
        return schemaService.create(dto);
    }

    @GetMapping(Endpoints.ALL)
    public List<UdsCsvSchemaDto> getAll() {
        log.debug("UdsCsvSchema Controller: getAll");
        return schemaService.getAll();
    }

    @GetMapping(Endpoints.SLASH + "{id}")
    public ResponseEntity<UdsCsvSchemaDto> getById(@PathVariable String id) {
        log.debug("UdsCsvSchema Controller: getById -> {}", id);
        return schemaService.getById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("UdsCsvSchema not found for id " + id));
    }

    @GetMapping(Endpoints.NAME + Endpoints.SLASH + "{name}")
    public ResponseEntity<UdsCsvSchemaDto> getByName(@PathVariable String name) {
        log.debug("UdsCsvSchema Controller: getByName -> {}", name);
        return schemaService.getByName(name)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new NotFoundException("UdsCsvSchema not found for name " + name));
    }

    @DeleteMapping(Endpoints.DELETE + Endpoints.SLASH + "{id}")
    public void remove(@PathVariable String id) {
        log.debug("UdsCsvSchema Controller: remove -> {}", id);
        schemaService.remove(id);
    }
}
