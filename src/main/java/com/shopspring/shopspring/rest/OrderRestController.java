package com.shopspring.shopspring.rest;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopspring.shopspring.dto.OrderDTO;
import com.shopspring.shopspring.service.OrderService;

import lombok.RequiredArgsConstructor;

/**
 * ORDER REST CONTROLLER
 *
 * Principal is automatically injected by Spring Security.
 * It contains the logged-in user's email (their "username").
 * We use it to ensure users can only see THEIR OWN orders.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OrderRestController {
 
    private final OrderService orderService;
 
    // ── PLACE ORDER: POST /api/orders ─────────────────────────────────
    @PostMapping
    public ResponseEntity<OrderDTO> placeOrder(
            @RequestBody OrderDTO orderDTO,
            Principal principal) {  // Principal = logged-in user
 
        // principal.getName() = logged-in user's email
        OrderDTO created = orderService.placeOrder(orderDTO, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201
    }
 
    // ── MY ORDERS: GET /api/orders/my ────────────────────────────────
    @GetMapping("/my")
    public ResponseEntity<List<OrderDTO>> getMyOrders(Principal principal) {
        return ResponseEntity.ok(orderService.getUserOrders(principal.getName()));
    }
 
    // ── GET ONE ORDER: GET /api/orders/{id} ───────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }
 
    // ── UPDATE STATUS: PUT /api/orders/{id}/status  (ADMIN) ──────────
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')") // only admin can change order status
    public ResponseEntity<OrderDTO> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusRequest request) {
 
        return ResponseEntity.ok(
                orderService.updateStatus(id, request.status()));
    }
 
    // Java Record for the status update request body
    public record StatusRequest(String status) {}
}