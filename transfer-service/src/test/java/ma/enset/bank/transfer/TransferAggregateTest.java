package ma.enset.bank.transfer;

import static ma.enset.bank.transfer.Api.TransferStatus.*;

import java.math.BigDecimal;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.Test;

class TransferAggregateTest {
    private final FixtureConfiguration<TransferAggregate> fx = new AggregateTestFixture<>(TransferAggregate.class);
    private static final String RICH = "000000000000000000000009", POOR = "000000000000000000000000";

    private Api.TransferCreated created(Api.TransferType t) {
        return new Api.TransferCreated("t1", "b1", RICH, new BigDecimal("500"), "loyer", "2026-12-07", t);
    }

    private Api.CreateTransfer create(String rib, String amount) {
        return new Api.CreateTransfer("t1", "b1", rib, new BigDecimal(amount), "x", Api.TransferType.NORMAL);
    }

    @Test
    void amountMustBeStrictlyAbove100() {
        fx.givenNoPriorActivity().when(create(RICH, "100"))
                .expectException(IllegalArgumentException.class).expectExceptionMessage("strictly greater than 100");
    }

    @Test
    void balanceMustCoverTheAmount() {
        fx.givenNoPriorActivity().when(create(POOR, "1000.01"))
                .expectException(IllegalStateException.class).expectExceptionMessage("insufficient balance");
    }

    @Test
    void validTransferIsAccepted() {
        fx.givenNoPriorActivity().when(create(RICH, "500")).expectSuccessfulHandlerExecution();
    }

    @Test
    void pendingCanBeExecuted() {
        fx.given(created(Api.TransferType.NORMAL)).when(new Api.ChangeTransferStatus("t1", EXECUTED))
                .expectEvents(new Api.TransferStatusChanged("t1", PENDING, EXECUTED));
    }

    @Test
    void executedIsFinal() {
        fx.given(created(Api.TransferType.NORMAL), new Api.TransferStatusChanged("t1", PENDING, EXECUTED))
                .when(new Api.ChangeTransferStatus("t1", CANCELED))
                .expectException(IllegalStateException.class).expectExceptionMessage("is not allowed");
    }

    @Test
    void rejectedCannotBeExecuted() {
        fx.given(created(Api.TransferType.NORMAL), new Api.TransferStatusChanged("t1", PENDING, REJECTED))
                .when(new Api.ChangeTransferStatus("t1", EXECUTED)).expectException(IllegalStateException.class);
    }

    @Test
    void instantTransferCannotBeCanceled() {
        fx.given(created(Api.TransferType.INSTANT)).when(new Api.ChangeTransferStatus("t1", CANCELED))
                .expectException(IllegalStateException.class).expectExceptionMessage("INSTANT");
    }
}