package com.ares.shop.config;
import com.ares.shop.model.*; import com.ares.shop.repo.*;
import org.springframework.boot.CommandLineRunner; import org.springframework.core.annotation.Order; import org.springframework.stereotype.Component;
import java.time.LocalDate; import java.util.*;
/** Dữ liệu mẫu v12 (chạy được trên DB cũ): bộ sưu tập và mẫu đặt trước. Idempotent. */
@Component @Order(60)
public class V12Seeder implements CommandLineRunner {
    private final LookbookRepo books; private final ProductRepo products;
    public V12Seeder(LookbookRepo books, ProductRepo products) { this.books = books; this.products = products; }
    @Override public void run(String... a) {
        Map<String, Product> sku = new HashMap<>(); products.findAll().forEach(p -> sku.put(p.sku, p));
        if (books.count() == 0 && !sku.isEmpty()) {
            bk("sieu-xe-y", "Siêu xe Ý", "Ferrari · Lamborghini · Pagani", "Những đường cong huyền thoại từ Maranello và Sant'Agata — tuyển chọn mô hình tĩnh tỉ lệ 1:18 đến 1:64 cho kệ trưng bày.", "#c62828", sku, "AR-BBURAGO-F40", "AR-BBURAGO-SF90", "AR-MAISTO-AVENTADOR", "AR-MINIGT-HURACAN", "AR-KYOSHO-COUNTACH");
            bk("jdm-legends", "JDM Legends", "Skyline · Supra · NSX", "Biểu tượng xe Nhật thập niên 90 – nay, từ Tomica đến MiniGT.", "#1565c0", sku, "AR-HW-R34", "AR-MINIGT-SUPRA", "AR-TOMICA-NSX", "AR-TOMICA-LC", "AR-TAMIYA-KIT-GTR");
            bk("off-road", "Off-road & Crawler", "Leo đá, băng đồi, phá bùn", "Xe RC địa hình bền bỉ cho cuối tuần ngoài trời, kèm pin sạc sẵn sàng chạy.", "#2e7d32", sku, "AR-TRAXXAS-TRX4", "AR-TRAXXAS-XMAXX", "AR-WLTOYS-CRAWLER", "AR-TAMIYA-SCORCHER", "AR-TRAXXAS-SLASH", "AR-LIPO-2S");
            bk("qua-cho-be", "Quà cho bé", "Từ 3 tuổi · an toàn · dễ chơi", "Xe mô hình nhỏ, bộ lắp ráp và RC tốc độ vừa phải phù hợp trẻ em.", "#ff6a00", sku, "AR-HW-MONSTER", "AR-HW-911", "AR-TAMIYA-MINI4WD", "AR-KYOSHO-MINIZ", "AR-LEGO-MUSTANG");
        }
        if (products.findAll().stream().noneMatch(p -> Boolean.TRUE.equals(p.preorder))) {
            up("AR-TAMIYA-SCORCHER", "AR-PRE-SCORCHER-50", "Tamiya Sand Scorcher — Bản kỷ niệm 50 năm", 45, 500_000, 8_900_000, sku);
            up("AR-LEGO-CHIRON", "AR-PRE-LEGO-2027", "LEGO Technic Supercar 2027 (đặt trước)", 75, 300_000, 10_500_000, sku);
        }
    }
    private void bk(String slug, String t, String sub, String d, String accent, Map<String, Product> sku, String... skus) {
        Lookbook b = new Lookbook(); b.slug = slug; b.title = t; b.subtitle = sub; b.description = d; b.accent = accent; b.sortOrder = (int) books.count();
        for (String s : skus) if (sku.containsKey(s)) b.productIds.add(sku.get(s).id);
        if (!b.productIds.isEmpty()) { b.cover = sku.get(skus[0]) != null && !sku.get(skus[0]).images.isEmpty() ? sku.get(skus[0]).images.get(0) : null; books.save(b); }
    }
    private void up(String base, String newSku, String name, int days, long deposit, long price, Map<String, Product> sku) {
        Product b = sku.get(base); if (b == null || sku.containsKey(newSku)) return;
        Product p = new Product(); p.name = name; p.sku = newSku; p.brand = b.brand; p.type = b.type; p.grp = b.grp; p.scale = b.scale; p.ageMin = b.ageMin; p.material = b.material;
        p.warrantyMonths = b.warrantyMonths; p.price = price; p.stock = 0; p.baseColor = b.baseColor; p.images = new ArrayList<>(b.images); p.specs = new LinkedHashMap<>(b.specs);
        p.description = "Mẫu sắp ra mắt — " + (b.description == null ? "" : b.description); p.isNew = true; p.preorder = true; p.releaseDate = LocalDate.now().plusDays(days); p.preorderDeposit = deposit;
        products.save(p);
    }
}
