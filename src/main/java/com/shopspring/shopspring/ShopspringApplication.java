package com.shopspring.shopspring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


/**
 * ╔══════════════════════════════════════════════════════════╗
 * ║        ShopSpring E-Commerce Application                 ║
 * ║        Entry Point - Spring Boot starts here             ║
 * ╚══════════════════════════════════════════════════════════╝
 *
 * @SpringBootApplication combines:
 *   @Configuration        - marks as config class
 *   @EnableAutoConfiguration - auto-wires everything
 *   @ComponentScan        - scans all sub-packages for beans
 */
@SpringBootApplication
public class ShopspringApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShopspringApplication.class, args);
    }
}
