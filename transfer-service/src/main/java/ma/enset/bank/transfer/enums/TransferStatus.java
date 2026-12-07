package ma.enset.bank.transfer.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * États d'un virement et transitions autorisées (machine à états) :
 *
 *   PENDING ──► EXECUTED
 *   PENDING ──► REJECTED
 *   PENDING ──► CANCELED
 *
 * EXECUTED, REJECTED et CANCELED sont des états finaux (aucune transition sortante).
 */
public enum TransferStatus {
    PENDING,
    EXECUTED,
    REJECTED,
    CANCELED;

    public Set<TransferStatus> allowedTargets() {
        return this == PENDING ? EnumSet.of(EXECUTED, REJECTED, CANCELED) : EnumSet.noneOf(TransferStatus.class);
    }

    public boolean canTransitionTo(TransferStatus target) {
        return allowedTargets().contains(target);
    }
}
