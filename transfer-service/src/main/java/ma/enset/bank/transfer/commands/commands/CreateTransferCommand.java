package ma.enset.bank.transfer.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.bank.transfer.enums.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@AllArgsConstructor
public class CreateTransferCommand {
    @TargetAggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Date date;
    private TransferType type;
}
