package com.shopspring.shopspring.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
//import jakarta.persistence.criteria.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ORDER ITEM ENTITY
 * Maps to "order_items" table in MySQL.
 * Represents ONE product line within an Order.
 * Stores unitPrice as a snapshot (price may change later, order price stays fixed).
 *
 * Relationships:
 *   Many OrderItems → ONE Order
 *   Many OrderItems → ONE Product
 */
@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	 
	    @Column(name = "quantity", nullable = false)
	    private int quantity;
	 
	    // Price snapshot at time of order - preserved even if product price changes later
	    @Column(name = "unit_price", nullable = false, precision =10,scale = 2)
	    private BigDecimal unitPrice;
	    
	    
	 // ── Relationships ──────────────────────────────────────────────────
	    // MANY order items → ONE order
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "order_id", nullable = false)
	    private Order order;
	    
	    // MANY order items → ONE product
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "product_id", nullable = false)
	    private Product product;
	    
	    // ── Helper Method (not a DB column) ──────
	    public BigDecimal getSubtotal() {
	    	return unitPrice.multiply(BigDecimal.valueOf(quantity));
	    }
	    
}
