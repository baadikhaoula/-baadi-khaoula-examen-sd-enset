package ma.enset.bank.transfer.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.enums.TransferType;

import java.math.BigDecimal;
import java.util.Date;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class TransferCreatedEvent {
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private BigDecimal amount;
    private String description;
    private Date date;
    private TransferType type;
    private TransferStatus status;
}
