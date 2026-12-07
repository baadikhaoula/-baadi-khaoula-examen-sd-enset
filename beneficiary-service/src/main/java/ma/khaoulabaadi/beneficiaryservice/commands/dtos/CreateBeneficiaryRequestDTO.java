package ma.khaoulabaadi.beneficiaryservice.commands.dtos;

import ma.enset.bank.beneficiary.enums.PersonType;

public record CreateBeneficiaryRequestDTO(String nom, String prenom, String rib, PersonType personType) {
}
