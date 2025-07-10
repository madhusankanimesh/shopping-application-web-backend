package com.example.virtual_city.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ShopPaymentSetupDTO {

    @NotBlank(message = "Shop ID is required")
    @Size(min = 5, message = "Shop ID must be at least 5 characters")
    private String shopId;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Owner name is required")
    private String ownerName;

    @NotBlank(message = "Business name is required")
    private String businessName;
}
