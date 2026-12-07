package ma.enset.bank.transfer.commands.aggregates;

import ma.enset.bank.transfer.commands.commands.CancelTransferCommand;
import ma.enset.bank.transfer.commands.commands.CreateTransferCommand;
import ma.enset.bank.transfer.commands.commands.ExecuteTransferCommand;
import ma.enset.bank.transfer.commands.commands.RejectTransferCommand;
import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.events.TransferCanceledEvent;
import ma.enset.bank.transfer.events.TransferCreatedEvent;
import ma.enset.bank.transfer.events.TransferExecutedEvent;
import ma.enset.bank.transfer.events.TransferRejectedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate
public class TransferAggregate {

    /** Règle métier : le montant doit être strictement supérieur à 100 DH. */
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("100");

    @AggregateIdentifier
    private String id;
    private BigDecimal amount;
    private String sourceRib;
    private TransferStatus status;

    public TransferAggregate() {
        // requis par Axon
    }

    // ------------------------------------------------------------------ création
    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (isBlank(command.getBeneficiaryId())) {
            throw new IllegalArgumentException("Le bénéficiaire est obligatoire");
        }
        if (isBlank(command.getSourceRib())) {
            throw new IllegalArgumentException("Le RIB du compte débité est obligatoire");
        }
        if (command.getType() == null) {
            throw new IllegalArgumentException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire");
        }
        if (command.getAmount() == null || command.getAmount().compareTo(MIN_AMOUNT) <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement supérieur à 100 DH");
        }
        BigDecimal balance = getSourceAccountBalance(command.getSourceRib());
        if (balance.compareTo(command.getAmount()) < 0) {
            throw new IllegalArgumentException("Solde insuffisant : solde = " + balance
                    + " DH, montant demandé = " + command.getAmount() + " DH");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.getId(),
                command.getBeneficiaryId(),
                command.getSourceRib(),
                command.getAmount(),
                command.getDescription(),
                command.getDate(),
                command.getType(),
                TransferStatus.PENDING));
    }

    // -------------------------------------------------------------- transitions
    @CommandHandler
    public void handle(ExecuteTransferCommand command) {
        checkTransition(TransferStatus.EXECUTED);
        AggregateLifecycle.apply(new TransferExecutedEvent(id));
    }

    @CommandHandler
    public void handle(RejectTransferCommand command) {
        checkTransition(TransferStatus.REJECTED);
        AggregateLifecycle.apply(new TransferRejectedEvent(id, command.getReason()));
    }

    @CommandHandler
    public void handle(CancelTransferCommand command) {
        checkTransition(TransferStatus.CANCELED);
        AggregateLifecycle.apply(new TransferCanceledEvent(id));
    }

    // ----------------------------------------------------------- event sourcing
    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.amount = event.getAmount();
        this.sourceRib = event.getSourceRib();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(TransferExecutedEvent event) {
        this.status = TransferStatus.EXECUTED;
    }

    @EventSourcingHandler
    public void on(TransferRejectedEvent event) {
        this.status = TransferStatus.REJECTED;
    }

    @EventSourcingHandler
    public void on(TransferCanceledEvent event) {
        this.status = TransferStatus.CANCELED;
    }

    // ------------------------------------------------------------------ helpers
    private void checkTransition(TransferStatus target) {
        if (!status.canTransitionTo(target)) {
            throw new IllegalStateException("Transition interdite : " + status + " -> " + target);
        }
    }

    /**
     * Méthode privée qui simule la vérification du solde auprès du service de comptes (POC).
     * Règle de simulation : les comptes de la banque "021" ont un solde de 500 DH,
     * tous les autres comptes ont un solde de 50 000 DH.
     */
    private BigDecimal getSourceAccountBalance(String rib) {
        if (rib.startsWith("021")) {
            return new BigDecimal("500");
        }
        return new BigDecimal("50000");
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
