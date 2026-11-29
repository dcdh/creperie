package com.creperie.cuisine.domain.query;

import com.creperie.cuisine.domain.Plat;
import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.Production;
import com.creperie.cuisine.domain.Status;
import com.damdamdeo.pulse.extension.core.query.Projection;
import com.damdamdeo.pulse.extension.core.query.ProjectionId;

import java.util.List;
import java.util.Objects;

public record ProductionProjection(PreparationIdentifier preparationIdentifier,
                                   List<Plat> plats,
                                   Status status) implements Projection<PreparationIdentifier>, Production {

    public ProductionProjection {
        Objects.requireNonNull(preparationIdentifier);
        Objects.requireNonNull(plats);
        Objects.requireNonNull(status);
    }

    @Override
    public ProjectionId<PreparationIdentifier> id() {
        return ProjectionId.from(preparationIdentifier);
    }
}
