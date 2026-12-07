package ma.khaoulabaadi.beneficiaryservice.commands.dtos;

import ma.khaoulabaadi.beneficiaryservice.enums.PersonType;
public record CreateBeneficiaryRequestDTO(String nom, String prenom, String rib, PersonType personType) {
}
