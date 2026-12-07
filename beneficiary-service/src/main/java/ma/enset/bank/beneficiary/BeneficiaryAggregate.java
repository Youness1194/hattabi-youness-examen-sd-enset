package ma.enset.bank.beneficiary;

import static org.axonframework.modelling.command.AggregateLifecycle.apply;
import static org.axonframework.modelling.command.AggregateLifecycle.markDeleted;

import java.math.BigInteger;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String id;

    protected BeneficiaryAggregate() {
    } // required by Axon

    @CommandHandler
    public BeneficiaryAggregate(Api.CreateBeneficiary c) {
        check(c.nom(), c.prenom(), c.rib(), c.type());
        apply(new Api.BeneficiaryCreated(c.id(), c.nom(), c.prenom(), c.rib(), c.type()));
    }

    @CommandHandler
    public void handle(Api.UpdateBeneficiary c) {
        check(c.nom(), c.prenom(), c.rib(), c.type());
        apply(new Api.BeneficiaryUpdated(c.id(), c.nom(), c.prenom(), c.rib(), c.type()));
    }

    @CommandHandler
    public void handle(Api.DeleteBeneficiary c) {
        apply(new Api.BeneficiaryDeleted(c.id()));
    }

    @EventSourcingHandler
    protected void on(Api.BeneficiaryCreated e) {
        this.id = e.id();
    }

    @EventSourcingHandler
    protected void on(Api.BeneficiaryDeleted e) {
        markDeleted();
    }

    private static void check(String nom, String prenom, String rib, Api.PersonType type) {
        if (blank(nom))
            throw new IllegalArgumentException("nom is required");
        if (type == null)
            throw new IllegalArgumentException("type is required (PHYSIQUE or MORALE)");
        if (type == Api.PersonType.PHYSIQUE && blank(prenom))
            throw new IllegalArgumentException("prenom is required for a PHYSIQUE person");
        if (!ribServiceSaysValid(rib))
            throw new IllegalArgumentException("invalid RIB: " + rib);
    }

    private static boolean ribServiceSaysValid(String rib) {
        return rib != null && rib.matches("\\d{24}") && new BigInteger(rib).mod(BigInteger.valueOf(97)).signum() == 0;
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}