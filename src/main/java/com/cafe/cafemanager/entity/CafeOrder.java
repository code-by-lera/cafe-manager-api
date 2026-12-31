package com.cafe.cafemanager.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class CafeOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id")
    private Client client;

    @Column(name = "customer_name", nullable = false, length = 120)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.NEW;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount_percent", nullable = false)
    private int discountPercent = 0;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLine> lines = new ArrayList<>();

    protected CafeOrder(){
    }

    public CafeOrder(String customerName, Client client){
        setCustomerName(customerName);
        this.client = client;
    }

    @PrePersist
    protected void onCreate(){
        if (createdAt == null) {
            createdAt = OffsetDateTime.now();
        }
    }

    public void addLine(MenuItem menuItem, int quantity){
        if (this.status == OrderStatus.PREPARED){
            throw new IllegalStateException("Cannot modify a PREPARED order");
        }
        if (menuItem == null){
            throw new IllegalArgumentException("Menu item cannot be null");
        }
        if (!menuItem.isAvailable()){
            throw new IllegalArgumentException("Menu item is not available");
        }
        if (quantity <= 0){
            throw new IllegalArgumentException("Quantity must be positive");
        }

        for(OrderLine line : lines){
            if(line.getMenuItem().getId() != null && line.getMenuItem().getId().equals(menuItem.getId())) {
                line.setQuantity(line.getQuantity() + quantity);
                recalculateTotals();
                return;
            }
        }

        OrderLine line = new OrderLine(this, menuItem, quantity, menuItem.getPrice());
        lines.add(line);
        recalculateTotals();
    }

    public void recalculateTotals(){
        BigDecimal sub = BigDecimal.ZERO;
        for(OrderLine line : lines){
            sub = sub.add(line.getLineTotal());
        }
        this.subtotal = sub.setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountMultiplier = BigDecimal.valueOf(100 - this.discountPercent)
                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            this.total = this.subtotal.multiply(discountMultiplier).setScale(2, RoundingMode.HALF_UP);
    }

    public void advanceStatus() {
        if (this.status == OrderStatus.NEW) {
            this.status = OrderStatus.PREPARING;
        } else if (this.status == OrderStatus.PREPARING) {
            this.status = OrderStatus.PREPARED;
        } else {
            throw new IllegalStateException("The order is already in its final status");
        }
    }

    public Long getId(){
        return id;
    }

    public Client getClient(){
        return client;
    }

    public void setClient(Client client){
        this.client = client;
    }

    public String getCustomerName(){
        return customerName;
    }

    public void setCustomerName(String customerName){
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name cannot be null or blank");
        }
        this.customerName = customerName.trim();
    }

    public OrderStatus getStatus(){
        return status;
    }

    public void setStatus(OrderStatus status){
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }

    public BigDecimal getSubtotal(){
        return subtotal;
    }

    public int getDiscountPercent(){
        return discountPercent;
    }

    public void setDiscountPercent(int discountPercent) {
        if (discountPercent < 0 || discountPercent > 100) {
            throw new IllegalArgumentException("Discount percent must be between 0 and 100");
        }
        this.discountPercent = discountPercent;
        recalculateTotals();
    }

    public BigDecimal getTotal(){
        return total;
    }

    public OffsetDateTime getCreatedAt(){
        return createdAt;
    }

    public List<OrderLine> getLines() {
        return lines;
    }
}
