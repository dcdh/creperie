package com.creperie.cuisine.domain.query.listener;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.event.CommandeAProduire;
import com.creperie.cuisine.domain.query.ProductionQueryException;
import com.creperie.cuisine.domain.query.ProductionQueryRepository;
import com.damdamdeo.pulse.extension.core.AggregateVersion;
import com.damdamdeo.pulse.extension.core.listener.AbstractOnStoredEventListener;
import com.damdamdeo.pulse.extension.core.listener.OnStoredEventListenerException;

import java.util.Objects;

public class CommandeAProduireEventListener extends AbstractOnStoredEventListener<PreparationIdentifier, CommandeAProduire> {

    private final ProductionQueryRepository productionQueryRepository;

    public CommandeAProduireEventListener(final ProductionQueryRepository productionQueryRepository) {
        this.productionQueryRepository = Objects.requireNonNull(productionQueryRepository);
    }

    @Override
    public void on(final PreparationIdentifier id, final AggregateVersion aggregateVersion, final CommandeAProduire event) throws OnStoredEventListenerException {
        Objects.requireNonNull(id);
        Objects.requireNonNull(aggregateVersion);
        Objects.requireNonNull(event);
        try {
            productionQueryRepository.create(id, event.plats());
        } catch (final ProductionQueryException exception) {
            throw new OnStoredEventListenerException(exception);
        }
    }

    @Override
    protected Class<CommandeAProduire> eventType() {
        return CommandeAProduire.class;
    }
}

