package com.ares.controller;

import com.ares.model.ChatIntent;
import com.ares.repository.ChatIntentRepository;
import com.ares.service.ChatbotService;
import com.ares.service.SessionAuth;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
public class BotApiController {
    private final ChatbotService bot;
    private final ChatIntentRepository intents;
    private final SessionAuth auth;

    public BotApiController(ChatbotService bot, ChatIntentRepository intents, SessionAuth auth) {
        this.bot = bot;
        this.intents = intents;
        this.auth = auth;
    }

    @PostMapping("/api/public/bot/{session}")
    public Map<String, Object> ask(@PathVariable String session, @RequestBody Map<String, String> body) {
        String msg = body.getOrDefault("message", "").trim();
        if (msg.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nội dung trống");
        return bot.replyFor(msg);
    }

    @GetMapping("/api/admin/bot/intents")
    public List<ChatIntent> listIntents(HttpSession session) {
        auth.requireStaff(session);
        return intents.findAllByOrderByPriorityDescIdAsc();
    }

    @PostMapping("/api/admin/bot/intents")
    public ChatIntent createIntent(@RequestBody ChatIntent req, HttpSession session) {
        auth.requireStaff(session);
        return intents.save(req);
    }

    @PutMapping("/api/admin/bot/intents/{id}")
    public ChatIntent updateIntent(@PathVariable Long id, @RequestBody ChatIntent req, HttpSession session) {
        auth.requireStaff(session);
        ChatIntent cur = intents.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        cur.setName(req.getName());
        cur.setKeywords(req.getKeywords());
        cur.setReply(req.getReply());
        cur.setPriority(req.getPriority());
        cur.setActive(req.isActive());
        return intents.save(cur);
    }

    @DeleteMapping("/api/admin/bot/intents/{id}")
    public void deleteIntent(@PathVariable Long id, HttpSession session) {
        auth.requireStaff(session);
        intents.deleteById(id);
    }

    @PostMapping("/api/admin/bot/test")
    public Map<String, Object> testBot(@RequestBody Map<String, String> body, HttpSession session) {
        auth.requireStaff(session);
        return bot.replyFor(body.getOrDefault("message", ""));
    }
}
