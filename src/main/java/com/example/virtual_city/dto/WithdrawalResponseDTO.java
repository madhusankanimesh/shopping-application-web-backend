package com.example.virtual_city.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class WithdrawalResponseDTO {
    private String reference;
    private String status;
    private BigDecimal amount;
    private String bankName;
    private LocalDateTime requestDate;
}
