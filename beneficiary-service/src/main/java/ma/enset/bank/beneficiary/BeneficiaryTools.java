package ma.enset.bank.beneficiary;

import java.util.List;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class BeneficiaryTools {
    private final QueryGateway queries;

    public BeneficiaryTools(QueryGateway queries) {
        this.queries = queries;
    }

    @Tool(description = "List all beneficiaries (id, nom, prenom, rib, type PHYSIQUE or MORALE)")
    public List<Beneficiary> listBeneficiaries() {
        return queries.query(new Api.GetAllBeneficiaries(100),
                ResponseTypes.instanceOf(Api.BeneficiaryList.class)).join().items();
    }

    @Tool(description = "Find beneficiaries whose last name or first name contains the given text")
    public List<Beneficiary> searchBeneficiaries(@ToolParam(description = "part of a name") String name) {
        return queries.query(new Api.SearchBeneficiaries(name),
                ResponseTypes.instanceOf(Api.BeneficiaryList.class)).join().items();
    }

    @Tool(description = "Get one beneficiary by its id")
    public Beneficiary getBeneficiary(@ToolParam(description = "beneficiary id") String id) {
        return queries.query(new Api.GetBeneficiary(id), ResponseTypes.instanceOf(Beneficiary.class)).join();
    }
}