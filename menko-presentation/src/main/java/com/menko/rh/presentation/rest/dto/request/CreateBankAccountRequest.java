package com.menko.rh.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateBankAccountRequest(
        @NotBlank(message = "Le nom de la banque est obligatoire")
        @Size(max = 150)
        String bankName,

        @NotBlank(message = "Le nom du titulaire est obligatoire")
        @Size(max = 150)
        String accountHolderName,

        @NotBlank(message = "Le numéro de compte est obligatoire")
        @Size(max = 50)
        String accountNumber,

        @Size(max = 50)
        String iban,

        @Size(max = 20)
        String swiftCode,

        @Size(max = 100)
        String bankBranch,

        boolean primary
) {}
