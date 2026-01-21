package com.exprivia.nest.cruud.service;

import com.exprivia.nest.cruud.dto.ReverseExtractionDto;
import com.exprivia.nest.cruud.mapper.ReverseExtractionMapper;
import com.exprivia.nest.cruud.repository.ReverseExtractionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * CRUD per le estrazioni UDS -> CSV.
 */
@Slf4j
@Service
public class ReverseExtractionService {

    @Autowired
    private ReverseExtractionRepository extractionRepository;

    @Autowired
    private ReverseExtractionMapper extractionMapper;

    public ReverseExtractionDto create(ReverseExtractionDto dto) {
        log.debug("ReverseExtraction Service: Create -> {}", dto);
        return extractionMapper.modelToDto(
                extractionRepository.save(extractionMapper.dtoToModel(dto))
        );
    }

    public List<ReverseExtractionDto> getAll() {
        log.debug("ReverseExtraction Service: getAll");
        return extractionRepository.findAll().stream()
                .map(extractionMapper::modelToDto)
                .toList();
    }

    public Optional<ReverseExtractionDto> getById(String id) {
        log.debug("ReverseExtraction Service: getById -> {}", id);
        return extractionRepository.findById(id).map(extractionMapper::modelToDto);
    }

    public Optional<ReverseExtractionDto> getByExtractionName(String extractionName) {
        log.debug("ReverseExtraction Service: getByExtractionName -> {}", extractionName);
        return extractionRepository.getByExtractionName(extractionName).map(extractionMapper::modelToDto);
    }

    public void remove(String id) {
        log.debug("ReverseExtraction Service: remove -> {}", id);
        extractionRepository.deleteById(id);
    }
}
