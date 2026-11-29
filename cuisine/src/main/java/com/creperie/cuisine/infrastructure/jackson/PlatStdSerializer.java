package com.creperie.cuisine.infrastructure.jackson;

import com.creperie.cuisine.domain.Plat;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;

import java.io.IOException;

public class PlatStdSerializer extends StdSerializer<Plat> {

    public PlatStdSerializer() {
        super(Plat.class);
    }

    @Override
    public void serialize(final Plat value, final JsonGenerator gen,
                          final SerializerProvider provider) throws IOException {
        gen.writeString(value.nom());
    }
}

