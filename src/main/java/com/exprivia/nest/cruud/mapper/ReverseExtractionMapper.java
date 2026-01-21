package com.exprivia.nest.cruud.mapper;

import com.exprivia.nest.cruud.dto.ReverseExtractionDto;
import com.exprivia.nest.cruud.model.ReverseExtraction;
import org.mapstruct.Mapper;

/**
 * Mapper MapStruct per convertire tra modello ReverseExtraction e DTO.
 */
@Mapper(componentModel = "spring")
public interface ReverseExtractionMapper {

    ReverseExtraction dtoToModel(ReverseExtractionDto dto);

    ReverseExtractionDto modelToDto(ReverseExtraction model);
}
