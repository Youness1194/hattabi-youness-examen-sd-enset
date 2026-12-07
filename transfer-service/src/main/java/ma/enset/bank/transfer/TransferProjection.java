package ma.enset.bank.transfer;

import java.util.List;
import java.util.NoSuchElementException;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

@Component
@ProcessingGroup("transfer-projection")
public class TransferProjection {
    private final TransferRepository repo;

    public TransferProjection(TransferRepository repo) {
        this.repo = repo;
    }

    @EventHandler
    public void on(Api.TransferCreated e) {
        var t = new Transfer();
        t.id = e.id();
        t.beneficiaryId = e.beneficiaryId();
        t.sourceRib = e.sourceRib();
        t.amount = e.amount();
        t.description = e.description();
        t.date = e.date();
        t.type = e.type();
        t.status = Api.TransferStatus.PENDING;
        repo.save(t);
    }

    @EventHandler
    public void on(Api.TransferStatusChanged e) {
        repo.findById(e.id()).ifPresent(t -> {
            t.status = e.to();
            repo.save(t);
        });
    }

    @QueryHandler
    public Api.TransferList handle(Api.GetAllTransfers q) {
        return new Api.TransferList(repo.findAll().stream().limit(q.limit()).toList());
    }

    @QueryHandler
    public Transfer handle(Api.GetTransfer q) {
        return repo.findById(q.id()).orElseThrow(() -> new NoSuchElementException("transfer not found: " + q.id()));
    }

    @QueryHandler
    public Api.TransferList handle(Api.GetTransfersByBeneficiary q) {
        return new Api.TransferList(repo.findByBeneficiaryId(q.beneficiaryId()));
    }

    @QueryHandler
    public Api.TransferList handle(Api.GetTransfersByStatus q) {
        return new Api.TransferList(repo.findByStatus(q.status()));
    }
}