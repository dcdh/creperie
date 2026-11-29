package com.creperie.cuisine.domain.query.usecase;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.query.ProductionProjection;
import com.creperie.cuisine.domain.query.ProductionQueryException;
import com.creperie.cuisine.domain.query.ProductionQueryRepository;
import com.damdamdeo.pulse.extension.core.query.MultipleResult;
import com.damdamdeo.pulse.extension.core.query.MultipleResultQueryUseCase;
import com.damdamdeo.pulse.extension.core.query.QueryException;
import com.damdamdeo.pulse.extension.core.query.QueryExceptionCode;
import com.damdamdeo.pulse.extension.core.query.permission.Everyone;
import com.damdamdeo.pulse.extension.core.query.permission.Permission;

import java.util.List;
import java.util.Objects;

public class ListerCommandeAProduireUseCase implements MultipleResultQueryUseCase<PreparationIdentifier, ListerCommandeAProduire,
        ProductionProjection, MultipleResult<PreparationIdentifier, ProductionProjection>> {

    private final ProductionQueryRepository productionQueryRepository;

    public ListerCommandeAProduireUseCase(final ProductionQueryRepository productionQueryRepository) {
        this.productionQueryRepository = Objects.requireNonNull(productionQueryRepository);
    }

    @Override
    public MultipleResult<PreparationIdentifier, ProductionProjection> execute(final ListerCommandeAProduire input) throws QueryException {
        Objects.requireNonNull(input);
        try {
            return productionQueryRepository.listerCommandeAProduire();
        } catch (final ProductionQueryException exception) {
            throw new QueryException(exception, QueryExceptionCode.INFRASTRUCTURE_FAILURE);
        }
    }

    @Override
    public List<Permission<PreparationIdentifier>> permissions() {
        return List.of(new Everyone<>());
    }
}
