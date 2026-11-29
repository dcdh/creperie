package com.creperie.cuisine.domain.usecase;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.ProductionAggregateRoot;
import com.creperie.cuisine.domain.ProductionMissingAggregateException;
import com.creperie.cuisine.domain.command.MarkProductionTerminee;
import com.damdamdeo.pulse.extension.core.MissingAggregateException;
import com.damdamdeo.pulse.extension.core.command.CommandHandler;
import com.damdamdeo.pulse.extension.core.usecase.AbstractDomainUseCase;
import com.damdamdeo.pulse.extension.core.usecase.permission.Everyone;
import com.damdamdeo.pulse.extension.core.usecase.permission.Permission;

import java.util.List;
import java.util.function.Supplier;

public class MarkProductionTermineeUseCase extends AbstractDomainUseCase<PreparationIdentifier, MarkProductionTerminee, ProductionAggregateRoot> {

    protected MarkProductionTermineeUseCase(final CommandHandler<ProductionAggregateRoot, PreparationIdentifier> commandHandler) {
        super(commandHandler);
    }

    @Override
    protected Supplier<MissingAggregateException> missingAggregateException() {
        return ProductionMissingAggregateException::new;
    }

    @Override
    public List<Permission<PreparationIdentifier, MarkProductionTerminee>> permissions() {
        return List.of(new Everyone<>());
    }
}
