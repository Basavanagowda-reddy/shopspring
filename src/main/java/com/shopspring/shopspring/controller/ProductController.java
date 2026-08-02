package com.shopspring.shopspring.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.shopspring.shopspring.dto.ProductDTO;
import com.shopspring.shopspring.service.CategoryService;
import com.shopspring.shopspring.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * PRODUCT CONTROLLER  (MVC - returns Thymeleaf views)
 *
 * Demonstrates all key MVC annotations:
 *
 * @RequestMapping  = base URL for all methods in this class
 * @GetMapping      = handles HTTP GET requests
 * @PostMapping     = handles HTTP POST requests
 * @PathVariable    = extracts {id} from the URL path
 * @RequestParam    = extracts ?key=value from query string
 * @ModelAttribute  = binds HTML form fields to a Java DTO object
 * @Valid           = triggers Bean Validation on the DTO
 * BindingResult   = collects validation errors (must follow @Valid param)
 * RedirectAttributes = flash messages that survive one redirect
 *
 * PRG Pattern (Post-Redirect-Get):
 *   After a successful POST, always REDIRECT to a GET.
 *   This prevents "form resubmission" if user refreshes the page.
 */
@Controller
@RequestMapping("/products") // all URLs in this controller start with /products
@RequiredArgsConstructor
public class ProductController {
 
    private final ProductService  productService;
    private final CategoryService categoryService;
 
    // ── LIST: GET /products?page=0&size=8&sort=name ───────────────────
    @GetMapping
    public String listProducts(
            @RequestParam(defaultValue = "0")    int    page,
            @RequestParam(defaultValue = "8")    int    size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(required = false)      String keyword,
            Model model) {
 
        if (keyword != null && !keyword.isEmpty()) {
            // Search mode: show matching products (no pagination)
            model.addAttribute("products", productService.searchProducts(keyword));
            model.addAttribute("keyword", keyword);
            return "products/list";
        }
 
        // Normal mode: paginated product list
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort));
        Page<ProductDTO> productPage = productService.getProductsPage(pageable);
 
        model.addAttribute("productPage",  productPage);
        model.addAttribute("currentPage",  page);
        model.addAttribute("totalPages",   productPage.getTotalPages());
        model.addAttribute("categories",   categoryService.getAllCategories());
        model.addAttribute("pageTitle",    "All Products");
 
        return "products/list"; // → templates/products/list.html
    }
 
    // ── DETAIL: GET /products/{id} ────────────────────────────────────
    @GetMapping("/{id}")
    public String productDetail(@PathVariable Long id, Model model) {
        // @PathVariable extracts the {id} from the URL
        // e.g. GET /products/5  →  id = 5
        model.addAttribute("product", productService.getProductById(id));
        return "products/detail"; // → templates/products/detail.html
    }
 
    // ── SHOW CREATE FORM: GET /products/new ───────────────────────────
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        // Add empty DTO so Thymeleaf can bind the form fields
        model.addAttribute("productDTO", new ProductDTO());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("pageTitle",  "Add New Product");
        return "products/form"; // → templates/products/form.html
    }
 
    // ── PROCESS CREATE FORM: POST /products ───────────────────────────
    @PostMapping
    public String createProduct(
            // @ModelAttribute binds all form fields to productDTO
            // @Valid triggers @NotBlank, @NotNull etc. on ProductDTO fields
            @Valid @ModelAttribute("productDTO") ProductDTO productDTO,
            // BindingResult MUST come immediately after the validated parameter
            BindingResult result,
            RedirectAttributes redirect,
            Model model) {
 
        // Check if validation failed
        if (result.hasErrors()) {
            // Reload form with error messages displayed
            model.addAttribute("categories", categoryService.getAllCategories());
            return "products/form"; // stay on form page
        }
 
        productService.saveProduct(productDTO);
 
        // addFlashAttribute: survives one redirect (then disappears)
        redirect.addFlashAttribute("successMsg", "Product created successfully!");
 
        // PRG pattern: redirect to GET to avoid double-submit on page refresh
        return "redirect:/products";
    }
 
    // ── SHOW EDIT FORM: GET /products/{id}/edit ───────────────────────
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        // Load existing product data to pre-fill the form
        model.addAttribute("productDTO", productService.getProductById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("pageTitle",  "Edit Product");
        return "products/form"; // same form template, reused for both create and edit
    }
 
    // ── PROCESS EDIT FORM: POST /products/{id}/edit ───────────────────
    // Note: HTML forms cannot send PUT requests, so we use POST with /edit suffix
    @PostMapping("/{id}/edit")
    public String updateProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("productDTO") ProductDTO productDTO,
            BindingResult result,
            RedirectAttributes redirect,
            Model model) {
 
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAllCategories());
            return "products/form";
        }
 
        productService.updateProduct(id, productDTO);
        redirect.addFlashAttribute("successMsg", "Product updated successfully!");
        return "redirect:/products";
    }
 
    // ── DELETE: POST /products/{id}/delete ───────────────────────────
    // Uses POST (not DELETE) because HTML forms only support GET and POST
    @PostMapping("/{id}/delete")
    public String deleteProduct(
            @PathVariable Long id,
            RedirectAttributes redirect) {
 
        productService.deleteProduct(id); // soft delete: sets active=false
        redirect.addFlashAttribute("successMsg", "Product deleted successfully.");
        return "redirect:/products";
    }
}
