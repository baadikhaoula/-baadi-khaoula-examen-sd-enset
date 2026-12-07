package ma.khaoulabaadi.beneficiaryservice.query.repositories;

import ma.enset.bank.beneficiary.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}
