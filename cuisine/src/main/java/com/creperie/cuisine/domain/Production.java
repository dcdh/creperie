package com.creperie.cuisine.domain;

import java.util.List;

public interface Production {

    PreparationIdentifier preparationIdentifier();

    List<Plat> plats();

    Status status();
}
