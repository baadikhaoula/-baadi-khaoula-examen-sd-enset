package ma.enset.bank.transfer.query.controllers;

import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.query.entities.Transfer;
import ma.enset.bank.transfer.query.queries.GetAllTransfersQuery;
import ma.enset.bank.transfer.query.queries.GetTransferByIdQuery;
import ma.enset.bank.transfer.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.bank.transfer.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/transfers")
public class TransferQueryController {

    private final QueryGateway queryGateway;

    public TransferQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Transfer>> all() {
        return queryGateway.query(new GetAllTransfersQuery(), ResponseTypes.multipleInstancesOf(Transfer.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Transfer> byId(@PathVariable String id) {
        return queryGateway.query(new GetTransferByIdQuery(id), ResponseTypes.instanceOf(Transfer.class));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> byBeneficiary(@PathVariable String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class));
    }

    @GetMapping("/status/{status}")
    public CompletableFuture<List<Transfer>> byStatus(@PathVariable TransferStatus status) {
        return queryGateway.query(new GetTransfersByStatusQuery(status),
                ResponseTypes.multipleInstancesOf(Transfer.class));
    }
}
