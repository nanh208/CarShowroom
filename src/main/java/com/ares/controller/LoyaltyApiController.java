package com.ares.controller;

import com.ares.model.*;
import com.ares.repository.*;
import com.ares.service.NotifyService;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
public class LoyaltyApiController {
    private static final int[] SPIN_REWARDS = {50, 100, 150, 200, 300, 500};

    private final PointTransactionRepository pointsRepo;
    private final LookbookCollectionRepository collections;
    private final PreOrderRepository preOrders;
    private final UserRepository users;
    private final CarRepository cars;
    private final NotifyService notify;
    private final SessionAuth auth;

    public LoyaltyApiController(PointTransactionRepository pointsRepo, LookbookCollectionRepository collections,
                                PreOrderRepository preOrders, UserRepository users, CarRepository cars,
                                NotifyService notify, SessionAuth auth) {
        this.pointsRepo = pointsRepo;
        this.collections = collections;
        this.preOrders = preOrders;
        this.users = users;
        this.cars = cars;
        this.notify = notify;
        this.auth = auth;
    }

    @GetMapping("/api/account/rewards")
    public Map<String, Object> rewards(HttpSession session) {
        User u = auth.requireUser(session);
        return Map.of("points", u.getPoints(), "history", pointsRepo.findByUserIdOrderByIdDesc(u.getId()));
    }

    @PostMapping("/api/account/checkin")
    @Transactional
    public Map<String, Object> checkin(HttpSession session) {
        User u = auth.requireUser(session);
        u.setPoints(u.getPoints() + 50);
        users.save(u);
        PointTransaction tx = new PointTransaction();
        tx.setUserId(u.getId());
        tx.setDelta(50);
        tx.setReason("Điểm danh hàng ngày");
        pointsRepo.save(tx);
        return Map.of("points", u.getPoints(), "earned", 50);
    }

    @PostMapping("/api/account/spin")
    @Transactional
    public Map<String, Object> spin(HttpSession session) {
        User u = auth.requireUser(session);
        int prize = SPIN_REWARDS[new Random().nextInt(SPIN_REWARDS.length)];
        u.setPoints(u.getPoints() + prize);
        users.save(u);
        PointTransaction tx = new PointTransaction();
        tx.setUserId(u.getId());
        tx.setDelta(prize);
        tx.setReason("Vòng quay may mắn");
        pointsRepo.save(tx);
        return Map.of("points", u.getPoints(), "prize", prize);
    }

    @GetMapping("/api/public/collections")
    public List<LookbookCollection> publicCollections() { return collections.findByActiveTrueOrderByIdDesc(); }

    @GetMapping("/api/public/collections/{slug}")
    public Map<String, Object> collectionDetail(@PathVariable String slug) {
        LookbookCollection col = collections.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<Long> ids = new ArrayList<>();
        if (col.getProductIds() != null) {
            for (String s : col.getProductIds().split(",")) {
                try { ids.add(Long.parseLong(s.trim())); } catch (NumberFormatException ignored) {}
            }
        }
        return Map.of("collection", col, "products", ids.isEmpty() ? List.of() : cars.findAllById(ids));
    }

    @GetMapping("/api/admin/collections")
    public List<LookbookCollection> adminCollections(HttpSession s) { auth.requireStaff(s); return collections.findAll(); }

    @PostMapping("/api/admin/collections")
    public LookbookCollection createCollection(@RequestBody LookbookCollection c, HttpSession s) { auth.requireStaff(s); return collections.save(c); }

    @DeleteMapping("/api/admin/collections/{id}")
    public void deleteCollection(@PathVariable Long id, HttpSession s) { auth.requireStaff(s); collections.deleteById(id); }

    @GetMapping("/api/public/upcoming")
    public List<Car> upcoming() {
        return cars.findAll().stream().filter(c -> !Boolean.TRUE.equals(c.getInStock()) && c.isActive()).toList();
    }

    @PostMapping("/api/public/preorders")
    public PreOrder createPreOrder(@RequestBody PreOrder req, HttpSession s) {
        User u = auth.currentOrNull(s);
        if (u != null) req.setUserId(u.getId());
        return preOrders.save(req);
    }

    @GetMapping("/api/account/preorders")
    public List<PreOrder> myPreOrders(HttpSession s) { return preOrders.findByUserIdOrderByIdDesc(auth.requireUser(s).getId()); }

    @GetMapping("/api/admin/preorders")
    public List<PreOrder> adminPreOrders(HttpSession s) { auth.requireStaff(s); return preOrders.findAllByOrderByIdDesc(); }

    @PostMapping("/api/admin/notifications/broadcast")
    public Map<String, Object> broadcast(@RequestBody Map<String, String> body, HttpSession s) {
        auth.requireAdmin(s);
        String title = body.getOrDefault("title", "Thông báo từ ARES Toys");
        String content = body.getOrDefault("body", "");
        String link = body.getOrDefault("link", "/promotions");
        List<User> all = users.findAll();
        all.forEach(u -> notify.send(u, "PROMO", title, content, link));
        return Map.of("sent", all.size());
    }
}
