package com.ares.controller;

import com.ares.model.*;
import com.ares.repository.*;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class MarketingAdminApiController {
    private final PromotionRepository promos;
    private final FlashSaleRepository flashSales;
    private final BannerRepository banners;
    private final BundleRepository bundles;
    private final GiftCardRepository giftCards;
    private final SessionAuth auth;

    public MarketingAdminApiController(PromotionRepository promos, FlashSaleRepository flashSales,
                                       BannerRepository banners, BundleRepository bundles,
                                       GiftCardRepository giftCards, SessionAuth auth) {
        this.promos = promos;
        this.flashSales = flashSales;
        this.banners = banners;
        this.bundles = bundles;
        this.giftCards = giftCards;
        this.auth = auth;
    }

    @GetMapping("/promotions")
    public List<Promotion> listPromos(HttpSession s) { auth.requireStaff(s); return promos.findAll(); }

    @PostMapping("/promotions")
    public Promotion createPromo(@RequestBody Promotion p, HttpSession s) {
        auth.requireStaff(s);
        p.setCode(p.getCode().trim().toUpperCase());
        return promos.save(p);
    }

    @PutMapping("/promotions/{id}")
    public Promotion updatePromo(@PathVariable Long id, @RequestBody Promotion r, HttpSession s) {
        auth.requireStaff(s);
        Promotion p = promos.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        p.setTitle(r.getTitle()); p.setDiscountType(r.getDiscountType()); p.setDiscountValue(r.getDiscountValue());
        p.setMaxDiscount(r.getMaxDiscount()); p.setMinOrder(r.getMinOrder()); p.setFreeShipping(r.isFreeShipping());
        p.setUsageLimit(r.getUsageLimit()); p.setStartsAt(r.getStartsAt()); p.setEndsAt(r.getEndsAt()); p.setActive(r.isActive());
        return promos.save(p);
    }

    @DeleteMapping("/promotions/{id}")
    public void deletePromo(@PathVariable Long id, HttpSession s) { auth.requireStaff(s); promos.deleteById(id); }

    @GetMapping("/flash-sales")
    public List<FlashSale> listFlash(HttpSession s) { auth.requireStaff(s); return flashSales.findAll(); }

    @PostMapping("/flash-sales")
    public FlashSale createFlash(@RequestBody FlashSale fs, HttpSession s) { auth.requireStaff(s); return flashSales.save(fs); }

    @PutMapping("/flash-sales/{id}")
    public FlashSale updateFlash(@PathVariable Long id, @RequestBody FlashSale r, HttpSession s) {
        auth.requireStaff(s);
        FlashSale fs = flashSales.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        fs.setProductId(r.getProductId()); fs.setLabel(r.getLabel()); fs.setSalePrice(r.getSalePrice());
        fs.setStockLimit(r.getStockLimit()); fs.setStartsAt(r.getStartsAt()); fs.setEndsAt(r.getEndsAt()); fs.setActive(r.isActive());
        return flashSales.save(fs);
    }

    @DeleteMapping("/flash-sales/{id}")
    public void deleteFlash(@PathVariable Long id, HttpSession s) { auth.requireStaff(s); flashSales.deleteById(id); }

    @GetMapping("/banners")
    public List<Banner> listBanners(HttpSession s) { auth.requireStaff(s); return banners.findAll(); }

    @PostMapping("/banners")
    public Banner createBanner(@RequestBody Banner b, HttpSession s) { auth.requireStaff(s); return banners.save(b); }

    @PutMapping("/banners/{id}")
    public Banner updateBanner(@PathVariable Long id, @RequestBody Banner r, HttpSession s) {
        auth.requireStaff(s);
        Banner b = banners.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        b.setKicker(r.getKicker()); b.setTitle(r.getTitle()); b.setSubtitle(r.getSubtitle());
        b.setImage(r.getImage()); b.setLink(r.getLink()); b.setSortOrder(r.getSortOrder());
        b.setStartsAt(r.getStartsAt()); b.setEndsAt(r.getEndsAt()); b.setActive(r.isActive());
        return banners.save(b);
    }

    @DeleteMapping("/banners/{id}")
    public void deleteBanner(@PathVariable Long id, HttpSession s) { auth.requireStaff(s); banners.deleteById(id); }

    @GetMapping("/bundles")
    public List<Bundle> listBundles(HttpSession s) { auth.requireStaff(s); return bundles.findAll(); }

    @PostMapping("/bundles")
    public Bundle createBundle(@RequestBody Bundle b, HttpSession s) { auth.requireStaff(s); return bundles.save(b); }

    @PutMapping("/bundles/{id}")
    public Bundle updateBundle(@PathVariable Long id, @RequestBody Bundle r, HttpSession s) {
        auth.requireStaff(s);
        Bundle b = bundles.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        b.setName(r.getName()); b.setDescription(r.getDescription()); b.setProductIds(r.getProductIds());
        b.setDiscountPercent(r.getDiscountPercent()); b.setActive(r.isActive());
        return bundles.save(b);
    }

    @DeleteMapping("/bundles/{id}")
    public void deleteBundle(@PathVariable Long id, HttpSession s) { auth.requireStaff(s); bundles.deleteById(id); }

    @GetMapping("/giftcards")
    public List<GiftCard> listGiftCards(HttpSession s) { auth.requireStaff(s); return giftCards.findAll(); }

    @PostMapping("/giftcards")
    public GiftCard createGiftCard(@RequestBody GiftCard g, HttpSession s) {
        auth.requireStaff(s);
        if (g.getCode() == null || g.getCode().isBlank()) {
            g.setCode("ARES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        g.setBalance(g.getInitialValue());
        return giftCards.save(g);
    }
}
