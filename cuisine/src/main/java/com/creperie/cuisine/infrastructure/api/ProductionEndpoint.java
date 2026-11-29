package com.creperie.cuisine.infrastructure.api;

import com.creperie.cuisine.domain.PreparationIdentifier;
import com.creperie.cuisine.domain.Production;
import com.creperie.cuisine.domain.ProductionAggregateRoot;
import com.creperie.cuisine.domain.Status;
import com.creperie.cuisine.domain.command.MarkProductionTerminee;
import com.creperie.cuisine.domain.event.CommandeAProduire;
import com.creperie.cuisine.domain.event.ProductionTerminee;
import com.creperie.cuisine.domain.query.usecase.ListerCommandeAProduire;
import com.creperie.cuisine.domain.query.usecase.ListerCommandeAProduireUseCase;
import com.creperie.cuisine.domain.usecase.MarkProductionTermineeUseCase;
import com.damdamdeo.pulse.extension.core.event.EventRepository;
import com.damdamdeo.pulse.extension.core.event.ExecutedByEvent;
import com.damdamdeo.pulse.extension.core.query.QueryException;
import com.damdamdeo.pulse.extension.core.usecase.UseCaseException;
import io.quarkus.runtime.annotations.RegisterForReflection;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;
import java.util.Objects;

@Path("production")
public class ProductionEndpoint {

    private final MarkProductionTermineeUseCase markProductionTermineeUseCase;
    private final EventRepository<ProductionAggregateRoot, PreparationIdentifier> eventRepository;
    private final ListerCommandeAProduireUseCase listerCommandeAPreparerUseCase;

    public ProductionEndpoint(final MarkProductionTermineeUseCase markProductionTermineeUseCase,
                              final EventRepository<ProductionAggregateRoot, PreparationIdentifier> eventRepository,
                              final ListerCommandeAProduireUseCase listerCommandeAPreparerUseCase) {
        this.markProductionTermineeUseCase = Objects.requireNonNull(markProductionTermineeUseCase);
        this.eventRepository = Objects.requireNonNull(eventRepository);
        this.listerCommandeAPreparerUseCase = Objects.requireNonNull(listerCommandeAPreparerUseCase);
    }

    @RegisterForReflection(registerFullHierarchy = true)
    @Schema(
            name = "Event",
            description = "Generic events",
            oneOf = {
                    CommandeAProduireEventDTO.class,
                    ProductionTermineeEventDTO.class
            },
            discriminatorProperty = "type",
            discriminatorMapping = {
                    @DiscriminatorMapping(value = "CommandeAProduire", schema = CommandeAProduireEventDTO.class),
                    @DiscriminatorMapping(value = "ProductionTerminee", schema = ProductionTermineeEventDTO.class)
            },
            requiredProperties = {"type"}
    )
    public interface EventDTO {
        String getType();
    }

    @RegisterForReflection(registerFullHierarchy = true)
    @Schema(name = "Event", required = true, requiredProperties = {"type", "plats"})
    public record CommandeAProduireEventDTO(List<PlatDTO> plats) implements EventDTO {
        @Override
        public String getType() {
            return "CommandeAProduire";
        }
    }

    @RegisterForReflection(registerFullHierarchy = true)
    @Schema(name = "Event", required = true, requiredProperties = {"nom", "type"})
    public record ProductionTermineeEventDTO() implements EventDTO {
        @Override
        public String getType() {
            return "ProductionTerminee";
        }
    }

    @RegisterForReflection(registerFullHierarchy = true)
    @Schema(name = "Response", required = true, requiredProperties = {"production", "events"})
    public record ResponseDTO(ProductionDTO production, List<EventDTO> events) {

    }

    @RegisterForReflection(registerFullHierarchy = true)
    @Schema(name = "Production", required = true, requiredProperties = {"id", "plats", "status"})
    public record ProductionDTO(String id, List<PlatDTO> plats, Status status) {
        public static ProductionDTO from(final Production production) {
            return new ProductionDTO(
                    production.preparationIdentifier().id(),
                    production.plats().stream().map(PlatDTO::from).toList(),
                    production.status());
        }
    }

    private EventDTO from(final ExecutedByEvent<?> event) {
        return switch (event.event()) {
            case CommandeAProduire e -> new CommandeAProduireEventDTO(e.plats().stream().map(PlatDTO::from).toList());
            case ProductionTerminee e -> new ProductionTermineeEventDTO();
            default -> throw new IllegalStateException("unhandled event: " + event);
        };
    }

    @Path("/markProductionTerminee")
    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    public ResponseDTO markProductionTerminee(
            @Schema(type = SchemaType.STRING, implementation = String.class)
            @FormParam("id") final PreparationIdentifier id) throws UseCaseException {
        final Production handled = markProductionTermineeUseCase.execute(new MarkProductionTerminee(id)).aggregateRoot();
        return new ResponseDTO(
                ProductionDTO.from(handled),
                eventRepository.loadOrderByVersionASC(handled.preparationIdentifier()).stream().map(this::from).toList());
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<ProductionDTO> listerCommandeAProduire() throws QueryException {
        return listerCommandeAPreparerUseCase.execute(new ListerCommandeAProduire())
                .projections()
                .stream().map(ProductionDTO::from)
                .toList();
    }
}
