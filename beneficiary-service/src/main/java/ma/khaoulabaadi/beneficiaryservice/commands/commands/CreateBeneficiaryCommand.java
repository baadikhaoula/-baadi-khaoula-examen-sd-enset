package ma.khaoulabaadi.beneficiaryservice.commands.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.bank.beneficiary.enums.PersonType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class CreateBeneficiaryCommand {
    @TargetAggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType personType;
}
