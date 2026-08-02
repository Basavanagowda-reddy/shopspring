package com.shopspring.shopspring.service;

import java.util.List;

import com.shopspring.shopspring.dto.OrderDTO;

/**
 * ORDER SERVICE INTERFACE
 */
public interface OrderService {
    OrderDTO       placeOrder(OrderDTO orderDTO, String userEmail);
    List<OrderDTO> getUserOrders(String userEmail);
    OrderDTO       getOrderById(Long id);
    OrderDTO       updateStatus(Long id, String status);
}
