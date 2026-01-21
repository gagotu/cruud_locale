package com.exprivia.nest.cruud.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

/**
 * Configurazione per la conversione UDS -> CSV.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Document("ReverseExtractions")
public class ReverseExtraction {

    @Id
    private String id;

    @NonNull
    @Indexed(unique = true)
    private String extractionName;

    @NonNull
    private String mappingName;

    private String sourceFilesPath;

    private String outputFilesPath;

    private char separator;

    @Builder.Default
    private Boolean autoConvert = Boolean.FALSE;

    @Builder.Default
    private Boolean autoClean = Boolean.FALSE;

    @Builder.Default
    private Date createdAt = new Date();
}
