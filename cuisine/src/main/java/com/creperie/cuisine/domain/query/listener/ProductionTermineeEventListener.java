package com.creperie.cuisine.domain.query.listener;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.ProductionMissingAggregateException;
import com.creperie.cuisine.domain.event.ProductionTerminee;
import com.creperie.cuisine.domain.query.ProductionQueryException;
import com.creperie.cuisine.domain.query.ProductionQueryRepository;
import com.damdamdeo.pulse.extension.core.AggregateVersion;
import com.damdamdeo.pulse.extension.core.listener.AbstractOnStoredEventListener;
import com.damdamdeo.pulse.extension.core.listener.OnStoredEventListenerException;

import java.util.Objects;

public class ProductionTermineeEventListener extends AbstractOnStoredEventListener<PreparationIdentifier, ProductionTerminee> {

    private final ProductionQueryRepository productionQueryRepository;

    public ProductionTermineeEventListener(final ProductionQueryRepository productionQueryRepository) {
        this.productionQueryRepository = Objects.requireNonNull(productionQueryRepository);
    }

    @Override
    public void on(final PreparationIdentifier id, final AggregateVersion aggregateVersion, final ProductionTerminee event) throws OnStoredEventListenerException {
        Objects.requireNonNull(id);
        Objects.requireNonNull(aggregateVersion);
        Objects.requireNonNull(event);
        try {
            productionQueryRepository.marquerProductionTerminee(id);
        } catch (final ProductionMissingAggregateException | ProductionQueryException exception) {
            throw new OnStoredEventListenerException(exception);
        }
    }

    @Override
    protected Class<ProductionTerminee> eventType() {
        return ProductionTerminee.class;
    }
}

