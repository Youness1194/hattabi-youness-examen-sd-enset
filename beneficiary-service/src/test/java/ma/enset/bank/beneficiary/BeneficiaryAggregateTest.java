package ma.enset.bank.beneficiary;

import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.Test;

class BeneficiaryAggregateTest {
    private final FixtureConfiguration<BeneficiaryAggregate> fx = new AggregateTestFixture<>(
            BeneficiaryAggregate.class);
    private static final String GOOD = "011180000001234567890140";

    @Test
    void validBeneficiaryEmitsCreatedEvent() {
        fx.givenNoPriorActivity()
                .when(new Api.CreateBeneficiary("b1", "Alaoui", "Sara", GOOD, Api.PersonType.PHYSIQUE))
                .expectEvents(new Api.BeneficiaryCreated("b1", "Alaoui", "Sara", GOOD, Api.PersonType.PHYSIQUE));
    }

    @Test
    void invalidRibIsRejected() {
        fx.givenNoPriorActivity()
                .when(new Api.CreateBeneficiary("b1", "Alaoui", "Sara", "011180000001234567890141",
                        Api.PersonType.PHYSIQUE))
                .expectException(IllegalArgumentException.class)
                .expectExceptionMessage("invalid RIB");
    }

    @Test
    void companyDoesNotNeedAFirstName() {
        fx.givenNoPriorActivity()
                .when(new Api.CreateBeneficiary("b2", "ACME SARL", null, GOOD, Api.PersonType.MORALE))
                .expectSuccessfulHandlerExecution();
    }
}