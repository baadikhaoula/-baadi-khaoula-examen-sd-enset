package ma.khaoulabaadi.beneficiaryservice.commands.aggregates;

import ma.enset.bank.beneficiary.commands.commands.CreateBeneficiaryCommand;
import ma.enset.bank.beneficiary.common.RibValidator;
import ma.enset.bank.beneficiary.enums.PersonType;
import ma.enset.bank.beneficiary.events.BeneficiaryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType personType;

    public BeneficiaryAggregate() {
        // requis par Axon
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        // ---- Règles métier ----
        if (isBlank(command.getNom())) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }
        if (isBlank(command.getPrenom())) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }
        if (command.getPersonType() == null) {
            throw new IllegalArgumentException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire");
        }
        if (!callRibValidationService(command.getRib())) {
            throw new IllegalArgumentException("RIB invalide : " + command.getRib());
        }

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom().trim(),
                command.getPrenom().trim(),
                command.getRib(),
                command.getPersonType()));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.personType = event.getPersonType();
    }

    /** Méthode privée qui simule la réponse du service REST de validation du RIB. */
    private boolean callRibValidationService(String rib) {
        return RibValidator.isValid(rib);
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
