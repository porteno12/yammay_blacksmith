package com.artisaniron.controller.admin;

import com.artisaniron.exception.InvalidImageException;
import com.artisaniron.exception.ProductNotFoundException;
import com.artisaniron.model.Product;
import com.artisaniron.service.ImageStorageService;
import com.artisaniron.service.ProductService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/admin/products")
@PreAuthorize("hasRole('ADMIN')")
public class AdminProductController {
    private static final int MAX_GALLERY_IMAGES = 6;

    private final ProductService productService;
    private final ImageStorageService imageStorageService;

    public AdminProductController(ProductService productService, ImageStorageService imageStorageService) {
        this.productService = productService;
        this.imageStorageService = imageStorageService;
    }

    @GetMapping
    public String listProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("categories", productService.getCategories());
        return "admin/products";
    }

    @GetMapping("/new")
    public String newProductForm(Model model) {
        return productForm(new Product(), model);
    }

    @GetMapping("/{id}/edit")
    public String editProductForm(@PathVariable String id, Model model) {
        return productForm(findProduct(id), model);
    }

    @PostMapping
    public String saveProduct(
            @RequestParam(required = false) String id,
            @RequestParam String slug,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam String materials,
            @RequestParam double price,
            @RequestParam String categorySlug,
            @RequestParam(required = false) boolean featured,
            @RequestParam(defaultValue = "0") int sortOrder,
            @RequestParam(required = false) MultipartFile image,
            Model model,
            RedirectAttributes redirectAttributes) throws IOException {

        boolean existing = id != null && !id.isBlank();
        Product product = existing ? findProduct(id) : new Product();
        product.setSlug(slug);
        product.setName(name);
        product.setDescription(description);
        product.setMaterials(materials);
        product.setPrice(price);
        product.setCategorySlug(categorySlug);
        product.setFeatured(featured);
        product.setSortOrder(sortOrder);

        if (image != null && !image.isEmpty()) {
            try {
                product.setImageBase64(imageStorageService.toBase64(image));
            } catch (InvalidImageException e) {
                // Show the form again with everything that was typed.
                model.addAttribute("errorMessage", e.getMessage());
                return productForm(product, model);
            }
        }

        productService.saveProduct(product);
        redirectAttributes.addFlashAttribute("successMessage", "המוצר נשמר");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable String id, RedirectAttributes redirectAttributes) {
        productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", "המוצר נמחק");
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/images")
    public String addGalleryImages(
            @PathVariable String id,
            @RequestParam(required = false) List<MultipartFile> images,
            RedirectAttributes redirectAttributes) throws IOException {

        Product product = findProduct(id);
        List<MultipartFile> uploads = images == null
                ? List.of()
                : images.stream().filter(file -> !file.isEmpty()).toList();
        List<String> gallery = new ArrayList<>(product.getGalleryImages());

        if (gallery.size() + uploads.size() > MAX_GALLERY_IMAGES) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "אפשר עד " + MAX_GALLERY_IMAGES + " תמונות נוספות למוצר. מחקו תמונה או בחרו פחות.");
        } else if (!uploads.isEmpty()) {
            try {
                for (MultipartFile file : uploads) {
                    gallery.add(imageStorageService.toBase64(file));
                }
                product.setGalleryImages(gallery);
                productService.saveProduct(product);
                redirectAttributes.addFlashAttribute("successMessage", "התמונות נוספו");
            } catch (InvalidImageException e) {
                redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            }
        }
        return editRedirect(redirectAttributes, id);
    }

    @PostMapping("/{id}/images/{index}/delete")
    public String deleteGalleryImage(
            @PathVariable String id,
            @PathVariable int index,
            RedirectAttributes redirectAttributes) {

        Product product = findProduct(id);
        List<String> gallery = new ArrayList<>(product.getGalleryImages());
        if (index >= 0 && index < gallery.size()) {
            gallery.remove(index);
            product.setGalleryImages(gallery);
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("successMessage", "התמונה נמחקה");
        }
        return editRedirect(redirectAttributes, id);
    }

    private Product findProduct(String id) {
        return productService.getProductById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
    }

    private String productForm(Product product, Model model) {
        model.addAttribute("product", product);
        model.addAttribute("categories", productService.getCategories());
        model.addAttribute("maxGalleryImages", MAX_GALLERY_IMAGES);
        return "admin/product-form";
    }

    private String editRedirect(RedirectAttributes redirectAttributes, String id) {
        redirectAttributes.addAttribute("id", id);
        return "redirect:/admin/products/{id}/edit";
    }
}
