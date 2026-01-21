package com.exprivia.nest.cruud.repository;

import com.exprivia.nest.cruud.model.ReverseExtraction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ReverseExtractionRepository extends MongoRepository<ReverseExtraction, String> {

    Optional<ReverseExtraction> getByExtractionName(String extractionName);
}
