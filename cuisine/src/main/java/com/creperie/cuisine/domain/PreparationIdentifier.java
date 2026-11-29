package com.creperie.cuisine.domain;

import com.damdamdeo.pulse.extension.core.AggregateId;
import com.damdamdeo.pulse.extension.core.SequenceNumber;
import org.apache.commons.lang3.Validate;

import java.util.Objects;

public record PreparationIdentifier(SequenceNumber sequenceNumber) implements AggregateId {

    public PreparationIdentifier {
        Objects.requireNonNull(sequenceNumber);
    }

    public static PreparationIdentifier from(final String id) {
        Validate.validState(id.startsWith("PI"), "invalid preparationIdentifier " + id);
        return new PreparationIdentifier(new SequenceNumber(id.substring(2)));
    }

    @Override
    public String id() {
        return "PI" + sequenceNumber.number();
    }
}
