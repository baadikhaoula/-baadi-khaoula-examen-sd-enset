package ma.khaoulabaadi.beneficiaryservice.mcp;

import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import ma.enset.bank.beneficiary.query.queries.GetAllBeneficiariesQuery;
import ma.enset.bank.beneficiary.query.queries.GetBeneficiaryByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP exposés au chatbot : uniquement la partie LECTURE (Query side). */
@Component
public class BeneficiaryMcpTools {

    private final QueryGateway queryGateway;

    public BeneficiaryMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne la liste de tous les bénéficiaires (id, nom, prénom, RIB, type de personne PHYSIQUE ou MORALE)")
    public List<Beneficiary> listBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(),
                ResponseTypes.multipleInstancesOf(Beneficiary.class)).join();
    }

    @Tool(description = "Retourne un bénéficiaire à partir de son identifiant")
    public Beneficiary getBeneficiary(@ToolParam(description = "Identifiant du bénéficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id),
                ResponseTypes.instanceOf(Beneficiary.class)).join();
    }
}
