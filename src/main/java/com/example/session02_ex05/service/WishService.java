package com.example.session02_ex05.service;

import com.example.session02_ex05.exception.WishLimitExceededException;
import com.example.session02_ex05.model.WishHistory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class WishService {

    private static int wishCount = 0;
    private final List<WishHistory> history = new ArrayList<>();
    private final Random random = new Random();

    private void checkWishLimit() {
        if (wishCount >= 3) {
            throw new WishLimitExceededException("Thần đèn đã hết lượt ước! Chỉ được phép thực hiện tối đa 3 điều ước.");
        }
    }

    private void recordHistory(String endpoint, String method, String requestSummary, String status, String message) {
        history.add(new WishHistory(LocalDateTime.now(), endpoint, method, requestSummary, status, message));
        if ("SUCCESS".equals(status)) {
            wishCount++;
        }
    }

    // Điều ước 1: Tạo vật phẩm
    public String createItem(String name, String type) {
        checkWishLimit();
        String message = "Thần đèn đã tạo vật phẩm: " + name + " (" + type + "). Nó sẽ mang lại may mắn cho bạn!";
        recordHistory("/api/wish/create-item", "POST", name + " - " + type, "SUCCESS", message);
        return message;
    }

    // Điều ước 2: Thay đổi vận mệnh
    public String changeFate(String target, String newStatus) {
        checkWishLimit();
        String message = "Vận mệnh của '" + target + "' đã được thay đổi thành: " + newStatus + ". Chúc bạn thành công!";
        recordHistory("/api/wish/change-fate", "PUT", target + " → " + newStatus, "SUCCESS", message);
        return message;
    }

    // Điều ước 3: Biết trước tương lai
    public String getFortune(String topic) {
        checkWishLimit();
        String[] fortunes = {
                "Bạn sẽ gặp một cơ hội lớn trong 30 ngày tới.",
                "Hãy tin vào bản thân, thành công đang đến gần.",
                "Người bạn thân sẽ mang lại tin vui bất ngờ.",
                "Công việc hiện tại sẽ mở ra con đường thăng tiến."
        };
        String fortune = fortunes[random.nextInt(fortunes.length)];
        String message = topic != null
                ? "Về " + topic + ": " + fortune
                : fortune;

        recordHistory("/api/wish/fortune", "GET", "topic=" + topic, "SUCCESS", message);
        return message;
    }

    public List<WishHistory> getHistory() {
        return new ArrayList<>(history);
    }

    public int getRemainingWishes() {
        return Math.max(0, 3 - wishCount);
    }
}
