package com.cafe.cafemanager.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "loyalty_code", nullable = false, unique = true, length = 20)
    private String loyaltyCode;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 120)
    private String phone;

    @Column(name = "orders_count", nullable = false)
    private int ordersCount = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "client")
    private List<CafeOrder> orders = new ArrayList<>();

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    protected Client(){
    }

    public Client(String loyaltyCode, String name, String phone){
        setLoyaltyCode(loyaltyCode);
        setName(name);
        setPhone(phone);
    }

    @PrePersist
    protected void onCreate(){
        if(createdAt == null){
            createdAt = OffsetDateTime.now();
        }
    }

    public Long getId(){
        return id;
    }

    public String getLoyaltyCode(){
        return loyaltyCode;
    }

    public void setLoyaltyCode(String loyaltyCode){
        if(loyaltyCode == null || loyaltyCode.isBlank()){
            throw new IllegalArgumentException("Loyalty code cannot be null or blank");
        }
        this.loyaltyCode = loyaltyCode.trim().toUpperCase();
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Client name cannot be null or blank");
        }
        this.name = name;
    }

    public String getPhone(){
        return phone;
    }

    public void setPhone(String phone){
        this.phone = (phone == null || phone.isBlank()) ? null : phone.trim();
    }

    public int getOrdersCount(){
        return ordersCount;
    }

    public void setOrdersCount(int ordersCount){
        if (ordersCount < 0) {
            throw new IllegalArgumentException("Orders count cannot be negative");
        }
        this.ordersCount = ordersCount;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public List<CafeOrder> getOrders() {
        return orders;
    }

    public List<Review> getReviews() {
        return reviews;
    }
}
