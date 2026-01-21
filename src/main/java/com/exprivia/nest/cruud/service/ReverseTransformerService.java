package com.exprivia.nest.cruud.service;

import com.exprivia.nest.cruud.dto.RequestResultDto;
import com.exprivia.nest.cruud.dto.ResultUrbanDataset;
import com.exprivia.nest.cruud.dto.ReverseExtractionDto;
import com.exprivia.nest.cruud.dto.UdsCsvSchemaDto;
import com.exprivia.nest.cruud.dto.urbandataset.UrbanDatasetDto;
import com.exprivia.nest.cruud.dto.urbandataset.context.ContextDto;
import com.exprivia.nest.cruud.dto.urbandataset.context.CoordinatesDto;
import com.exprivia.nest.cruud.dto.urbandataset.context.ProducerDto;
import com.exprivia.nest.cruud.dto.urbandataset.values.PropertyValueDto;
import com.exprivia.nest.cruud.dto.urbandataset.values.ResultValueDto;
import com.exprivia.nest.cruud.utils.FileUtils;
import com.exprivia.nest.cruud.utils.Maths;
import com.exprivia.nest.cruud.utils.UdsFileUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.opencsv.CSVWriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Servizio per convertire UrbanDataset (JSON) in CSV con mapping configurabile.
 */
@Slf4j
@Service
public class ReverseTransformerService {

    private static final String COMPLETED_PATH = "/completed/";

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UdsCsvSchemaService schemaService;

    @Autowired
    private ReverseExtractionService extractionService;

    public RequestResultDto executeConversionFromFolder(ReverseExtractionDto extractionDto) {
        log.debug("ReverseTransformer Service: Transformer -> {}", extractionDto);

        List<String> filesRetrieved = UdsFileUtils.getJsonFilesNameFromPath(extractionDto.getSourceFilesPath());
        log.debug("ReverseTransformer Service: files retrieved from {} -> {}", extractionDto.getSourceFilesPath(), filesRetrieved);

        RequestResultDto result = RequestResultDto.builder().build();
        if (!filesRetrieved.isEmpty()) {
            result.setFilesCompleted(filesRetrieved);

            UdsCsvSchemaDto schema = retrieveSchemaFromExtraction(extractionDto);
            for (String fileName : filesRetrieved) {
                String inputFilePath = extractionDto.getSourceFilesPath() + '/' + fileName;
                try {
                    ResultUrbanDataset uds = readUdsFile(inputFilePath);
                    writeCsvFile(uds, schema, extractionDto, fileName, inputFilePath);
                    log.debug("ReverseTransformer Service: conversion completed for file {}", fileName);
                } catch (IOException e) {
                    log.error("Error during UDS->CSV conversion for {}: {}", fileName, e.getMessage());
                    throw new RuntimeException(e);
                }
            }
        }

        result.setDescription("Execution completed for " + filesRetrieved.size() + " files");
        return result;
    }

    public RequestResultDto executeConversionFromExtraction(String extractionName) {
        log.debug("ReverseTransformer Service: TransformerByExtraction -> {}", extractionName);

        Optional<ReverseExtractionDto> extractionDto = extractionService.getByExtractionName(extractionName);
        if (extractionDto.isPresent()) {
            return executeConversionFromFolder(extractionDto.get());
        }
        return RequestResultDto.builder()
                .filesCompleted(List.of())
                .description("Extraction with name: " + extractionName + " not found!")
                .build();
    }

    private UdsCsvSchemaDto retrieveSchemaFromExtraction(ReverseExtractionDto extractionDto) {
        String schemaName = extractionDto.getMappingName();
        if (schemaName == null || schemaName.isBlank()) {
            throw new IllegalStateException("Mapping name is missing for extraction " + extractionDto.getExtractionName());
        }
        return schemaService.getByName(schemaName)
                .orElseThrow(() -> new IllegalStateException("Schema not found for name " + schemaName));
    }

    private ResultUrbanDataset readUdsFile(String inputFilePath) throws IOException {
        File file = new File(inputFilePath);
        ResultUrbanDataset uds = objectMapper.readValue(file, ResultUrbanDataset.class);
        if (uds == null || uds.getUrbanDataset() == null) {
            UrbanDatasetDto ud = objectMapper.readValue(file, UrbanDatasetDto.class);
            uds = ResultUrbanDataset.builder().urbanDataset(ud).build();
        }
        return uds;
    }

    private void writeCsvFile(ResultUrbanDataset uds,
                              UdsCsvSchemaDto schema,
                              ReverseExtractionDto extractionDto,
                              String inputFileName,
                              String inputFilePath) throws IOException {
        if (schema == null || schema.getMappings() == null || schema.getMappings().isEmpty()) {
            throw new IllegalStateException("Schema mappings are empty for extraction " + extractionDto.getExtractionName());
        }
        String outputDir = extractionDto.getOutputFilesPath();
        if (outputDir == null || outputDir.isBlank()) {
            throw new IllegalStateException("Output files path is missing for extraction " + extractionDto.getExtractionName());
        }
        char separator = extractionDto.getSeparator() == 0 ? ',' : extractionDto.getSeparator();

        String outputName = toCsvFileName(inputFileName);
        String outputPath = outputDir + "/" + outputName;
        Path outputFile = Paths.get(outputPath);
        if (outputFile.getParent() != null) {
            Files.createDirectories(outputFile.getParent());
        }

        LinkedHashMap<String, String> mappings = schema.getMappings();
        List<String> header = new ArrayList<>(mappings.values());

        UrbanDatasetDto urbanDataset = uds != null ? uds.getUrbanDataset() : null;
        List<ResultValueDto> lines = urbanDataset != null && urbanDataset.getValues() != null
                ? urbanDataset.getValues().getLine()
                : List.of();

        try (CSVWriter writer = new CSVWriter(new FileWriter(outputPath), separator,
                CSVWriter.DEFAULT_QUOTE_CHARACTER, CSVWriter.DEFAULT_ESCAPE_CHARACTER, CSVWriter.DEFAULT_LINE_END)) {
            writer.writeNext(header.toArray(new String[0]));
            for (ResultValueDto line : lines) {
                String[] row = buildRow(line, urbanDataset, schema);
                writer.writeNext(row);
            }
        }

        String completedPath = extractionDto.getSourceFilesPath() + COMPLETED_PATH + inputFileName;
        FileUtils.moveFile(inputFilePath, completedPath);
    }

    private String[] buildRow(ResultValueDto line, UrbanDatasetDto urbanDataset, UdsCsvSchemaDto schema) {
        LinkedHashMap<String, String> mappings = schema.getMappings();
        Map<String, String> functions = schema.getFunctions() != null ? schema.getFunctions() : Map.of();
        String dateFormat = schema.getDateFormat();
        String[] row = new String[mappings.size()];
        int idx = 0;
        for (Map.Entry<String, String> entry : mappings.entrySet()) {
            String udsKey = entry.getKey();
            String raw = resolveValue(udsKey, line, urbanDataset);
            String value = raw != null ? raw : "";
            String function = functions.get(udsKey);
            if (function != null && !function.isBlank() && !value.isBlank()) {
                value = Maths.execute(value, function, "");
                if (value == null) {
                    value = "";
                }
            }
            if (dateFormat != null && !dateFormat.isBlank()) {
                value = formatDateIfNeeded(udsKey, value, dateFormat);
            }
            row[idx++] = value != null ? value : "";
        }
        return row;
    }

    private String resolveValue(String udsKey, ResultValueDto line, UrbanDatasetDto urbanDataset) {
        if (udsKey == null || udsKey.isBlank() || line == null) {
            return "";
        }
        String key = udsKey.trim();
        if (key.equalsIgnoreCase("line.id")) {
            return String.valueOf(line.getId());
        }
        if (key.equalsIgnoreCase("line.timestamp")) {
            Object ts = line.getTimestamp();
            return ts != null ? ts.toString() : "";
        }
        if (key.toLowerCase(Locale.ROOT).startsWith("period.")) {
            String periodKey = key.substring("period.".length());
            return readFromPeriod(line, periodKey);
        }
        if (key.toLowerCase(Locale.ROOT).startsWith("property.")) {
            String propertyName = key.substring("property.".length());
            return readFromProperties(line, propertyName);
        }
        if (key.toLowerCase(Locale.ROOT).startsWith("coordinates.")) {
            String coord = key.substring("coordinates.".length());
            return readFromCoordinates(line.getCoordinates(), coord);
        }
        if (key.toLowerCase(Locale.ROOT).startsWith("context.")) {
            String ctxKey = key.substring("context.".length());
            return readFromContext(urbanDataset != null ? urbanDataset.getContext() : null, ctxKey);
        }
        return "";
    }

    private String readFromPeriod(ResultValueDto line, String periodKey) {
        if (line.getPeriod() == null || periodKey == null || periodKey.isBlank()) {
            return "";
        }
        Object value = line.getPeriod().get(periodKey);
        return value != null ? value.toString() : "";
    }

    private String readFromProperties(ResultValueDto line, String propertyName) {
        if (line.getProperty() == null || propertyName == null || propertyName.isBlank()) {
            return "";
        }
        for (PropertyValueDto pv : line.getProperty()) {
            if (pv != null && pv.getName() != null && pv.getName().equalsIgnoreCase(propertyName)) {
                return pv.getVal() != null ? pv.getVal() : "";
            }
        }
        return "";
    }

    private String readFromCoordinates(CoordinatesDto coordinates, String field) {
        if (coordinates == null || field == null || field.isBlank()) {
            return "";
        }
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "format" -> coordinates.getFormat();
            case "latitude" -> String.valueOf(coordinates.getLatitude());
            case "longitude" -> String.valueOf(coordinates.getLongitude());
            case "height" -> String.valueOf(coordinates.getHeight());
            default -> "";
        };
    }

    private String readFromContext(ContextDto context, String field) {
        if (context == null || field == null || field.isBlank()) {
            return "";
        }
        if (field.toLowerCase(Locale.ROOT).startsWith("producer.")) {
            String producerField = field.substring("producer.".length());
            ProducerDto producer = context.getProducer();
            if (producer == null) {
                return "";
            }
            return switch (producerField.toLowerCase(Locale.ROOT)) {
                case "id" -> producer.getId();
                case "schemeid" -> producer.getSchemeID();
                default -> "";
            };
        }
        if (field.toLowerCase(Locale.ROOT).startsWith("coordinates.")) {
            String coordField = field.substring("coordinates.".length());
            return readFromCoordinates(context.getCoordinates(), coordField);
        }
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "timezone" -> context.getTimeZone();
            case "timestamp" -> context.getTimestamp();
            case "language" -> context.getLanguage();
            case "note" -> context.getNote();
            default -> "";
        };
    }

    private String formatDateIfNeeded(String udsKey, String value, String dateFormat) {
        if (value == null || value.isBlank()) {
            return "";
        }
        boolean candidate = udsKey != null
                && (udsKey.toLowerCase(Locale.ROOT).startsWith("period.")
                || udsKey.toLowerCase(Locale.ROOT).endsWith("_ts")
                || udsKey.toLowerCase(Locale.ROOT).endsWith("timestamp"));
        if (!candidate) {
            return value;
        }
        DateTimeFormatter formatter;
        try {
            formatter = DateTimeFormatter.ofPattern(dateFormat);
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid dateFormat '{}': {}", dateFormat, ex.getMessage());
            return value;
        }
        LocalDateTime parsed = parseDateTime(value);
        if (parsed == null) {
            return value;
        }
        return parsed.format(formatter);
    }

    private LocalDateTime parseDateTime(String value) {
        try {
            return OffsetDateTime.parse(value).toLocalDateTime();
        } catch (DateTimeParseException ignored) { }
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException ignored) { }
        return null;
    }

    private String toCsvFileName(String inputFileName) {
        if (inputFileName == null || inputFileName.isBlank()) {
            return "output.csv";
        }
        String lower = inputFileName.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".json")) {
            return inputFileName.substring(0, inputFileName.length() - 5) + ".csv";
        }
        return inputFileName + ".csv";
    }
}
