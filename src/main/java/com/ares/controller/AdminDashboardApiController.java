package com.ares.controller;

import com.ares.model.Car;
import com.ares.model.CustomerOrder;
import com.ares.repository.*;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminDashboardApiController {
    private final CustomerOrderRepository orders;
    private final CarRepository cars;
    private final UserRepository users;
    private final SupportTicketRepository tickets;
    private final ProductQuestionRepository questions;
    private final SessionAuth auth;

    public AdminDashboardApiController(CustomerOrderRepository orders, CarRepository cars,
                                       UserRepository users, SupportTicketRepository tickets,
                                       ProductQuestionRepository questions, SessionAuth auth) {
        this.orders = orders;
        this.cars = cars;
        this.users = users;
        this.tickets = tickets;
        this.questions = questions;
        this.auth = auth;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats(HttpSession session) {
        auth.requireStaff(session);
        List<CustomerOrder> allOrders = orders.findAll();
        long revenue = allOrders.stream().filter(AdminDashboardApiController::counts).mapToLong(CustomerOrder::getTotal).sum();
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (CustomerOrder o : allOrders) {
            byStatus.merge(o.getStatus(), 1L, Long::sum);
        }
        List<Car> topProducts = cars.findAll().stream().filter(Car::isActive).limit(5).toList();
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("revenue", revenue);
        m.put("orders", allOrders.size());
        m.put("pendingOrders", byStatus.getOrDefault("PENDING", 0L));
        m.put("customers", users.count());
        m.put("products", cars.count());
        m.put("ticketsOpen", tickets.findAll().stream().filter(t -> "OPEN".equals(t.getStatus())).count());
        m.put("questionsOpen", questions.findAll().stream().filter(q -> q.getAnswer() == null).count());
        m.put("ordersByStatus", byStatus);
        m.put("topProducts", topProducts);
        return m;
    }

    @GetMapping("/revenue")
    public List<Map<String, Object>> revenue(@RequestParam(defaultValue = "14") int days, HttpSession session) {
        auth.requireStaff(session);
        int span = Math.max(1, Math.min(90, days));
        List<CustomerOrder> all = orders.findAll();
        List<Map<String, Object>> out = new ArrayList<>();
        LocalDate start = LocalDate.now().minusDays(span - 1);
        for (int i = 0; i < span; i++) {
            LocalDate day = start.plusDays(i);
            long total = all.stream()
                .filter(AdminDashboardApiController::counts)
                .filter(o -> o.getCreatedAt() != null && o.getCreatedAt().toLocalDate().equals(day))
                .mapToLong(CustomerOrder::getTotal).sum();
            out.add(Map.of("date", day.toString(), "revenue", total));
        }
        return out;
    }

    @GetMapping("/kpi")
    public Map<String, Object> kpi(@RequestParam String from, @RequestParam String to, HttpSession session) {
        auth.requireStaff(session);
        LocalDateTime a = LocalDate.parse(from).atStartOfDay();
        LocalDateTime b = LocalDate.parse(to).plusDays(1).atStartOfDay();
        List<CustomerOrder> cur = orders.findAll().stream()
            .filter(o -> o.getCreatedAt() != null && !o.getCreatedAt().isBefore(a) && o.getCreatedAt().isBefore(b))
            .toList();
        long rev = cur.stream().filter(AdminDashboardApiController::counts).mapToLong(CustomerOrder::getTotal).sum();
        return Map.of("orders", cur.size(), "revenue", rev);
    }

    @GetMapping("/orders")
    public List<CustomerOrder> listOrders(HttpSession session) {
        auth.requireStaff(session);
        return orders.findAll();
    }

    @PatchMapping("/orders/{id}/status")
    public CustomerOrder updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session) {
        auth.requireStaff(session);
        CustomerOrder o = orders.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (body.get("status") != null && !body.get("status").isBlank()) {
            o.setStatus(body.get("status").toUpperCase());
        }
        return orders.save(o);
    }

    private static boolean counts(CustomerOrder o) {
        return !"CANCELLED".equalsIgnoreCase(o.getStatus()) && !"RETURNED".equalsIgnoreCase(o.getStatus());
    }
}
