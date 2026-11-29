package com.creperie.cuisine.infrastructure.jackson;

import com.creperie.cuisine.domain.Plat;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import io.quarkus.jackson.ObjectMapperCustomizer;
import jakarta.inject.Singleton;

import java.util.Objects;

@Singleton
public class ProductionObjectMapperCustomizer implements ObjectMapperCustomizer {

    @Override
    public void customize(final ObjectMapper objectMapper) {
        internal(objectMapper);
    }

    public static ObjectMapper internal(final ObjectMapper objectMapper) {
        Objects.requireNonNull(objectMapper);
        final SimpleModule plat = new SimpleModule();
        plat.addSerializer(new PlatStdSerializer());
        plat.addDeserializer(Plat.class, new PlatStdDeserializer());
        objectMapper.registerModule(plat);
        return objectMapper;
    }
}
