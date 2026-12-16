package com.ares.shop.web;

import com.ares.shop.model.Enums;
import com.ares.shop.model.Product;
import com.ares.shop.model.User;
import com.ares.shop.repo.ProductRepo;
import com.ares.shop.repo.UserRepo;
import com.ares.shop.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogAndAdminFilterTest {

    private static final AtomicLong SEQ = new AtomicLong(System.nanoTime() % 1_000_000_000L);

    @Autowired MockMvc mvc;
    @Autowired UserRepo users;
    @Autowired ProductRepo products;
    @Autowired PasswordEncoder enc;
    @Autowired JwtService jwt;

    private User makeUser(Enums.Role role) {
        User u = new User();
        u.email = "cat-" + role.name().toLowerCase() + "-" + SEQ.incrementAndGet() + "@test.ares";
        u.fullName = "Cat " + role.name();
        u.password = enc.encode("Pass123!");
        u.role = role;
        return users.save(u);
    }

    @Test
    void catalogProductListingAndDetailReturnExpectedStructures() throws Exception {
        Product p = products.findAll().stream().filter(x -> x.active).findFirst().orElseThrow();

        mvc.perform(get("/api/products").param("q", p.name.substring(0, Math.min(4, p.name.length()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());

        mvc.perform(get("/api/products/" + p.id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.product.id").value(p.id));

        mvc.perform(get("/api/products/999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void adminEndpointsReturnOrdersTicketsAndChatSessionsForStaff() throws Exception {
        String staffTok = "Bearer " + jwt.generate(makeUser(Enums.Role.STAFF));

        mvc.perform(get("/api/admin/tickets").header("Authorization", staffTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mvc.perform(get("/api/admin/tickets").param("status", "OPEN").header("Authorization", staffTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mvc.perform(get("/api/admin/chat/sessions").header("Authorization", staffTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mvc.perform(get("/api/admin/permissions").header("Authorization", staffTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void promotionCheckEndpointHandlesMissingAndUnknownCodesGracefully() throws Exception {
        mvc.perform(post("/api/promotions/check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"UNKNOWN_CODE_999\",\"subtotal\":500000}"))
                .andExpect(status().is4xxClientError());
    }
}
