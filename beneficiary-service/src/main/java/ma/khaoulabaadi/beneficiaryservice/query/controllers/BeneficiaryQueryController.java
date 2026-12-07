package ma.khaoulabaadi.beneficiaryservice.query.controllers;

import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.beneficiary.query.queries.GetAllBeneficiariesQuery;
import ma.enset.bank.beneficiary.query.queries.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/queries/beneficiaries")
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    public BeneficiaryQueryController(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @GetMapping("/all")
    public CompletableFuture<List<Beneficiary>> all() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class));
    }

    @GetMapping("/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(Beneficiary.class));
    }
}
