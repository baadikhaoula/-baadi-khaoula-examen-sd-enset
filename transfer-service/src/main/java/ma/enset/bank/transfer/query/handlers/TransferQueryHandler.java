package ma.enset.bank.transfer.query.handlers;

import ma.enset.bank.transfer.query.entities.Transfer;
import ma.enset.bank.transfer.query.queries.GetAllTransfersQuery;
import ma.enset.bank.transfer.query.queries.GetTransferByIdQuery;
import ma.enset.bank.transfer.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.bank.transfer.query.queries.GetTransfersByStatusQuery;
import ma.enset.bank.transfer.query.repositories.TransferRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferQueryHandler {

    private final TransferRepository repository;

    public TransferQueryHandler(TransferRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<Transfer> on(GetAllTransfersQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Transfer on(GetTransferByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.getBeneficiaryId());
    }

    @QueryHandler
    public List<Transfer> on(GetTransfersByStatusQuery query) {
        return repository.findByStatus(query.getStatus());
    }
}
