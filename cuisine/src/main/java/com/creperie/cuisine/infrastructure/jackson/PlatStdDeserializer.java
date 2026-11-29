package com.creperie.cuisine.infrastructure.jackson;

import com.creperie.cuisine.domain.Plat;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;

import java.io.IOException;

public class PlatStdDeserializer extends StdDeserializer<Plat> {

    public PlatStdDeserializer() {
        super(Plat.class);
    }

    @Override
    public Plat deserialize(final JsonParser p, final DeserializationContext context) throws IOException {
        return new Plat(p.getValueAsString());
    }
}

