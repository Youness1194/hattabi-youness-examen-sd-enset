package ma.enset.bank.transfer;

import java.util.List;
import java.math.BigDecimal;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public final class Api {
    private Api() {
    }

    public enum TransferType {
        NORMAL, INSTANT
    }

    public enum TransferStatus {
        PENDING, EXECUTED, REJECTED, CANCELED
    }

    public record CreateTransfer(@TargetAggregateIdentifier String id, String beneficiaryId, String sourceRib,
            BigDecimal amount, String description, TransferType type) {
    }

    public record ChangeTransferStatus(@TargetAggregateIdentifier String id, TransferStatus status) {
    }

    public record TransferCreated(String id, String beneficiaryId, String sourceRib, BigDecimal amount,
            String description, String date, TransferType type) {
    }

    public record TransferStatusChanged(String id, TransferStatus from, TransferStatus to) {
    }

    public record GetAllTransfers(int limit) {
    }

    public record GetTransfer(String id) {
    }

    public record GetTransfersByBeneficiary(String beneficiaryId) {
    }

    public record GetTransfersByStatus(TransferStatus status) {
    }

    public record TransferList(List<Transfer> items) {
    }
}