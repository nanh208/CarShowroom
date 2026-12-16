package com.ares.shop.web;

import com.ares.shop.model.Enums;
import com.ares.shop.model.User;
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
class PublicAndAuthEndpointsTest {

    private static final AtomicLong SEQ = new AtomicLong(System.nanoTime() % 1_000_000_000L);

    @Autowired MockMvc mvc;
    @Autowired UserRepo users;
    @Autowired PasswordEncoder enc;
    @Autowired JwtService jwt;

    private User makeUser(Enums.Role role) {
        User u = new User();
        u.email = "pub-" + role.name().toLowerCase() + "-" + SEQ.incrementAndGet() + "@test.ares";
        u.fullName = "Test " + role.name();
        u.password = enc.encode("Pass123!");
        u.role = role;
        return users.save(u);
    }

    @Test
    void publicCatalogAndAppearanceEndpointsReturnOk() throws Exception {
        mvc.perform(get("/api/options")).andExpect(status().isOk());
        mvc.perform(get("/api/promotions")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/banners")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/flash-sales")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/auctions")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/public/appearance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.effectiveHoliday").exists());
    }

    @Test
    void protectedEndpointsRejectUnauthenticatedRequestsWith401() throws Exception {
        mvc.perform(get("/api/account/orders")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/account/prefs")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/tickets")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/jobs")).andExpect(status().isUnauthorized());
    }

    @Test
    void roleBasedGuardsRejectCustomerFromAdminAndStaffFromAdminOnly() throws Exception {
        String userTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));
        String staffTok = "Bearer " + jwt.generate(makeUser(Enums.Role.STAFF));
        String adminTok = "Bearer " + jwt.generate(makeUser(Enums.Role.ADMIN));

        mvc.perform(get("/api/admin/search?q=TS").header("Authorization", userTok))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/admin/jobs").header("Authorization", staffTok))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/admin/jobs").header("Authorization", adminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobs").exists())
                .andExpect(jsonPath("$.runs").isArray());

        mvc.perform(get("/api/admin/search?q=").header("Authorization", adminTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").isArray())
                .andExpect(jsonPath("$.products").isArray());
    }

    @Test
    void authenticatedUserCanSaveAndReadPreferences() throws Exception {
        String userTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));

        mvc.perform(put("/api/account/prefs/compare")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1, 2]"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/account/prefs")
                        .header("Authorization", userTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compare").isArray());

        mvc.perform(put("/api/account/prefs/invalidKey")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[1]"))
                .andExpect(status().isBadRequest());
    }
}
