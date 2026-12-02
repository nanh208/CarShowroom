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

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class EngagementApiController {
    private final ProductReviewRepository reviews;
    private final ProductQuestionRepository questions;
    private final UserNotificationRepository notes;
    private final NewsletterSubscriberRepository subs;
    private final WatchAlertRepository alerts;
    private final CarRepository cars;
    private final NotifyService notify;
    private final SessionAuth auth;

    public EngagementApiController(ProductReviewRepository reviews, ProductQuestionRepository questions,
                                   UserNotificationRepository notes, NewsletterSubscriberRepository subs,
                                   WatchAlertRepository alerts, CarRepository cars,
                                   NotifyService notify, SessionAuth auth) {
        this.reviews = reviews;
        this.questions = questions;
        this.notes = notes;
        this.subs = subs;
        this.alerts = alerts;
        this.cars = cars;
        this.notify = notify;
        this.auth = auth;
    }

    @GetMapping("/products/{id}/reviews")
    public Map<String, Object> productReviews(@PathVariable Long id, HttpSession session) {
        List<ProductReview> list = reviews.findByProductIdAndApprovedTrueOrderByCreatedAtDesc(id);
        double avg = list.stream().mapToInt(ProductReview::getRating).average().orElse(0);
        int[] dist = new int[5];
        list.forEach(r -> dist[Math.max(1, Math.min(5, r.getRating())) - 1]++);
        User u = auth.currentOrNull(session);
        return Map.of("items", list, "avg", Math.round(avg * 10) / 10.0, "count", list.size(),
            "dist", dist, "mine", u != null && reviews.existsByProductIdAndUserId(id, u.getId()));
    }

    @GetMapping("/products/reviews/latest")
    public List<Map<String, Object>> latestReviews(@RequestParam(defaultValue = "3") int limit) {
        return reviews.findAllByOrderByCreatedAtDesc().stream()
            .filter(r -> r.isApproved() && r.getRating() >= 4)
            .limit(Math.min(limit, 12))
            .map(r -> Map.<String, Object>of("id", r.getId(), "productId", r.getProductId(),
                "productName", Optional.ofNullable(r.getProductName()).orElse(""),
                "author", Optional.ofNullable(r.getAuthorName()).orElse("Khách"),
                "rating", r.getRating(), "comment", r.getComment(), "createdAt", r.getCreatedAt()))
            .toList();
    }

    @GetMapping("/products/ratings")
    public Map<Long, double[]> ratings() {
        return reviews.findByApprovedTrue().stream().collect(Collectors.groupingBy(ProductReview::getProductId))
            .entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, e -> new double[]{
                Math.round(e.getValue().stream().mapToInt(ProductReview::getRating).average().orElse(0) * 10) / 10.0,
                e.getValue().size()
            }));
    }

    @PostMapping("/products/{id}/reviews")
    public ProductReview addReview(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        User u = auth.requireUser(session);
        Car car = cars.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        int rating = body.get("rating") instanceof Number n ? n.intValue() : 5;
        String comment = String.valueOf(body.getOrDefault("comment", "")).trim();
        if (rating < 1 || rating > 5 || comment.length() < 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đánh giá không hợp lệ");
        }
        if (reviews.existsByProductIdAndUserId(id, u.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bạn đã đánh giá sản phẩm này");
        }
        ProductReview r = new ProductReview();
        r.setProductId(id);
        r.setProductName(car.getName());
        r.setUser(u);
        r.setAuthorName(u.getFullName() != null ? u.getFullName() : u.getUsername());
        r.setRating(rating);
        r.setComment(comment);
        ProductReview saved = reviews.save(r);
        recalcRating(id);
        return saved;
    }

    @PostMapping("/reviews/{id}/helpful")
    public ProductReview markHelpful(@PathVariable Long id) {
        ProductReview r = reviews.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        r.setHelpfulCount(r.getHelpfulCount() + 1);
        return reviews.save(r);
    }

    @GetMapping("/admin/reviews")
    public List<ProductReview> allReviews(HttpSession s) { auth.requireStaff(s); return reviews.findAllByOrderByCreatedAtDesc(); }

    @PatchMapping("/admin/reviews/{id}")
    public ProductReview moderateReview(@PathVariable Long id, @RequestBody Map<String, Boolean> body, HttpSession s) {
        auth.requireStaff(s);
        ProductReview r = reviews.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        r.setApproved(Boolean.TRUE.equals(body.get("approved")));
        ProductReview saved = reviews.save(r);
        recalcRating(r.getProductId());
        return saved;
    }

    @DeleteMapping("/admin/reviews/{id}")
    public void deleteReview(@PathVariable Long id, HttpSession s) {
        auth.requireStaff(s);
        reviews.findById(id).ifPresent(r -> { reviews.delete(r); recalcRating(r.getProductId()); });
    }

    @GetMapping("/products/{id}/questions")
    public List<ProductQuestion> productQuestions(@PathVariable Long id) {
        return questions.findByProductIdAndVisibleTrueOrderByCreatedAtDesc(id);
    }

    @PostMapping("/products/{id}/questions")
    public ProductQuestion ask(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        User u = auth.requireUser(session);
        Car car = cars.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        String q = body.getOrDefault("question", "").trim();
        if (q.length() < 5) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Câu hỏi tối thiểu 5 ký tự");
        ProductQuestion item = new ProductQuestion();
        item.setProductId(id);
        item.setProductName(car.getName());
        item.setUser(u);
        item.setAuthorName(u.getFullName() != null ? u.getFullName() : u.getUsername());
        item.setQuestion(q);
        return questions.save(item);
    }

    @GetMapping("/admin/questions")
    public List<ProductQuestion> allQuestions(HttpSession s) { auth.requireStaff(s); return questions.findAllByOrderByCreatedAtDesc(); }

    @PatchMapping("/admin/questions/{id}")
    public ProductQuestion answerQuestion(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession s) {
        auth.requireStaff(s);
        ProductQuestion q = questions.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (body.get("answer") instanceof String ans && !ans.isBlank()) {
            q.setAnswer(ans.trim());
            q.setAnsweredBy("ARES Toys");
            q.setAnsweredAt(LocalDateTime.now());
            notify.send(q.getUser(), "SYSTEM", "Câu hỏi của bạn đã được trả lời", q.getProductName() + ": " + q.getAnswer(), "/products/" + q.getProductId());
        }
        if (body.get("visible") instanceof Boolean v) q.setVisible(v);
        return questions.save(q);
    }

    @GetMapping("/account/notifications")
    public Map<String, Object> notifications(HttpSession session) {
        User u = auth.requireUser(session);
        return Map.of("items", notes.findTop30ByUserIdOrderByCreatedAtDesc(u.getId()),
            "unread", notes.findByUserIdAndReadFalse(u.getId()).size());
    }

    @PostMapping("/account/notifications/read")
    @Transactional
    public void readNotifications(HttpSession session) {
        User u = auth.requireUser(session);
        List<UserNotification> unread = notes.findByUserIdAndReadFalse(u.getId());
        unread.forEach(n -> n.setRead(true));
        notes.saveAll(unread);
    }

    @PostMapping("/newsletter")
    public Map<String, String> subscribe(@RequestBody Map<String, String> body) {
        String email = Optional.ofNullable(body.get("email")).orElse("").trim();
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email không hợp lệ");
        }
        if (!subs.existsByEmailIgnoreCase(email)) {
            NewsletterSubscriber s = new NewsletterSubscriber();
            s.setEmail(email);
            subs.save(s);
        }
        return Map.of("message", "Đã đăng ký nhận tin. Cảm ơn bạn!");
    }

    @GetMapping("/alerts")
    public List<WatchAlert> myAlerts(HttpSession s) { return alerts.findByUserIdOrderByCreatedAtDesc(auth.requireUser(s).getId()); }

    @PostMapping("/alerts")
    public WatchAlert createAlert(@RequestBody WatchAlert req, HttpSession s) {
        User u = auth.currentOrNull(s);
        if (u != null) req.setUserId(u.getId());
        return alerts.save(req);
    }

    @DeleteMapping("/alerts/{id}")
    public void deleteAlert(@PathVariable Long id, HttpSession s) { auth.requireUser(s); alerts.deleteById(id); }

    private void recalcRating(Long productId) {
        cars.findById(productId).ifPresent(car -> {
            List<ProductReview> list = reviews.findByProductIdAndApprovedTrueOrderByCreatedAtDesc(productId);
            car.setReviewCount(list.size());
            car.setRating(Math.round(list.stream().mapToInt(ProductReview::getRating).average().orElse(5.0) * 10) / 10.0);
            cars.save(car);
        });
    }
}
