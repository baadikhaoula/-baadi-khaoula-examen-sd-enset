package ma.enset.bank.transfer.commands.controllers;

import ma.enset.bank.transfer.commands.commands.CancelTransferCommand;
import ma.enset.bank.transfer.commands.commands.CreateTransferCommand;
import ma.enset.bank.transfer.commands.commands.ExecuteTransferCommand;
import ma.enset.bank.transfer.commands.commands.RejectTransferCommand;
import ma.enset.bank.transfer.commands.dtos.CreateTransferRequestDTO;
import ma.enset.bank.transfer.commands.dtos.RejectTransferRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
public class TransferCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public TransferCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/create")
    public CompletableFuture<String> create(@RequestBody CreateTransferRequestDTO dto) {
        return commandGateway.send(new CreateTransferCommand(
                UUID.randomUUID().toString(),
                dto.beneficiaryId(),
                dto.sourceRib(),
                dto.amount(),
                dto.description(),
                new Date(),
                dto.type()));
    }

    @PutMapping("/{id}/execute")
    public CompletableFuture<Void> execute(@PathVariable String id) {
        return commandGateway.send(new ExecuteTransferCommand(id));
    }

    @PutMapping("/{id}/reject")
    public CompletableFuture<Void> reject(@PathVariable String id,
                                          @RequestBody(required = false) RejectTransferRequestDTO dto) {
        return commandGateway.send(new RejectTransferCommand(id, dto != null ? dto.reason() : null));
    }

    @PutMapping("/{id}/cancel")
    public CompletableFuture<Void> cancel(@PathVariable String id) {
        return commandGateway.send(new CancelTransferCommand(id));
    }

    /** Flux d'événements (Event Store = Axon Server) d'un virement. */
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
