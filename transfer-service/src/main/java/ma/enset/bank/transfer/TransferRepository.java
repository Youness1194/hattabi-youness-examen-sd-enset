package ma.enset.bank.transfer;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);

    List<Transfer> findByStatus(Api.TransferStatus status);
}