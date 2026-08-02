package com.shopspring.shopspring.repo;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.shopspring.shopspring.model.Order;

/**
 * ORDER REPOSITORY
 *
 * Includes an important optimization: JOIN FETCH to avoid the N+1 problem.
 * N+1 problem: loading 10 orders separately loads 10 extra DB queries for items.
 * Solution: fetch everything in ONE query using JOIN FETCH.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

	// All orders for a user, newest first
    // SELECT * FROM orders WHERE user_id = ? ORDER BY order_date DESC
	 
	List<Order> findByUserIdOrderByOrderDateDesc(Long userId);
	
	// All orders with a given status
	List<Order> findByStatus(Order.Status status);
	
	 // Aggregate query - total revenue from delivered orders
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.status = 'DELIVERED'")
    BigDecimal calculateTotalRevenue();
	
    
 // Optimized: fetch order + items + products in a SINGLE SQL query
    // Avoids N+1 problem (without this: 1 query for orders + N queries for items)
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items i " +
           "LEFT JOIN FETCH i.product " +
           "WHERE o.user.id = :userId")
    List<Order> findOrdersWithItemsByUserId(@Param("userId") Long userId);
}
