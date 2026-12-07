package ma.khaoulabaadi.beneficiaryservice.query.handlers;

import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.beneficiary.query.queries.GetAllBeneficiariesQuery;
import ma.enset.bank.beneficiary.query.queries.GetBeneficiaryByIdQuery;
import ma.enset.bank.beneficiary.query.repositories.BeneficiaryRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeneficiaryQueryHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryQueryHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @QueryHandler
    public List<Beneficiary> on(GetAllBeneficiariesQuery query) {
        return repository.findAll();
    }

    @QueryHandler
    public Beneficiary on(GetBeneficiaryByIdQuery query) {
        return repository.findById(query.getId()).orElse(null);
    }
}
