package com.example.virtual_city.service;

import com.example.virtual_city.dto.ShopDTO;
import com.example.virtual_city.model.Shop;
import com.example.virtual_city.model.User;
import com.example.virtual_city.repository.ShopRepository;
import com.example.virtual_city.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ShopService {

    private final ShopRepository shopRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;

    public ShopService(
            ShopRepository shopRepository,
            UserRepository userRepository,
            JavaMailSender mailSender
    ) {
        this.shopRepository = shopRepository;
        this.userRepository = userRepository;
        this.mailSender = mailSender;
    }

    /**
     * ✅ Register a new shop for a seller.
     * Prevents duplicate registration and sends confirmation email.
     */
    public Shop registerShop(String sellerEmail, ShopDTO shopDTO) {
        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Seller not found"));

        boolean hasShop = !shopRepository.findBySeller(seller).isEmpty();
        if (hasShop) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A shop is already registered for this email.");
        }

        if (shopDTO.getShopName() == null || shopDTO.getShopName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shop name is required.");
        }
        if (shopDTO.getAddress() == null || shopDTO.getAddress().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shop address is required.");
        }
        if (shopDTO.getCategory() == null || shopDTO.getCategory().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Shop category is required.");
        }
        if (shopDTO.getDistrict() == null || shopDTO.getDistrict().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "District is required.");
        }
        if (shopDTO.getShopImages() == null || shopDTO.getShopImages().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one shop image is required.");
        }

        Shop shop = new Shop();
        shop.setSeller(seller);
        shop.setShopName(shopDTO.getShopName());
        shop.setAddress(shopDTO.getAddress());
        shop.setCategory(shopDTO.getCategory());
        shop.setDistrict(shopDTO.getDistrict());
        shop.setArea(shopDTO.getArea());
        shop.setShopType(shopDTO.getShopType());
        shop.setDeliveryAvailable(shopDTO.isDeliveryAvailable());
        shop.setDescription(shopDTO.getDescription());
        shop.setShopImages(shopDTO.getShopImages());
        shop.setRegistrationNumber(shopDTO.getRegistrationNumber());
        shop.setTaxNumber(shopDTO.getTaxNumber());
        shop.setVatRegistered(shopDTO.isVatRegistered());
        shop.setRegistrationType(shopDTO.getRegistrationType());
        shop.setRegistrationDocuments(shopDTO.getRegistrationDocuments());
        shop.setCashOnDelivery(shopDTO.isCashOnDelivery());
        shop.setOnlinePayment(shopDTO.isOnlinePayment());
        shop.setMobilePayment(shopDTO.isMobilePayment());
        shop.setApproved(false); // default pending approval
        shop.setBalance(0.0);

        try {
            Shop saved = shopRepository.save(shop);
            sendEmail(seller.getEmail(), "Shop Registration Received",
                    "Your shop registration has been received and is pending admin approval.");
            return saved;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An error occurred while saving the shop.");
        }
    }


    /**
     * ✅ Admin approves or rejects a shop.
     */
    public Shop updateShopApproval(Long shopId, boolean approve) {
        Shop shop = shopRepository.findById(shopId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shop not found"));

        shop.setApproved(approve);
        Shop updatedShop = shopRepository.save(shop);

        String subject = approve ? "✅ Shop Approved" : "❌ Shop Rejected";
        String message = approve
                ? "Congratulations! Your shop has been approved and is now live."
                : "Unfortunately, your shop registration has been rejected by admin.";

        sendEmail(shop.getSeller().getEmail(), subject, message);

        return updatedShop;
    }

    /**
     * ✅ Seller retrieves only their approved shop.
     */
    public Shop verifySellerOwnsShop(User seller) {
        return shopRepository.findBySellerAndApprovedTrue(seller)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No approved shop found for this seller"));
    }
    /**
     * List all approved shops for public view.
     */
    public List<Shop> getAllApprovedShops() {
        return shopRepository.findByApprovedTrue();
    }


    /**
     * ✅ Email sending utility.
     */
    private void sendEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            System.out.println("Email sent to " + to);
        } catch (Exception e) {
            System.err.println("Email failed: " + e.getMessage());
        }
    }

    public Shop getApprovedShop(Long id) {
        return shopRepository.findByIdAndApprovedTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Shop not found or not approved"));
    }
}
