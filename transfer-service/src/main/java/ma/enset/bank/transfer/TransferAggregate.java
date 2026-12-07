package ma.enset.bank.transfer;

import static ma.enset.bank.transfer.Api.TransferStatus.*;
import static org.axonframework.modelling.command.AggregateLifecycle.apply;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class TransferAggregate {
    private static final BigDecimal MIN_AMOUNT = BigDecimal.valueOf(100);

    private static final Map<Api.TransferStatus, Set<Api.TransferStatus>> NEXT = Map.of(PENDING,
            EnumSet.of(EXECUTED, REJECTED, CANCELED));

    @AggregateIdentifier
    private String id;
    private Api.TransferStatus status;
    private Api.TransferType type;

    protected TransferAggregate() {
    }

    @CommandHandler
    public TransferAggregate(Api.CreateTransfer c) {
        if (c.beneficiaryId() == null || c.beneficiaryId().isBlank())
            throw new IllegalArgumentException("beneficiaryId is required");
        if (c.sourceRib() == null || !c.sourceRib().matches("\\d{24}"))
            throw new IllegalArgumentException("sourceRib must have 24 digits");
        if (c.type() == null)
            throw new IllegalArgumentException("type is required (NORMAL or INSTANT)");
        if (c.amount() == null || c.amount().compareTo(MIN_AMOUNT) <= 0)
            throw new IllegalArgumentException("amount must be strictly greater than 100 DH");
        if (balanceOf(c.sourceRib()).compareTo(c.amount()) < 0)
            throw new IllegalStateException("insufficient balance on account " + c.sourceRib());
        apply(new Api.TransferCreated(c.id(), c.beneficiaryId(), c.sourceRib(), c.amount(), c.description(),
                LocalDate.now().toString(), c.type()));
    }

    @CommandHandler
    public void handle(Api.ChangeTransferStatus c) {
        if (!NEXT.getOrDefault(status, Set.of()).contains(c.status()))
            throw new IllegalStateException(status + " -> " + c.status() + " is not allowed");
        if (c.status() == CANCELED && type == Api.TransferType.INSTANT)
            throw new IllegalStateException("an INSTANT transfer cannot be canceled");
        apply(new Api.TransferStatusChanged(c.id(), status, c.status()));
    }

    @EventSourcingHandler
    protected void on(Api.TransferCreated e) {
        this.id = e.id();
        this.status = PENDING;
        this.type = e.type();
    }

    @EventSourcingHandler
    protected void on(Api.TransferStatusChanged e) {
        this.status = e.to();
    }

    private static BigDecimal balanceOf(String rib) {
        return BigDecimal.valueOf(1000L * (1 + Character.digit(rib.charAt(rib.length() - 1), 10)));
    }
}