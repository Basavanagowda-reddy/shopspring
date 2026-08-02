package com.shopspring.shopspring.controller;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.shopspring.shopspring.dto.ProductDTO;
import com.shopspring.shopspring.service.ProductService;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * CART CONTROLLER  (MVC - Session-based shopping cart)
 *
 * The cart is stored in the HTTP SESSION as a Map<Long, Integer>
 * where Key = productId, Value = quantity.
 *
 * UPDATED: Added /cart/checkout, /cart/payment, /cart/payment-success endpoints
 * for bill printing and fake payment (Razorpay / PhonePe simulation)
 */
@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final ProductService productService;

    // ── Helper: get or create cart from session ────────────────────────
    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart =
            (Map<Long, Integer>) session.getAttribute("cart");
        if (cart == null) {
            cart = new HashMap<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    // ── Helper: build cartItems list from session ──────────────────────
    private List<Map<String, Object>> buildCartItems(
            Map<Long, Integer> cart, BigDecimal[] totalHolder) {

        List<Map<String, Object>> cartItems = new ArrayList<>();
        BigDecimal cartTotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            ProductDTO product = productService.getProductById(entry.getKey());
            int quantity = entry.getValue();
            BigDecimal subtotal = product.getPrice()
                                         .multiply(BigDecimal.valueOf(quantity));
            Map<String, Object> item = new HashMap<>();
            item.put("product",  product);
            item.put("quantity", quantity);
            item.put("subtotal", subtotal);
            cartItems.add(item);
            cartTotal = cartTotal.add(subtotal);
        }
        totalHolder[0] = cartTotal;
        return cartItems;
    }

    // ── VIEW CART: GET /cart ───────────────────────────────────────────
    @GetMapping
    public String viewCart(HttpSession session, Model model) {
        Map<Long, Integer> cart = getCart(session);
        BigDecimal[] totalHolder = new BigDecimal[1];
        List<Map<String, Object>> cartItems = buildCartItems(cart, totalHolder);

        BigDecimal cartTotal  = totalHolder[0];
        BigDecimal gst        = cartTotal.multiply(new BigDecimal("0.18"))
                                         .setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping   = cartTotal.compareTo(new BigDecimal("499")) >= 0
                                ? BigDecimal.ZERO : new BigDecimal("49.00");
        BigDecimal grandTotal = cartTotal.add(gst).add(shipping)
                                         .setScale(2, RoundingMode.HALF_UP);

        model.addAttribute("cartItems",  cartItems);
        model.addAttribute("cartTotal",  cartTotal);
        model.addAttribute("gst",        gst);
        model.addAttribute("shipping",   shipping);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("pageTitle",  "Your Cart");
        return "cart/view";
    }

    // ── ADD TO CART: POST /cart/add ────────────────────────────────────
    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") int qty,
            HttpSession session,
            RedirectAttributes redirect) {

        Map<Long, Integer> cart = getCart(session);
        cart.merge(productId, qty, Integer::sum);

        ProductDTO product = productService.getProductById(productId);
        redirect.addFlashAttribute("cartMsg",
            product.getName() + " added to cart!");
        return "redirect:/products";
    }

    // ── REMOVE FROM CART: POST /cart/remove ───────────────────────────
    @PostMapping("/remove")
    public String removeFromCart(
            @RequestParam Long productId,
            HttpSession session) {
        getCart(session).remove(productId);
        return "redirect:/cart";
    }

    // ── UPDATE QUANTITY: POST /cart/update ────────────────────────────
    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam Long productId,
            @RequestParam int qty,
            HttpSession session) {

        Map<Long, Integer> cart = getCart(session);
        if (qty <= 0) cart.remove(productId);
        else          cart.put(productId, qty);
        return "redirect:/cart";
    }

    // ── CLEAR CART: POST /cart/clear ──────────────────────────────────
    @PostMapping("/clear")
    public String clearCart(HttpSession session) {
        session.removeAttribute("cart");
        return "redirect:/cart";
    }

    // ── CHECKOUT PAGE: GET /cart/checkout ─────────────────────────────
    // Shows full bill with payment options
    @GetMapping("/checkout")
    public String checkoutPage(HttpSession session, Model model) {
        Map<Long, Integer> cart = getCart(session);

        if (cart.isEmpty()) {
            return "redirect:/cart";
        }

        BigDecimal[] totalHolder = new BigDecimal[1];
        List<Map<String, Object>> cartItems = buildCartItems(cart, totalHolder);

        BigDecimal cartTotal  = totalHolder[0];
        BigDecimal gst        = cartTotal.multiply(new BigDecimal("0.18"))
                                         .setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping   = cartTotal.compareTo(new BigDecimal("499")) >= 0
                                ? BigDecimal.ZERO : new BigDecimal("49.00");
        BigDecimal grandTotal = cartTotal.add(gst).add(shipping)
                                         .setScale(2, RoundingMode.HALF_UP);

        // Generate order reference number
        String orderRef = "SS-" + LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"))
                + "-" + (int)(Math.random() * 9000 + 1000);

        model.addAttribute("cartItems",  cartItems);
        model.addAttribute("cartTotal",  cartTotal);
        model.addAttribute("gst",        gst);
        model.addAttribute("shipping",   shipping);
        model.addAttribute("grandTotal", grandTotal);
        model.addAttribute("orderRef",   orderRef);
        model.addAttribute("pageTitle",  "Checkout");
        return "cart/checkout";
    }

    // ── PROCESS PAYMENT: POST /cart/payment ───────────────────────────
    // Simulates payment processing and redirects to success page
    @PostMapping("/payment")
    public String processPayment(
            @RequestParam String paymentMethod,
            @RequestParam String grandTotal,
            @RequestParam String orderRef,
            @RequestParam(required = false) String address,
            HttpSession session,
            RedirectAttributes redirect) {

        // Simulate payment processing
        // Generate fake transaction ID
        String txnId = paymentMethod.toUpperCase().substring(0, 2)
                     + UUID.randomUUID().toString().replace("-", "")
                           .substring(0, 12).toUpperCase();

        // Store payment info for success page
        redirect.addFlashAttribute("paymentMethod", paymentMethod);
        redirect.addFlashAttribute("grandTotal",    grandTotal);
        redirect.addFlashAttribute("orderRef",      orderRef);
        redirect.addFlashAttribute("txnId",         txnId);
        redirect.addFlashAttribute("address",       address);
        redirect.addFlashAttribute("paymentTime",
            LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));

        // Clear the cart after "payment"
        session.removeAttribute("cart");

        return "redirect:/cart/payment-success";
    }

    // ── PAYMENT SUCCESS: GET /cart/payment-success ────────────────────
    @GetMapping("/payment-success")
    public String paymentSuccess(Model model) {
        // Flash attributes are auto-added to model
        model.addAttribute("pageTitle", "Payment Successful");
        return "cart/payment-success";
    }
}