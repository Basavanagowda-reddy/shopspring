package com.shopspring.shopspring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.shopspring.shopspring.dto.UserDTO;
import com.shopspring.shopspring.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * USER CONTROLLER
 * BUG FIXED: Removed leading "/" from all 4 return statements.
 * "/register" → Thymeleaf TemplateInputException
 * "register"  → Correct: loads templates/register.html
 */
@Controller
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        model.addAttribute("pageTitle", "Create Account");
        return "register"; // FIXED: was "/register"
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("userDTO") UserDTO userDTO,
            BindingResult result,
            RedirectAttributes redirect) {

        if (result.hasErrors()) {
            return "register"; // FIXED: was "/register"
        }
        try {
            userService.registerUser(userDTO);
            redirect.addFlashAttribute("successMsg", "Account created successfully! Please log in.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            result.rejectValue("email", "error.email", e.getMessage());
            return "register"; // FIXED: was "/register"
        }
    }

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {
        if (error != null)  model.addAttribute("errorMsg",   "Invalid email or password.");
        if (logout != null) model.addAttribute("successMsg", "You have been logged out.");
        model.addAttribute("pageTitle", "Login");
        return "login"; // FIXED: was "/login"
    }
}