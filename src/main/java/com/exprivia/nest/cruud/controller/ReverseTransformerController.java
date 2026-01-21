package com.exprivia.nest.cruud.controller;

import com.exprivia.nest.cruud.dto.RequestResultDto;
import com.exprivia.nest.cruud.dto.ReverseExtractionDto;
import com.exprivia.nest.cruud.service.ReverseTransformerService;
import com.exprivia.nest.cruud.utils.Endpoints;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * API REST per trasformare UDS (JSON) in CSV.
 */
@Slf4j
@RestController
@RequestMapping(Endpoints.REVERSE_TRANSFORMER)
public class ReverseTransformerController {

    @Autowired
    private ReverseTransformerService reverseTransformerService;

    @PostMapping(Endpoints.UDS)
    public RequestResultDto executeConversionFromFolder(@RequestBody ReverseExtractionDto extractionDto) {
        log.debug("ReverseTransformer Controller: udsTransformed -> {}", extractionDto);
        return reverseTransformerService.executeConversionFromFolder(extractionDto);
    }

    @GetMapping(Endpoints.UDS + Endpoints.SLASH + "{extractionName}")
    public RequestResultDto executeConversionFromExtraction(@PathVariable String extractionName) {
        log.debug("ReverseTransformer Controller: udsTransformedByExtraction -> {}", extractionName);
        return reverseTransformerService.executeConversionFromExtraction(extractionName);
    }
}
