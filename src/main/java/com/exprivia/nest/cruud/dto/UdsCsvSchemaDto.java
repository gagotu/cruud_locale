package com.exprivia.nest.cruud.dto;

import lombok.*;

import java.util.Date;
import java.util.LinkedHashMap;

/**
 * DTO per schema di mapping UDS -> CSV.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UdsCsvSchemaDto {

    private String id;

    @NonNull
    private String name;

    private LinkedHashMap<String, String> mappings;

    private LinkedHashMap<String, String> functions;

    private String dateFormat;

    private Date createdAt;
}
