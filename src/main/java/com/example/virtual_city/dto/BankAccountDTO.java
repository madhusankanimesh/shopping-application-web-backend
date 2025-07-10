package com.example.virtual_city.dto;

import com.example.virtual_city.model.BankAccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BankAccountDTO {

    @NotBlank(message = "Account holder name is required")
    private String accountHolderName;

    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "^[0-9]{8,16}$", message = "Account number must be 8-16 digits")
    private String accountNumber;

    @NotBlank(message = "Bank name is required")
    private String bankName;

    private String branchNumber;
    private String branchCode;

    @NotNull(message = "Bank account type is required")
    private BankAccountType type;
}
