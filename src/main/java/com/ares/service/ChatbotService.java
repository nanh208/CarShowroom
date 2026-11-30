package com.ares.service;

import com.ares.model.Car;
import com.ares.model.ChatIntent;
import com.ares.repository.CarRepository;
import com.ares.repository.ChatIntentRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.*;

@Service
public class ChatbotService {
    private final ChatIntentRepository intents;
    private final CarRepository cars;

    public ChatbotService(ChatIntentRepository intents, CarRepository cars) {
        this.intents = intents;
        this.cars = cars;
    }

    public Map<String, Object> replyFor(String message) {
        String norm = normalize(message);
        for (ChatIntent intent : intents.findByActiveTrueOrderByPriorityDescIdAsc()) {
            for (String kw : intent.getKeywords().split(",")) {
                String k = normalize(kw);
                if (!k.isBlank() && norm.contains(k)) {
                    return Map.of("matched", intent.getName(), "reply", intent.getReply(), "products", List.of());
                }
            }
        }
        if (norm.contains("ship") || norm.contains("giao hang") || norm.contains("van chuyen")) {
            return Map.of("matched", "shipping", "reply", "ARES Toys miễn phí giao hàng cho đơn từ 500.000đ. Nội thành giao 1-2 ngày, toàn quốc 2-4 ngày.", "products", List.of());
        }
        if (norm.contains("bao hanh") || norm.contains("doi tra")) {
            return Map.of("matched", "warranty", "reply", "Sản phẩm được hỗ trợ đổi trả miễn phí trong 7 ngày nếu lỗi nhà sản xuất và bảo hành phụ kiện RC theo quy định.", "products", List.of());
        }
        List<Car> hits = cars.findByNameContainingIgnoreCase(message.trim()).stream().filter(Car::isActive).limit(3).toList();
        if (!hits.isEmpty()) {
            return Map.of("matched", "catalog", "reply", "Mình tìm thấy các mẫu phù hợp với từ khóa của bạn:", "products", hits);
        }
        return Map.of("matched", "fallback", "reply", "Cảm ơn bạn đã nhắn tin! Bạn có thể hỏi về giá xe mô hình, xe RC, phí ship hoặc bấm gặp nhân viên tư vấn.", "products", List.of());
    }

    private static String normalize(String input) {
        if (input == null) return "";
        String n = Normalizer.normalize(input.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "").replace('\u0111', 'd').trim();
    }
}
