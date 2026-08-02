package com.shopspring.shopspring.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
* ORDER DATA TRANSFER OBJECT
*
* Used to:
*   - Receive order creation request from React (items list + address)
*   - Send order details back to the frontend / Thymeleaf
*
* Contains a NESTED static DTO class for each line item.
*/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {

   private Long id;
   private String status;
   private BigDecimal totalAmount;
   private String shippingAddress;
   private LocalDateTime orderDate;

   private Long   userId;
   private String userName; // "Reddy Kumar" - computed in service layer

   private List<OrderItemDTO> items;
   
   // ── Nested DTO for each product line in the order ──────────────────
   // Static nested class = doesn't need an outer class instance to be created
   @Data
   @NoArgsConstructor
   @AllArgsConstructor
   public static class OrderItemDTO {
       private Long       productId;
       private String     productName;
       private int        quantity;
       private BigDecimal unitPrice;
       private BigDecimal subtotal; // unitPrice * quantity
   }
}
