package com.creperie.cuisine.domain.query;

import com.creperie.cuisine.domain.Plat;
import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.ProductionMissingAggregateException;
import com.damdamdeo.pulse.extension.core.query.MultipleResult;

import java.util.List;

public interface ProductionQueryRepository {

    void create(PreparationIdentifier preparationIdentifier, List<Plat> plats) throws ProductionQueryException;

    void marquerProductionTerminee(PreparationIdentifier preparationIdentifier)
            throws ProductionMissingAggregateException, ProductionQueryException;

    MultipleResult<PreparationIdentifier, ProductionProjection> listerCommandeAProduire() throws ProductionQueryException;
}
