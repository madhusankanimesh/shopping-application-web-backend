package com.example.virtual_city.dto;

import lombok.Data;

@Data
public class BankDetailsDTO {
    private String bankName;
    private String bankCode;
    private String branchName;
    private String accountHolderName;
    private String accountNumber;
}
