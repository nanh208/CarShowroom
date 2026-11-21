package com.ares.shop.config;
import com.ares.shop.model.*; import com.ares.shop.repo.*;
import org.springframework.boot.CommandLineRunner; import org.springframework.core.annotation.Order; import org.springframework.stereotype.Component;
import java.time.LocalDate; import java.util.*;
/** Dữ liệu mẫu v12 (chạy được trên DB cũ): mẫu đặt trước. Idempotent. */
@Component @Order(60)
public class V12Seeder implements CommandLineRunner {
    private final ProductRepo products;
    public V12Seeder(ProductRepo products) { this.products = products; }
    @Override public void run(String... a) {
        Map<String, Product> sku = new HashMap<>(); products.findAll().forEach(p -> sku.put(p.sku, p));
        if (products.findAll().stream().noneMatch(p -> Boolean.TRUE.equals(p.preorder))) {
            up("AR-TAMIYA-SCORCHER", "AR-PRE-SCORCHER-50", "Tamiya Sand Scorcher — Bản kỷ niệm 50 năm", 45, 500_000, 8_900_000, sku);
            up("AR-LEGO-CHIRON", "AR-PRE-LEGO-2027", "LEGO Technic Supercar 2027 (đặt trước)", 75, 300_000, 10_500_000, sku);
        }
    }
    private void up(String base, String newSku, String name, int days, long deposit, long price, Map<String, Product> sku) {
        Product b = sku.get(base); if (b == null || sku.containsKey(newSku)) return;
        Product p = new Product(); p.name = name; p.sku = newSku; p.brand = b.brand; p.type = b.type; p.grp = b.grp; p.scale = b.scale; p.ageMin = b.ageMin; p.material = b.material;
        p.warrantyMonths = b.warrantyMonths; p.price = price; p.stock = 0; p.baseColor = b.baseColor; p.images = new ArrayList<>(b.images); p.specs = new LinkedHashMap<>(b.specs);
        p.description = "Mẫu sắp ra mắt — " + (b.description == null ? "" : b.description); p.isNew = true; p.preorder = true; p.releaseDate = LocalDate.now().plusDays(days); p.preorderDeposit = deposit;
        products.save(p);
    }
}
