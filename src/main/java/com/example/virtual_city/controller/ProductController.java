package com.example.virtual_city.controller;

import com.example.virtual_city.dto.ProductDTO;
import com.example.virtual_city.dto.ProductResponseDTO;
import com.example.virtual_city.service.ProductService;
import com.example.virtual_city.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService ps) {
        this.productService = ps;
    }

    @GetMapping("/{id}")
    public ProductResponseDTO getById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping
    public List<ProductResponseDTO> getAll() {
        return productService.getAllProducts();
    }
    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/my")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<List<ProductResponseDTO>> getMyShopProducts(HttpServletRequest request) {
        String token = jwtUtil.extractTokenFromRequest(request);
        String email = jwtUtil.extractUsername(token);
        List<ProductResponseDTO> products = productService.getMyShopProducts(email);
        return ResponseEntity.ok(products);
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<String> deleteProduct(
            @PathVariable Long id,
            HttpServletRequest request) {

        String token = jwtUtil.extractTokenFromRequest(request);
        String email = jwtUtil.extractUsername(token);

        productService.deleteProduct(email, id);

        return ResponseEntity.ok("Product deleted successfully");
    }
    @PutMapping("/{productId}")
    @PreAuthorize("hasAuthority('ROLE_SELLER')")
    public ResponseEntity<String> updateProduct(
            @PathVariable Long productId,
            @RequestBody ProductDTO productDTO,
            HttpServletRequest request) {

        String token = jwtUtil.extractTokenFromRequest(request);
        String sellerEmail = jwtUtil.extractUsername(token);

        productService.updateProduct(productId, productDTO, sellerEmail);

        return ResponseEntity.ok("Product updated successfully");
    }



}
