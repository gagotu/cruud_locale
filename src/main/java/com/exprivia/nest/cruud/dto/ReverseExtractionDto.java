package com.exprivia.nest.cruud.dto;

import lombok.*;

import java.util.Date;

/**
 * DTO per la configurazione di conversione UDS -> CSV.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReverseExtractionDto {

    private String id;

    @NonNull
    private String extractionName;

    @NonNull
    private String mappingName;

    private String sourceFilesPath;

    private String outputFilesPath;

    private char separator;

    private Boolean autoConvert;

    private Boolean autoClean;

    private Date createdAt;
}
