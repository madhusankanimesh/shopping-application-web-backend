package com.example.virtual_city.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ShopDTO {

    private String shopName;
    private String address;
    private String category;
    private String district;
    private String area;
    private String shopType;
    private boolean deliveryAvailable;
    private String description;

    // Media
    private List<String> shopImages;
    private List<String> registrationDocuments;

    // Registration details
    private String registrationNumber;
    private String taxNumber;
    private boolean vatRegistered;
    private String registrationType;

    // Payment options
    private boolean cashOnDelivery;
    private boolean onlinePayment;
    private boolean mobilePayment;

    // Display metadata
    private double rating;
    private int reviews;
    private Map<Integer, Integer> ratingBreakdown;
    private double balance;


    // ⚠️ Note: @Data from Lombok auto-generates all getters/setters, equals/hashCode/toString
}
