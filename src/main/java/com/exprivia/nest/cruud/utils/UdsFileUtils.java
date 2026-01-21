package com.exprivia.nest.cruud.utils;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

/**
 * Utility per individuare file UDS in formato JSON.
 */
@Slf4j
public final class UdsFileUtils {

    private UdsFileUtils() {
    }

    public static List<String> getJsonFilesNameFromPath(String folderPath) {
        if (folderPath == null || folderPath.isBlank()) {
            log.error("Folder path is null or blank");
            return List.of();
        }
        try (Stream<Path> files = Files.list(Paths.get(folderPath))) {
            return files.filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".json"))
                    .map(Path::getFileName)
                    .map(Path::toString)
                    .toList();
        } catch (IOException e) {
            log.error("Error: {} -> path doesn't exist or not contains json files!", e.getMessage());
        }
        return List.of();
    }
}
