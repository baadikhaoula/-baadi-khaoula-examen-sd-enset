package ma.enset.bank.transfer;

import ma.enset.bank.transfer.commands.aggregates.TransferAggregate;
import ma.enset.bank.transfer.commands.commands.CancelTransferCommand;
import ma.enset.bank.transfer.commands.commands.CreateTransferCommand;
import ma.enset.bank.transfer.commands.commands.ExecuteTransferCommand;
import ma.enset.bank.transfer.commands.commands.RejectTransferCommand;
import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.enums.TransferType;
import ma.enset.bank.transfer.events.TransferCanceledEvent;
import ma.enset.bank.transfer.events.TransferCreatedEvent;
import ma.enset.bank.transfer.events.TransferExecutedEvent;
import ma.enset.bank.transfer.events.TransferRejectedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferAggregateTest {

    private static final String RIB_OK = "007780000123456789012329";   // solde simulé : 50 000 DH
    private static final String RIB_POOR = "021780000009876543219926"; // solde simulé : 500 DH
    private static final Date NOW = new Date(1_700_000_000_000L);

    private FixtureConfiguration<TransferAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
    }

    private CreateTransferCommand create(String rib, String amount) {
        return new CreateTransferCommand("t1", "b1", rib, new BigDecimal(amount), "Loyer", NOW, TransferType.NORMAL);
    }

    private TransferCreatedEvent created() {
        return new TransferCreatedEvent("t1", "b1", RIB_OK, new BigDecimal("1000"), "Loyer", NOW,
                TransferType.NORMAL, TransferStatus.PENDING);
    }

    // ------------------------------------------------------------- création
    @Test
    void shouldCreateTransferInPendingState() {
        fixture.givenNoPriorActivity()
                .when(create(RIB_OK, "1000"))
                .expectEvents(created());
    }

    @Test
    void shouldRejectAmountEqualTo100() {
        fixture.givenNoPriorActivity()
                .when(create(RIB_OK, "100"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectAmountBelow100() {
        fixture.givenNoPriorActivity()
                .when(create(RIB_OK, "50"))
                .expectException(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptAmountJustAbove100() {
        fixture.givenNoPriorActivity()
                .when(create(RIB_OK, "100.01"))
                .expectSuccessfulHandlerExecution();
    }

    @Test
    void shouldRejectWhenBalanceIsInsufficient() {
        fixture.givenNoPriorActivity()
                .when(create(RIB_POOR, "1000"))
                .expectException(IllegalArgumentException.class)
                .expectNoEvents();
    }

    // ---------------------------------------------- transitions autorisées
    @Test
    void pendingToExecuted() {
        fixture.given(created())
                .when(new ExecuteTransferCommand("t1"))
                .expectEvents(new TransferExecutedEvent("t1"));
    }

    @Test
    void pendingToRejected() {
        fixture.given(created())
                .when(new RejectTransferCommand("t1", "Compte bloqué"))
                .expectEvents(new TransferRejectedEvent("t1", "Compte bloqué"));
    }

    @Test
    void pendingToCanceled() {
        fixture.given(created())
                .when(new CancelTransferCommand("t1"))
                .expectEvents(new TransferCanceledEvent("t1"));
    }

    // ---------------------------------------------- transitions interdites
    @Test
    void executedCannotBeCanceled() {
        fixture.given(created(), new TransferExecutedEvent("t1"))
                .when(new CancelTransferCommand("t1"))
                .expectException(IllegalStateException.class)
                .expectNoEvents();
    }

    @Test
    void executedCannotBeRejected() {
        fixture.given(created(), new TransferExecutedEvent("t1"))
                .when(new RejectTransferCommand("t1", "x"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void canceledCannotBeExecuted() {
        fixture.given(created(), new TransferCanceledEvent("t1"))
                .when(new ExecuteTransferCommand("t1"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void rejectedCannotBeExecuted() {
        fixture.given(created(), new TransferRejectedEvent("t1", "x"))
                .when(new ExecuteTransferCommand("t1"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void executedCannotBeExecutedTwice() {
        fixture.given(created(), new TransferExecutedEvent("t1"))
                .when(new ExecuteTransferCommand("t1"))
                .expectException(IllegalStateException.class);
    }

    @Test
    void statusMachineTable() {
        assertTrue(TransferStatus.PENDING.canTransitionTo(TransferStatus.EXECUTED));
        assertTrue(TransferStatus.PENDING.canTransitionTo(TransferStatus.REJECTED));
        assertTrue(TransferStatus.PENDING.canTransitionTo(TransferStatus.CANCELED));
        assertFalse(TransferStatus.EXECUTED.canTransitionTo(TransferStatus.PENDING));
        assertFalse(TransferStatus.REJECTED.canTransitionTo(TransferStatus.EXECUTED));
        assertFalse(TransferStatus.CANCELED.canTransitionTo(TransferStatus.EXECUTED));
    }
}
