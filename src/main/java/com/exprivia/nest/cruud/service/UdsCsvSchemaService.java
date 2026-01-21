package com.exprivia.nest.cruud.service;

import com.exprivia.nest.cruud.dto.UdsCsvSchemaDto;
import com.exprivia.nest.cruud.mapper.UdsCsvSchemaMapper;
import com.exprivia.nest.cruud.repository.UdsCsvSchemaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * CRUD per gli schemi di conversione UDS -> CSV.
 */
@Slf4j
@Service
public class UdsCsvSchemaService {

    @Autowired
    private UdsCsvSchemaRepository schemaRepository;

    @Autowired
    private UdsCsvSchemaMapper schemaMapper;

    public UdsCsvSchemaDto create(UdsCsvSchemaDto dto) {
        log.debug("UdsCsvSchema Service: Create -> {}", dto);
        return schemaMapper.modelToDto(schemaRepository.save(schemaMapper.dtoToModel(dto)));
    }

    public List<UdsCsvSchemaDto> getAll() {
        log.debug("UdsCsvSchema Service: getAll");
        return schemaRepository.findAll().stream()
                .map(schemaMapper::modelToDto)
                .toList();
    }

    public Optional<UdsCsvSchemaDto> getById(String id) {
        log.debug("UdsCsvSchema Service: getById -> {}", id);
        return schemaRepository.findById(id).map(schemaMapper::modelToDto);
    }

    public Optional<UdsCsvSchemaDto> getByName(String name) {
        log.debug("UdsCsvSchema Service: getByName -> {}", name);
        return schemaRepository.getByName(name).map(schemaMapper::modelToDto);
    }

    public void remove(String id) {
        log.debug("UdsCsvSchema Service: remove -> {}", id);
        schemaRepository.deleteById(id);
    }
}
