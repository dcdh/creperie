package com.creperie.cuisine.infrastructure.jackson;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.jackson.ObjectMapperCustomizer;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Singleton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Alternative
@Priority(1)
@ApplicationScoped
public class ApplicationObjectMapperProducer {

    @Produces
    @Singleton
    public ObjectMapper objectMapper(final Instance<ObjectMapperCustomizer> customizers) {
        final ObjectMapper mapper = new ObjectMapper();
        final List<ObjectMapperCustomizer> orderedCustomizers = new ArrayList<>();
        customizers.forEach(orderedCustomizers::add);
        Collections.sort(orderedCustomizers);
        orderedCustomizers.forEach(customizer -> customizer.customize(mapper));
        return mapper;
    }
}
