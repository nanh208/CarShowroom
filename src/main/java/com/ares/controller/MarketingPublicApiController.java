package com.ares.controller;

import com.ares.model.*;
import com.ares.repository.*;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;

@RestController
public class MarketingPublicApiController {
    private final PromotionRepository promos;
    private final FlashSaleRepository flashSales;
    private final BannerRepository banners;
    private final BundleRepository bundles;
    private final GiftCardRepository giftCards;
    private final CarRepository cars;
    private final SessionAuth auth;

    public MarketingPublicApiController(PromotionRepository promos, FlashSaleRepository flashSales,
                                        BannerRepository banners, BundleRepository bundles,
                                        GiftCardRepository giftCards, CarRepository cars, SessionAuth auth) {
        this.promos = promos;
        this.flashSales = flashSales;
        this.banners = banners;
        this.bundles = bundles;
        this.giftCards = giftCards;
        this.cars = cars;
        this.auth = auth;
    }

    @GetMapping("/api/public/promotions")
    public List<Promotion> publicPromotions() {
        LocalDateTime now = LocalDateTime.now();
        return promos.findByActiveTrueOrderByIdDesc().stream()
            .filter(p -> (p.getStartsAt() == null || !now.isBefore(p.getStartsAt())) && (p.getEndsAt() == null || !now.isAfter(p.getEndsAt())))
            .toList();
    }

    @PostMapping("/api/public/promotions/check")
    public Map<String, Object> checkPromo(@RequestBody Map<String, Object> body) {
        String code = String.valueOf(body.getOrDefault("code", "")).trim();
        long subtotal = body.get("subtotal") instanceof Number n ? n.longValue() : 0L;
        Promotion p = promos.findByCodeIgnoreCase(code).filter(Promotion::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã giảm giá không hợp lệ"));
        if (subtotal < p.getMinOrder()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn hàng chưa đạt mức tối thiểu");
        }
        long discount = "PERCENT".equalsIgnoreCase(p.getDiscountType())
            ? Math.round(subtotal * (p.getDiscountValue() / 100.0))
            : p.getDiscountValue();
        if (p.getMaxDiscount() > 0) discount = Math.min(discount, p.getMaxDiscount());
        return Map.of("promotion", p, "discount", Math.max(0L, discount), "freeShipping", p.isFreeShipping());
    }

    @GetMapping("/api/flash-sales")
    public List<Map<String, Object>> activeFlashSales() {
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> out = new ArrayList<>();
        for (FlashSale fs : flashSales.findByActiveTrueOrderByEndsAtAsc()) {
            if (fs.getEndsAt() != null && now.isAfter(fs.getEndsAt())) continue;
            Car product = cars.findById(fs.getProductId()).orElse(null);
            if (product != null && product.isActive()) {
                out.add(Map.of("flash", fs, "product", product));
            }
        }
        return out;
    }

    @GetMapping("/api/banners")
    public List<Banner> activeBanners() {
        LocalDateTime now = LocalDateTime.now();
        return banners.findByActiveTrueOrderBySortOrderAscIdAsc().stream()
            .filter(b -> (b.getStartsAt() == null || !now.isBefore(b.getStartsAt())) && (b.getEndsAt() == null || !now.isAfter(b.getEndsAt())))
            .toList();
    }

    @GetMapping("/api/public/bundles")
    public List<Map<String, Object>> publicBundles() {
        return bundles.findByActiveTrueOrderByIdDesc().stream().map(b -> {
            List<Long> ids = parseIds(b.getProductIds());
            List<Car> items = ids.isEmpty() ? List.of() : cars.findAllById(ids);
            long basePrice = items.stream().mapToLong(Car::getPrice).sum();
            long bundlePrice = Math.round(basePrice * (100 - b.getDiscountPercent()) / 100.0);
            return Map.<String, Object>of("bundle", b, "items", items, "basePrice", basePrice, "bundlePrice", bundlePrice);
        }).toList();
    }

    @PostMapping("/api/giftcards/buy")
    @Transactional
    public GiftCard buyGiftCard(@RequestBody Map<String, Object> body, HttpSession session) {
        auth.requireUser(session);
        long value = body.get("amount") instanceof Number n ? n.longValue() : 500_000L;
        if (value < 100_000L || value > 20_000_000L) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mệnh giá từ 100.000đ đến 20.000.000đ");
        }
        GiftCard gc = new GiftCard();
        gc.setCode("ARES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        gc.setInitialValue(value);
        gc.setBalance(value);
        gc.setRecipientEmail((String) body.get("recipientEmail"));
        gc.setMessage((String) body.get("message"));
        return giftCards.save(gc);
    }

    @GetMapping("/api/public/giftcards/{code}")
    public GiftCard checkGiftCard(@PathVariable String code) {
        return giftCards.findByCodeIgnoreCase(code.trim()).filter(GiftCard::isActive)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy thẻ quà tặng"));
    }

    private static List<Long> parseIds(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        List<Long> ids = new ArrayList<>();
        for (String p : raw.split(",")) {
            try { ids.add(Long.parseLong(p.trim())); } catch (NumberFormatException ignored) {}
        }
        return ids;
    }
}
