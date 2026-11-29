package com.creperie.cuisine.domain.command;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandId;

import java.util.Objects;

public record MarkProductionTerminee(
        PreparationIdentifier preparationIdentifier) implements Command<PreparationIdentifier> {

    public MarkProductionTerminee {
        Objects.requireNonNull(preparationIdentifier);
    }

    @Override
    public CommandId<PreparationIdentifier> id() {
        return CommandId.from(preparationIdentifier);
    }
}
