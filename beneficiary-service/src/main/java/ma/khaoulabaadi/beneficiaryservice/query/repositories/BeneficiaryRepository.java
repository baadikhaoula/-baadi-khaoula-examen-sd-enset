package ma.khaoulabaadi.beneficiaryservice.query.repositories;

import ma.khaoulabaadi.beneficiaryservice.query.entities.Beneficiary;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, String> {
}
