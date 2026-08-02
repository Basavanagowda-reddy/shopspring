package com.shopspring.shopspring.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopspring.shopspring.dto.OrderDTO;
import com.shopspring.shopspring.exception.ResourceNotFoundException;
import com.shopspring.shopspring.model.Order;
import com.shopspring.shopspring.model.OrderItem;
import com.shopspring.shopspring.model.Product;
import com.shopspring.shopspring.model.User;
import com.shopspring.shopspring.repo.OrderRepository;
import com.shopspring.shopspring.repo.ProductRepository;
import com.shopspring.shopspring.repo.UserRepository;
import com.shopspring.shopspring.service.OrderService;
// FIXED: removed unnecessary wildcard import "import com.shopspring.shopspring.service.OrderService.*;"

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository   orderRepository;
    private final UserRepository    userRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public OrderDTO placeOrder(OrderDTO orderDTO, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(orderDTO.getShippingAddress());
        order.setStatus(Order.Status.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderDTO.OrderItemDTO itemDTO : orderDTO.getItems()) {
            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", itemDTO.getProductId()));

            if (product.getStockQuantity() < itemDTO.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(product.getPrice());

            order.getItems().add(item);
            total = total.add(item.getSubtotal());

            product.setStockQuantity(product.getStockQuantity() - itemDTO.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(total);
        return toDTO(orderRepository.save(order));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userEmail));
        return orderRepository.findByUserIdOrderByOrderDateDesc(user.getId())
                .stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDTO getOrderById(Long id) {
        return toDTO(orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id)));
    }

    @Override
    @Transactional
    public OrderDTO updateStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order", id));
        order.setStatus(Order.Status.valueOf(status.toUpperCase()));
        return toDTO(orderRepository.save(order));
    }

    private OrderDTO toDTO(Order o) {
        OrderDTO dto = new OrderDTO();
        dto.setId(o.getId());
        dto.setStatus(o.getStatus().name());
        dto.setTotalAmount(o.getTotalAmount());
        dto.setShippingAddress(o.getShippingAddress());
        dto.setOrderDate(o.getOrderDate());
        dto.setUserId(o.getUser().getId());
        dto.setUserName(o.getUser().getFirstName() + " " + o.getUser().getLastName());

        List<OrderDTO.OrderItemDTO> items = o.getItems().stream().map(i -> {
            OrderDTO.OrderItemDTO iDto = new OrderDTO.OrderItemDTO();
            iDto.setProductId(i.getProduct().getId());
            iDto.setProductName(i.getProduct().getName());
            iDto.setQuantity(i.getQuantity());
            iDto.setUnitPrice(i.getUnitPrice());
            iDto.setSubtotal(i.getSubtotal());
            return iDto;
        }).collect(Collectors.toList());
        dto.setItems(items);
        return dto;
    }
}