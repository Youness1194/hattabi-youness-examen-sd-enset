package ma.enset.bank.beneficiary;

import java.util.List;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class Api {
    private Api() {
    }

    public enum PersonType {
        PHYSIQUE, MORALE
    }

    public record CreateBeneficiary(@TargetAggregateIdentifier String id, String nom, String prenom, String rib,
            PersonType type) {
    }

    public record UpdateBeneficiary(@TargetAggregateIdentifier String id, String nom, String prenom, String rib,
            PersonType type) {
    }

    public record DeleteBeneficiary(@TargetAggregateIdentifier String id) {
    }

    public record BeneficiaryCreated(String id, String nom, String prenom, String rib, PersonType type) {
    }

    public record BeneficiaryUpdated(String id, String nom, String prenom, String rib, PersonType type) {
    }

    public record BeneficiaryDeleted(String id) {
    }

    public record GetAllBeneficiaries(int limit) {
    }

    public record GetBeneficiary(String id) {
    }

    public record SearchBeneficiaries(String name) {
    }

    public record BeneficiaryList(List<Beneficiary> items) {
    }
}