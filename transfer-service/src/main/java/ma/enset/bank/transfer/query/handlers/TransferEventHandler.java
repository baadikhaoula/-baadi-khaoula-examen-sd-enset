package ma.enset.bank.transfer.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.events.TransferCanceledEvent;
import ma.enset.bank.transfer.events.TransferCreatedEvent;
import ma.enset.bank.transfer.events.TransferExecutedEvent;
import ma.enset.bank.transfer.events.TransferRejectedEvent;
import ma.enset.bank.transfer.query.entities.Transfer;
import ma.enset.bank.transfer.query.repositories.TransferRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/** Projection : construit et met à jour le modèle de lecture à partir des événements. */
@Slf4j
@Component
public class TransferEventHandler {

    private final TransferRepository repository;

    public TransferEventHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(TransferCreatedEvent event) {
        log.info("Query side : TransferCreatedEvent {}", event.getId());
        repository.save(Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceRib(event.getSourceRib())
                .amount(event.getAmount())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .status(event.getStatus())
                .build());
    }

    @EventHandler
    public void on(TransferExecutedEvent event) {
        updateStatus(event.getId(), TransferStatus.EXECUTED, null);
    }

    @EventHandler
    public void on(TransferRejectedEvent event) {
        updateStatus(event.getId(), TransferStatus.REJECTED, event.getReason());
    }

    @EventHandler
    public void on(TransferCanceledEvent event) {
        updateStatus(event.getId(), TransferStatus.CANCELED, null);
    }

    private void updateStatus(String id, TransferStatus status, String reason) {
        repository.findById(id).ifPresent(t -> {
            t.setStatus(status);
            t.setRejectionReason(reason);
            repository.save(t);
        });
    }
}
