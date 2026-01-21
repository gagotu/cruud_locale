package com.exprivia.nest.cruud.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.LinkedHashMap;

/**
 * Schema di mapping per convertire UrbanDataset verso CSV.
 * Definisce la corrispondenza tra campi UDS e nomi colonne CSV.
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Document("UdsCsvSchemas")
public class UdsCsvSchema {

    @Id
    private String id;

    @NonNull
    @Indexed(unique = true)
    private String name;

    /** Mappa path UDS -> nome colonna CSV. */
    private LinkedHashMap<String, String> mappings;

    /** Mappa path UDS -> funzione di trasformazione (es. num, *1000). */
    private LinkedHashMap<String, String> functions;

    /** Formato data per period.start_ts/end_ts (opzionale). */
    private String dateFormat;

    @Builder.Default
    private Date createdAt = new Date();
}
