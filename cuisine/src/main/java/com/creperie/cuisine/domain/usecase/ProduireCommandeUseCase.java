package com.creperie.cuisine.domain.usecase;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.ProductionAggregateRoot;
import com.creperie.cuisine.domain.ProductionDuplicatesException;
import com.creperie.cuisine.domain.command.ProduireCommande;
import com.damdamdeo.pulse.extension.core.DuplicateAggregateException;
import com.damdamdeo.pulse.extension.core.SequenceNumber;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.usecase.AbstractCreationalDomainUseCase;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class ProduireCommandeUseCase extends AbstractCreationalDomainUseCase<PreparationIdentifier, ProduireCommande, ProductionAggregateRoot> {

    protected ProduireCommandeUseCase(final CommandHandler<ProductionAggregateRoot, PreparationIdentifier> commandHandler) {
        super(commandHandler);
    }

    @Override
    protected Function<SequenceNumber, PreparationIdentifier> creational(final ProduireCommande produireCommande) {
        Objects.requireNonNull(produireCommande);
        return PreparationIdentifier::new;
    }

    @Override
    protected Function<PreparationIdentifier, DuplicateAggregateException> duplicateAggregateException() {
        return preparationIdentifier -> new ProductionDuplicatesException();
    }

    @Override
    public List<Permission<PreparationIdentifier, ProduireCommande>> permissions() {
        return List.of(new com.damdamdeo.pulse.extension.core.usecase.permission.Everyone<>());
    }
}
