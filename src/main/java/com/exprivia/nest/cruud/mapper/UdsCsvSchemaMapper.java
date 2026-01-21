package com.exprivia.nest.cruud.mapper;

import com.exprivia.nest.cruud.dto.UdsCsvSchemaDto;
import com.exprivia.nest.cruud.model.UdsCsvSchema;
import org.mapstruct.Mapper;

/**
 * Mapper MapStruct per convertire tra modello UdsCsvSchema e DTO.
 */
@Mapper(componentModel = "spring")
public interface UdsCsvSchemaMapper {

    UdsCsvSchema dtoToModel(UdsCsvSchemaDto dto);

    UdsCsvSchemaDto modelToDto(UdsCsvSchema model);
}
