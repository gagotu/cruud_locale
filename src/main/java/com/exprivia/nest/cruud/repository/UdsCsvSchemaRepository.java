package com.exprivia.nest.cruud.repository;

import com.exprivia.nest.cruud.model.UdsCsvSchema;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UdsCsvSchemaRepository extends MongoRepository<UdsCsvSchema, String> {

    Optional<UdsCsvSchema> getByName(String name);
}
