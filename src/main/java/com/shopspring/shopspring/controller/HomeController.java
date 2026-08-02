package com.shopspring.shopspring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.shopspring.shopspring.service.ProductService;

import lombok.RequiredArgsConstructor;

/**
 * HOME CONTROLLER  (MVC - returns Thymeleaf views)
 *
 * @Controller = marks as Spring MVC controller
 *   - Methods return VIEW NAMES (Strings like "home")
 *   - Spring loads the matching Thymeleaf template file
 *
 * Model = a backpack that carries data to the HTML template
 *   - model.addAttribute("key", value) → used as ${key} in Thymeleaf
 */

@Controller
@RequiredArgsConstructor
public class HomeController{
	
	private final ProductService productService;
	 
    // Handles: GET http://localhost:8080/
    @GetMapping("/")
    public String home(Model model) {
    	model.addAttribute("featuredProducts",productService.getAllActiveProducts().stream().limit(8).toList());
    	model.addAttribute("pageTitle","Welcome");
        // Returns the view name → Spring loads: templates/home.html
        return "home";
    }
    	
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Us");
        return "about"; // → templates/about.html
    }
    }
	

