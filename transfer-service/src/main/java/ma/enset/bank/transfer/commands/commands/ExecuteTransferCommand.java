package ma.enset.bank.transfer.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class ExecuteTransferCommand {
    @TargetAggregateIdentifier
    private String id;
}
