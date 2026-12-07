package ma.enset.bank.transfer.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.bank.transfer.enums.TransferStatus;

@Getter
@AllArgsConstructor
public class GetTransfersByStatusQuery {
    private TransferStatus status;
}
