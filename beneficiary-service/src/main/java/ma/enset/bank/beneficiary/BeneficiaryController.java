package ma.enset.bank.beneficiary;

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
public class BeneficiaryController {
    public record Body(String nom, String prenom, String rib, Api.PersonType type) {
    }

    private final CommandGateway commands;
    private final QueryGateway queries;
    private final EventStore events;

    public BeneficiaryController(CommandGateway commands, QueryGateway queries, EventStore events) {
        this.commands = commands;
        this.queries = queries;
        this.events = events;
    }

    @PostMapping("/commands/beneficiaries")
    public CompletableFuture<String> create(@RequestBody Body b) {
        return commands
                .send(new Api.CreateBeneficiary(UUID.randomUUID().toString(), b.nom(), b.prenom(), b.rib(), b.type()));
    }

    @PutMapping("/commands/beneficiaries/{id}")
    public CompletableFuture<Void> update(@PathVariable String id, @RequestBody Body b) {
        return commands.send(new Api.UpdateBeneficiary(id, b.nom(), b.prenom(), b.rib(), b.type()));
    }

    @DeleteMapping("/commands/beneficiaries/{id}")
    public CompletableFuture<Void> delete(@PathVariable String id) {
        return commands.send(new Api.DeleteBeneficiary(id));
    }

    @GetMapping("/commands/beneficiaries/{id}/events")
    public List<Object> history(@PathVariable String id) {
        return events.readEvents(id).asStream().map(m -> (Object) m.getPayload()).toList();
    }

    @GetMapping("/queries/beneficiaries")
    public CompletableFuture<List<Beneficiary>> all(@RequestParam(defaultValue = "100") int limit) {
        return queries.query(new Api.GetAllBeneficiaries(limit),
                ResponseTypes.instanceOf(Api.BeneficiaryList.class)).thenApply(Api.BeneficiaryList::items);
    }

    @GetMapping("/queries/beneficiaries/search")
    public CompletableFuture<List<Beneficiary>> search(@RequestParam String name) {
        return queries.query(new Api.SearchBeneficiaries(name),
                ResponseTypes.instanceOf(Api.BeneficiaryList.class)).thenApply(Api.BeneficiaryList::items);
    }

    @GetMapping("/queries/beneficiaries/{id}")
    public CompletableFuture<Beneficiary> byId(@PathVariable String id) {
        return queries.query(new Api.GetBeneficiary(id), ResponseTypes.instanceOf(Beneficiary.class));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> error(Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }
}