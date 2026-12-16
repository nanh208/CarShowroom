package com.ares.shop.web;

import com.ares.shop.model.Enums;
import com.ares.shop.model.User;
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

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderAndSupportFlowTest {

    private static final AtomicLong SEQ = new AtomicLong(System.nanoTime() % 1_000_000_000L);

    @Autowired MockMvc mvc;
    @Autowired UserRepo users;
    @Autowired PasswordEncoder enc;
    @Autowired JwtService jwt;

    final ObjectMapper json = new ObjectMapper();

    private User makeUser(Enums.Role role) {
        User u = new User();
        u.email = "flow-" + role.name().toLowerCase() + "-" + SEQ.incrementAndGet() + "@test.ares";
        u.fullName = "Flow " + role.name();
        u.password = enc.encode("Pass123!");
        u.role = role;
        return users.save(u);
    }

    @Test
    void customerCreatesAndRepliesToSupportTicketAndStaffAnswers() throws Exception {
        String userTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));
        String otherUserTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));
        String staffTok = "Bearer " + jwt.generate(makeUser(Enums.Role.STAFF));

        // Short content rejected
        mvc.perform(post("/api/tickets")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "subject", "Hỏi về đơn",
                                "category", "Vận chuyển",
                                "content", "Quá ngắn"
                        ))))
                .andExpect(status().isBadRequest());

        // Valid ticket created
        var res = mvc.perform(post("/api/tickets")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "subject", "Kiểm tra thời gian giao hàng",
                                "category", "Vận chuyển",
                                "content", "Nhờ shop kiểm tra giúp thời gian giao hàng dự kiến tới Hải Phòng.",
                                "attachments", List.of()
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").exists())
                .andReturn();

        var created = json.readTree(res.getResponse().getContentAsString());
        String code = created.get("code").asText();
        long id = created.get("id").asLong();

        // Other customer cannot access ticket
        mvc.perform(get("/api/tickets/" + code).header("Authorization", otherUserTok))
                .andExpect(status().isNotFound());

        // Staff replies to ticket
        mvc.perform(post("/api/admin/tickets/" + id + "/reply")
                        .header("Authorization", staffTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("content", "Đơn sẽ được giao trong 1-2 ngày tới."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ANSWERED"));

        // Customer closes ticket
        mvc.perform(post("/api/tickets/" + code + "/reply")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("status", "CLOSED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"));
    }

    @Test
    void liveChatAutoGreetsOnFirstMessageAndRejectsBlankMessage() throws Exception {
        String session = "chat-" + SEQ.incrementAndGet();

        mvc.perform(post("/api/chat/" + session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("content", "   ", "customerName", "Khách"))))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/chat/" + session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("content", "Shop còn xe 1:18 không?", "customerName", "Thịnh"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerName").value("Thịnh"));

        mvc.perform(get("/api/chat/" + session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void accountAddressCreateAndDefaultSelectionFlow() throws Exception {
        String userTok = "Bearer " + jwt.generate(makeUser(Enums.Role.USER));

        mvc.perform(post("/api/account/addresses")
                        .header("Authorization", userTok)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of(
                                "label", "Nhà riêng",
                                "receiverName", "Nguyễn Đức Thịnh",
                                "phone", "0901234567",
                                "line", "Võ Nguyên Giáp",
                                "ward", "Kênh Dương",
                                "district", "Lê Chân",
                                "city", "Hải Phòng",
                                "isDefault", false
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isDefault").value(true));

        mvc.perform(get("/api/account/addresses").header("Authorization", userTok))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
