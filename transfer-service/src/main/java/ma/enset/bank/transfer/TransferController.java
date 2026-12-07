package ma.enset.bank.transfer;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class TransferController {
    public record Body(String beneficiaryId, String sourceRib, BigDecimal amount, String description,
            Api.TransferType type) {
    }

    private final CommandGateway commands;
    private final QueryGateway queries;
    private final EventStore events;

    public TransferController(CommandGateway commands, QueryGateway queries, EventStore events) {
        this.commands = commands;
        this.queries = queries;
        this.events = events;
    }

    @PostMapping("/commands/transfers")
    public CompletableFuture<String> create(@RequestBody Body b) {
        return commands.send(new Api.CreateTransfer(UUID.randomUUID().toString(), b.beneficiaryId(), b.sourceRib(),
                b.amount(), b.description(), b.type()));
    }

    @PutMapping("/commands/transfers/{id}/status/{status}")
    public CompletableFuture<Void> changeStatus(@PathVariable String id, @PathVariable Api.TransferStatus status) {
        return commands.send(new Api.ChangeTransferStatus(id, status));
    }

    @GetMapping("/commands/transfers/{id}/events")
    public List<Object> history(@PathVariable String id) {
        return events.readEvents(id).asStream().map(m -> (Object) m.getPayload()).toList();
    }

    @GetMapping("/queries/transfers")
    public CompletableFuture<List<Transfer>> all(@RequestParam(defaultValue = "100") int limit) {
        return queries.query(new Api.GetAllTransfers(limit), ResponseTypes.instanceOf(Api.TransferList.class))
                .thenApply(Api.TransferList::items);
    }

    @GetMapping("/queries/transfers/{id}")
    public CompletableFuture<Transfer> byId(@PathVariable String id) {
        return queries.query(new Api.GetTransfer(id), ResponseTypes.instanceOf(Transfer.class));
    }

    @GetMapping("/queries/transfers/by-beneficiary/{beneficiaryId}")
    public CompletableFuture<List<Transfer>> byBeneficiary(@PathVariable String beneficiaryId) {
        return queries.query(new Api.GetTransfersByBeneficiary(beneficiaryId),
                ResponseTypes.instanceOf(Api.TransferList.class))
                .thenApply(Api.TransferList::items);
    }

    @GetMapping("/queries/transfers/by-status/{status}")
    public CompletableFuture<List<Transfer>> byStatus(@PathVariable Api.TransferStatus status) {
        return queries.query(new Api.GetTransfersByStatus(status), ResponseTypes.instanceOf(Api.TransferList.class))
                .thenApply(Api.TransferList::items);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> error(Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}