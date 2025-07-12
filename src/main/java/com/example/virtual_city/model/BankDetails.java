package com.example.virtual_city.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bankName;
    private String bankCode;
    private String branchName;
    private String accountHolderName;
    private String accountNumber;

    @OneToOne
    @JoinColumn(name = "shop_id", unique = true)
    private Shop shop; // Enforce 1:1 relationship
}
