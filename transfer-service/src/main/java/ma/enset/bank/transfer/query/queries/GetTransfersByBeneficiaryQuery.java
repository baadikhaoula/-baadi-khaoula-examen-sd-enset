package ma.enset.bank.transfer.query.queries;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GetTransfersByBeneficiaryQuery {
    private String beneficiaryId;
}
