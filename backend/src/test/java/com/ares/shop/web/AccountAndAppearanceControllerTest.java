package com.ares.shop.web;

import com.ares.shop.model.Enums;
import com.ares.shop.model.Product;
import com.ares.shop.model.User;
import com.ares.shop.repo.ProductRepo;
import com.ares.shop.repo.UserRepo;
import com.ares.shop.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountAndAppearanceControllerTest {

    private static final AtomicLong SEQ = new AtomicLong(System.nanoTime() % 1_000_000_000L);

    @Autowired MockMvc mvc;
    @Autowired UserRepo users;
    @Autowired ProductRepo products;
    @Autowired PasswordEncoder enc;
    @Autowired JwtService jwt;

    final ObjectMapper json = new ObjectMapper();

    private User makeUser(Enums.Role role) {
        User u = new User();
        u.email = "acc-" + role.name().toLowerCase() + "-" + SEQ.incrementAndGet() + "@test.ares";
        u.fullName = "Acc " + role.name();
        u.password = enc.encode("Pass123!");
        u.role = role;
        return users.save(u);
    }

    @Test
    void authenticatedUserCanRecordAndClearRecentlyViewedProducts() throws Exception {
        String userTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));
        Product p = products.findAll().stream().filter(x -> x.active).findFirst().orElseThrow();

        mvc.perform(post("/api/account/viewed/" + p.id).header("Authorization", userTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));

        mvc.perform(get("/api/account/viewed").header("Authorization", userTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());

        mvc.perform(delete("/api/account/viewed").header("Authorization", userTok))
                .andExpect(status().isOk());

        mvc.perform(post("/api/account/viewed/999999999").header("Authorization", userTok))
                .andExpect(status().isNotFound());
    }

    @Test
    void customerProfileAndPointsEndpointsReturnExpectedData() throws Exception {
        String userTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));

        mvc.perform(put("/api/account/profile")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "fullName", "Nguyễn Đức Thịnh",
                                "phone", "0909888777"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Nguyễn Đức Thịnh"));

        mvc.perform(get("/api/account/points").header("Authorization", userTok))
                .andExpect(status().isOk());
    }

    @Test
    void appearanceResetRequiresAdminRole() throws Exception {
        String staffTok = "Bearer " + jwt.generate(makeUser(Enums.Role.STAFF));
        String adminTok = "Bearer " + jwt.generate(makeUser(Enums.Role.ADMIN));

        mvc.perform(delete("/api/admin/appearance").header("Authorization", staffTok))
                .andExpect(status().isForbidden());

        mvc.perform(delete("/api/admin/appearance").header("Authorization", adminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.effectiveHoliday").exists());
    }
}
