package ma.khaoulabaadi.beneficiaryservice.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.bank.beneficiary.enums.PersonType;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class BeneficiaryCreatedEvent {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType personType;
}
