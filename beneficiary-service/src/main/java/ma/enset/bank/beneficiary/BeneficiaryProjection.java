package ma.enset.bank.beneficiary;

import java.util.List;
import java.util.NoSuchElementException;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("beneficiary-projection")
public class BeneficiaryProjection {
    private final BeneficiaryRepository repo;

    public BeneficiaryProjection(BeneficiaryRepository repo) {
        this.repo = repo;
    }

    @EventHandler
    public void on(Api.BeneficiaryCreated e) {
        repo.save(new Beneficiary(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @EventHandler
    public void on(Api.BeneficiaryUpdated e) {
        repo.save(new Beneficiary(e.id(), e.nom(), e.prenom(), e.rib(), e.type()));
    }

    @EventHandler
    public void on(Api.BeneficiaryDeleted e) {
        repo.deleteById(e.id());
    }

    @QueryHandler
    public Api.BeneficiaryList handle(Api.GetAllBeneficiaries q) {
        return new Api.BeneficiaryList(repo.findAll().stream().limit(q.limit()).toList());
    }

    @QueryHandler
    public Beneficiary handle(Api.GetBeneficiary q) {
        return repo.findById(q.id()).orElseThrow(() -> new NoSuchElementException("beneficiary not found: " + q.id()));
    }

    @QueryHandler
    public Api.BeneficiaryList handle(Api.SearchBeneficiaries q) {
        return new Api.BeneficiaryList(
                repo.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(q.name(), q.name()));
    }
}