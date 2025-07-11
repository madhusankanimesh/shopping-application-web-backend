package com.example.virtual_city.model;


import jakarta.persistence.*;

@Entity
@Table(name="order_delivery")
public class OrderDelivery {
    @Id @GeneratedValue private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="order_id")
    private Order order;

    // delivery address snapshot
    private String street;
    private String area;
    private String district;
    private String postalCode;
    private String country;

    // contact
    private String contactName;
    private String contactPhone;

    // ─── Getters / setters ─────────────────────────────────────────────────

    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    // … similarly for area, district, postalCode, country …

    public String getContactName() { return contactName; }
    public void setContactName(String contactName) { this.contactName = contactName; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public void setId(Long id) {
        this.id = id;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}
