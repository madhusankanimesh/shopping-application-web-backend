package com.example.virtual_city.service;

import com.example.virtual_city.dto.ProductDTO;
import com.example.virtual_city.dto.ProductResponseDTO;
import com.example.virtual_city.model.Product;
import com.example.virtual_city.model.Shop;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.ProductRepository;
import com.example.virtual_city.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ShopService shopService;

    public ProductService(ProductRepository productRepository,
                          UserRepository userRepository,
                          ShopService shopService) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.shopService = shopService;
    }

    /**
     * ✅ Add a product by seller
     */
    public Product addProduct(String sellerEmail, ProductDTO productDTO) {
        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        Shop shop = shopService.verifySellerOwnsShop(seller);

        Product product = new Product();
        product.setSeller(seller);
        product.setProductName(productDTO.getProductName());
        product.setDescription(productDTO.getDescription());
        product.setQuantity(productDTO.getQuantity());
        product.setBrand(productDTO.getBrand());
        product.setImages(productDTO.getImages());
        product.setCategories(productDTO.getCategories());
        product.setPrice(productDTO.getPrice());
        product.setDiscountPrice(productDTO.getDiscountPrice());
        product.setIngredients(productDTO.getIngredients());
        product.setExpireDate(productDTO.getExpireDate());
        product.setTaxPrice(productDTO.getTaxPrice());
        product.setSeoTitle(productDTO.getSeoTitle());
        product.setSeoDescription(productDTO.getSeoDescription());
        product.setTags(productDTO.getTags());
        product.setSizes(productDTO.getSizes());
        product.setWeight(productDTO.getWeight());
        product.setHeight(productDTO.getHeight());
        product.setVolume(productDTO.getVolume());
        product.setShippingCountries(productDTO.getShippingCountries());
        product.setEstimatedDeliveryTime(productDTO.getEstimatedDeliveryTime());
        product.setShippingCost(productDTO.getShippingCost());

        return productRepository.save(product);
    }

    /**
     * ✅ Get product by ID (used by both admin/seller/viewers)
     */
    public ProductResponseDTO getProductById(Long id) {
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        return mapToDto(p);
    }

    /**
     * ✅ Get all products (admin use or public listing)
     */
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public List<ProductResponseDTO> getMyShopProducts(String sellerEmail) {
        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        Shop shop = shopService.verifySellerOwnsShop(seller); // optional but good for validation

        return productRepository.findBySeller(seller)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }
    public void updateProduct(Long productId, ProductDTO dto, String sellerEmail) {
        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new UsernameNotFoundException("Seller not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Only allow update if product belongs to this seller
        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new SecurityException("You are not allowed to update this product");
        }

        // ✅ Only update price and quantity
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());

        productRepository.save(product);
    }



    /**
     * ✅ Delete product owned by logged-in seller
     */
    @Transactional
    public void deleteProduct(String sellerEmail, Long productId) {
        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        if (!product.getSeller().getId().equals(seller.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to delete this product");
        }

        productRepository.delete(product);
    }

    /**
     * 🔄 Converts a Product entity to ProductResponseDTO
     */
    private ProductResponseDTO mapToDto(Product p) {
        var dto = new ProductResponseDTO();
        dto.setId(p.getId());
        dto.setBrand(p.getBrand());
        dto.setProductName(p.getProductName());
        dto.setDescription(p.getDescription());
        dto.setQuantity(p.getQuantity());
        dto.setPrice(p.getPrice());
        dto.setDiscountPrice(p.getDiscountPrice());
        dto.setIngredients(p.getIngredients());
        dto.setExpireDate(p.getExpireDate());
        dto.setTaxPrice(p.getTaxPrice());
        dto.setSeoTitle(p.getSeoTitle());
        dto.setSeoDescription(p.getSeoDescription());
        dto.setTags(p.getTags());
        dto.setSizes(p.getSizes());
        dto.setWeight(p.getWeight());
        dto.setHeight(p.getHeight());
        dto.setVolume(p.getVolume());
        dto.setShippingCountries(p.getShippingCountries());
        dto.setEstimatedDeliveryTime(p.getEstimatedDeliveryTime());
        dto.setShippingCost(p.getShippingCost());
        dto.setImages(p.getImages());
        dto.setCategories(p.getCategories());
        return dto;
    }

    /**
     * Get raw product entity
     */
    public Product getEntity(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Product not found with id: " + id));
    }
    /**
     * Fetch products for a public, approved shop
     */
    public List<Product> getProductsForShop(Long shopId) {
        Shop shop = shopService.getApprovedShop(shopId);
        return productRepository.findByShop(shop);
    }
}
