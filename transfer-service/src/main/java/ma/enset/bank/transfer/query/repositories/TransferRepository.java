package ma.enset.bank.transfer.query.repositories;

import ma.enset.bank.transfer.enums.TransferStatus;
import ma.enset.bank.transfer.query.entities.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByBeneficiaryId(String beneficiaryId);

    List<Transfer> findByStatus(TransferStatus status);
}
