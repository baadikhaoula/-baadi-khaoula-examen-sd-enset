package ma.enset.bank.transfer.mcp;

import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.query.entities.Transfer;
import ma.enset.bank.transfer.query.queries.GetAllTransfersQuery;
import ma.enset.bank.transfer.query.queries.GetTransferByIdQuery;
import ma.enset.bank.transfer.query.queries.GetTransfersByBeneficiaryQuery;
import ma.enset.bank.transfer.query.queries.GetTransfersByStatusQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP exposés au chatbot : uniquement la partie LECTURE (Query side). */
@Component
public class TransferMcpTools {

    private final QueryGateway queryGateway;

    public TransferMcpTools(QueryGateway queryGateway) {
        this.queryGateway = queryGateway;
    }

    @Tool(description = "Retourne tous les virements (id, bénéficiaire, RIB débité, montant en DH, description, date, type NORMAL/INSTANTANE, état PENDING/EXECUTED/REJECTED/CANCELED)")
    public List<Transfer> listTransfers() {
        return queryGateway.query(new GetAllTransfersQuery(),
                ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne un virement à partir de son identifiant")
    public Transfer getTransfer(@ToolParam(description = "Identifiant du virement") String id) {
        return queryGateway.query(new GetTransferByIdQuery(id),
                ResponseTypes.instanceOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne les virements effectués vers un bénéficiaire donné")
    public List<Transfer> listTransfersByBeneficiary(
            @ToolParam(description = "Identifiant du bénéficiaire") String beneficiaryId) {
        return queryGateway.query(new GetTransfersByBeneficiaryQuery(beneficiaryId),
                ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }

    @Tool(description = "Retourne les virements dans un état donné : PENDING, EXECUTED, REJECTED ou CANCELED")
    public List<Transfer> listTransfersByStatus(
            @ToolParam(description = "État du virement : PENDING, EXECUTED, REJECTED ou CANCELED") String status) {
        return queryGateway.query(new GetTransfersByStatusQuery(TransferStatus.valueOf(status.toUpperCase())),
                ResponseTypes.multipleInstancesOf(Transfer.class)).join();
    }
}
