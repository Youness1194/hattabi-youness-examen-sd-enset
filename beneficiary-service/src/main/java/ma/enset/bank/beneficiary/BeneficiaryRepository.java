package ma.enset.bank.beneficiary;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
    List<Beneficiary> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);
}