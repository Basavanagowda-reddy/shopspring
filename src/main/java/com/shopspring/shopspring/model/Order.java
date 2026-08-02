package com.shopspring.shopspring.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
	
	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	// ── Order Status Enum ──────────────────────────────────────────────
    // Tracks the full lifecycle of an order
    public enum Status {
        PENDING,    // order placed, not yet confirmed
        CONFIRMED,  // admin confirmed the order
        SHIPPED,    // order is on the way
        DELIVERED,  // customer received the order
        CANCELLED   // order was cancelled
    }
    
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.PENDING; // new orders start as PENDING
 
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;
 
    @Column(name = "shipping_address", nullable = false, length = 500)
    private String shippingAddress;
 
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;
    
    // ── Relationships ──────────────────────────────────────────────────
    // MANY orders → ONE user (the person who placed the order)
 
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id",nullable =false)
    private User user;
    
    // ONE order → MANY items (the products in the basket)
    // orphanRemoval = true: if item removed from list, delete it from DB
    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<OrderItem> items=new ArrayList<OrderItem>();
    
    @PrePersist
    public void prePersist() {
        this.orderDate = LocalDateTime.now();
    }
    
}