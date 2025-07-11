package com.example.virtual_city.dto;


import com.example.virtual_city.model.PaymentMethod;

public class PaymentDTO {
    private PaymentMethod method;
    // (you could add card details, wallet ID, etc.)
    // getters/setters…

    public PaymentMethod getMethod() {
        return method;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }
}
