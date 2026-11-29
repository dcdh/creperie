package com.creperie.salle.domain.command;

import com.creperie.salle.domain.CommandeIdentifier;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandId;

import java.util.Objects;

public record FinaliserLaCommande(CommandeIdentifier commandeIdentifier) implements Command<CommandeIdentifier> {

    public FinaliserLaCommande {
        Objects.requireNonNull(commandeIdentifier);
    }

    @Override
    public CommandId<CommandeIdentifier> id() {
        return CommandId.from(commandeIdentifier);
    }
}
