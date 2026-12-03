package com.ares.shop.config;
import com.ares.shop.model.*; import com.ares.shop.repo.*;
import org.springframework.boot.CommandLineRunner; import org.springframework.core.annotation.Order; import org.springframework.stereotype.Component;
import java.util.*;
/** Dữ liệu mẫu v11: mã COMEBACK5. Idempotent. */
@Component @Order(50)
public class V11Seeder implements CommandLineRunner {
    private final PromotionRepo promos;
    public V11Seeder(PromotionRepo promos) { this.promos = promos; }
    @Override public void run(String... a) {
        if (promos.findByCodeIgnoreCase("COMEBACK5").isEmpty()) {
            Promotion p = new Promotion(); p.code = "COMEBACK5"; p.title = "Quay lại hoàn tất giỏ hàng"; p.discountPercent = 5; p.maxDiscount = 200_000; p.isPublic = false;
            p.description = "Gửi kèm email nhắc giỏ hàng bị bỏ quên."; promos.save(p);
        }
    }
}
