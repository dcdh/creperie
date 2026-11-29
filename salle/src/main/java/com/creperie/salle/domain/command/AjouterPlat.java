package com.creperie.salle.domain.command;

import com.creperie.salle.domain.CommandeIdentifier;
import com.creperie.salle.domain.Plat;
import com.damdamdeo.pulse.extension.core.command.Command;
import com.damdamdeo.pulse.extension.core.command.CommandId;

import java.util.Objects;

public record AjouterPlat(CommandeIdentifier commandeIdentifier, Plat plat) implements Command<CommandeIdentifier> {

    public AjouterPlat {
        Objects.requireNonNull(commandeIdentifier);
        Objects.requireNonNull(plat);
    }

    @Override
    public CommandId<CommandeIdentifier> id() {
        return CommandId.from(commandeIdentifier);
    }
}
