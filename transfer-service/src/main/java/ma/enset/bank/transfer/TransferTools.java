package ma.enset.bank.transfer;

import java.util.List;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class TransferTools {
    private final QueryGateway queries;

    public TransferTools(QueryGateway queries) {
        this.queries = queries;
    }

    @Tool(description = "List all transfers (id, beneficiaryId, sourceRib, amount in DH, description, date, type, status)")
    public List<Transfer> listTransfers() {
        return queries.query(new Api.GetAllTransfers(100), ResponseTypes.instanceOf(Api.TransferList.class)).join()
                .items();
    }

    @Tool(description = "Get one transfer by its id")
    public Transfer getTransfer(@ToolParam(description = "transfer id") String id) {
        return queries.query(new Api.GetTransfer(id), ResponseTypes.instanceOf(Transfer.class)).join();
    }

    @Tool(description = "List the transfers made to one beneficiary")
    public List<Transfer> transfersByBeneficiary(@ToolParam(description = "beneficiary id") String beneficiaryId) {
        return queries.query(new Api.GetTransfersByBeneficiary(beneficiaryId),
                ResponseTypes.instanceOf(Api.TransferList.class)).join().items();
    }

    @Tool(description = "List the transfers in a given status")
    public List<Transfer> transfersByStatus(
            @ToolParam(description = "PENDING, EXECUTED, REJECTED or CANCELED") Api.TransferStatus status) {
        return queries.query(new Api.GetTransfersByStatus(status), ResponseTypes.instanceOf(Api.TransferList.class))
                .join().items();
    }
}