package ma.khaoulabaadi.beneficiaryservice.commands.controllers;

import ma.khaoulabaadi.beneficiaryservice.commands.commands.CreateBeneficiaryCommand;
import ma.khaoulabaadi.beneficiaryservice.commands.dtos.CreateBeneficiaryRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
public class BeneficiaryCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public BeneficiaryCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> createBeneficiary(@RequestBody CreateBeneficiaryRequestDTO dto) {
        return commandGateway.send(new CreateBeneficiaryCommand(
                UUID.randomUUID().toString(),
                dto.nom(),
                dto.prenom(),
                dto.rib(),
                dto.personType()));
    }

    /** Affiche le flux d'événements stocké dans Axon Server pour un bénéficiaire. */
    @GetMapping("/events/{id}")
    public List<Map<String, Object>> events(@PathVariable String id) {
        return eventStore.readEvents(id).asStream()
                .map(e -> Map.<String, Object>of(
                        "sequence", e.getSequenceNumber(),
                        "type", e.getPayloadType().getSimpleName(),
                        "timestamp", e.getTimestamp().toString(),
                        "payload", e.getPayload()))
                .toList();
    }
}