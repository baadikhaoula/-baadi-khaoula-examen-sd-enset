package ma.enset.bank.transfer.commands.dtos;

import ma.enset.bank.transfer.enums.TransferType;

import java.math.BigDecimal;

public record CreateTransferRequestDTO(String beneficiaryId,
                                       String sourceRib,
                                       BigDecimal amount,
                                       String description,
                                       TransferType type) {
}
