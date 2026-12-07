package ma.khaoulabaadi.beneficiaryservice.query.handlers;

import lombok.extern.slf4j.Slf4j;
import ma.khaoulabaadi.beneficiaryservice.enums.PersonType;  //
import ma.khaoulabaadi.beneficiaryservice.events.BeneficiaryCreatedEvent;
import ma.khaoulabaadi.beneficiaryservice.query.entities.Beneficiary;
import ma.khaoulabaadi.beneficiaryservice.query.repositories.BeneficiaryRepository;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;

/** Projection : met à jour le modèle de lecture à partir des événements. */
@Slf4j
@Component
public class BeneficiaryEventHandler {

    private final BeneficiaryRepository repository;

    public BeneficiaryEventHandler(BeneficiaryRepository repository) {
        this.repository = repository;
    }

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        log.info("Query side : BeneficiaryCreatedEvent reçu pour {}", event.getId());
        repository.save(Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .personType(event.getPersonType())
                .build());
    }
}
