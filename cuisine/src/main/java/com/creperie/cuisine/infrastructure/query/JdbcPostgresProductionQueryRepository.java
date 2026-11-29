package com.creperie.cuisine.infrastructure.query;

import com.creperie.cuisine.domain.Plat;
import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.ProductionMissingAggregateException;
import com.creperie.cuisine.domain.Status;
import com.creperie.cuisine.domain.query.ProductionProjection;
import com.creperie.cuisine.domain.query.ProductionQueryException;
import com.creperie.cuisine.domain.query.ProductionQueryRepository;
import com.damdamdeo.pulse.extension.core.query.MultipleResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
@Transactional(value = Transactional.TxType.REQUIRED, rollbackOn = Exception.class)
public class JdbcPostgresProductionQueryRepository implements ProductionQueryRepository {

    private static final TypeReference<List<Plat>> PLATS_TYPE = new TypeReference<>() {};

    private final DataSource dataSource;

    private final ObjectMapper objectMapper;

    public JdbcPostgresProductionQueryRepository(final DataSource dataSource, final ObjectMapper objectMapper) {
        this.dataSource = Objects.requireNonNull(dataSource);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    @Override
    public void create(final PreparationIdentifier preparationIdentifier, final List<Plat> plats) throws ProductionQueryException {
        Objects.requireNonNull(preparationIdentifier);
        Objects.requireNonNull(plats);
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO production_projection (preparation_id, plats, status)
                     VALUES (?, ?::jsonb, ?)
                     ON CONFLICT (preparation_id) DO NOTHING
                     """)) {
            statement.setString(1, preparationIdentifier.id());
            statement.setString(2, objectMapper.writeValueAsString(plats));
            statement.setString(3, Status.A_PRODUIRE.name());
            statement.executeUpdate();
        } catch (final SQLException | JsonProcessingException exception) {
            throw new ProductionQueryException(exception);
        }
    }

    @Override
    public void marquerProductionTerminee(final PreparationIdentifier preparationIdentifier)
            throws ProductionMissingAggregateException, ProductionQueryException {
        Objects.requireNonNull(preparationIdentifier);
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement("""
                     UPDATE production_projection
                     SET status = ?
                     WHERE preparation_id = ?
                     """)) {
            statement.setString(1, Status.PRODUCTION_TERMINEE.name());
            statement.setString(2, preparationIdentifier.id());
            if (statement.executeUpdate() == 0) {
                throw new ProductionMissingAggregateException();
            }
        } catch (final SQLException exception) {
            throw new ProductionQueryException(exception);
        }
    }

    @Override
    public MultipleResult<PreparationIdentifier, ProductionProjection> listerCommandeAProduire() throws ProductionQueryException {
        try (final Connection connection = dataSource.getConnection();
             final PreparedStatement statement = connection.prepareStatement("""
                     SELECT preparation_id, plats
                     FROM production_projection
                     WHERE status = ?
                     """)) {
            statement.setString(1, Status.A_PRODUIRE.name());
            try (final ResultSet resultSet = statement.executeQuery()) {
                final List<ProductionProjection> productions = new ArrayList<>();
                while (resultSet.next()) {
                    productions.add(new ProductionProjection(
                            PreparationIdentifier.from(resultSet.getString("preparation_id")),
                            objectMapper.readValue(resultSet.getString("plats"), PLATS_TYPE),
                            Status.A_PRODUIRE));
                }
                return new MultipleResult<>(productions);
            }
        } catch (final SQLException | JsonProcessingException exception) {
            throw new ProductionQueryException(exception);
        }
    }
}
