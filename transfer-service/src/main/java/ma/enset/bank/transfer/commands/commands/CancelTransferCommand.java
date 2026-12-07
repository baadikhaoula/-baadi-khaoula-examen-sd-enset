package ma.enset.bank.transfer.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class CancelTransferCommand {
    @TargetAggregateIdentifier
    private String id;
}
