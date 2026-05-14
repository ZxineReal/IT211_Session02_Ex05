package com.example.session02_ex05.controller;

import com.example.session02_ex05.model.ChangeFateRequest;
import com.example.session02_ex05.model.CreateItemRequest;
import com.example.session02_ex05.model.WishHistory;
import com.example.session02_ex05.service.WishService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wish")
public class WishController {

    private final WishService wishService;

    public WishController(WishService wishService) {
        this.wishService = wishService;
    }

    @PostMapping("/create-item")
    public ResponseEntity<Map<String, Object>> createItem(@Valid @RequestBody CreateItemRequest request) {
        String message = wishService.createItem(request.getName(), request.getType());
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("remainingWishes", wishService.getRemainingWishes());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/change-fate")
    public ResponseEntity<Map<String, Object>> changeFate(@Valid @RequestBody ChangeFateRequest request) {
        String message = wishService.changeFate(request.getTarget(), request.getNewStatus());
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("remainingWishes", wishService.getRemainingWishes());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/fortune")
    public ResponseEntity<Map<String, Object>> getFortune(@RequestParam(required = false) String topic) {
        String message = wishService.getFortune(topic);
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("remainingWishes", wishService.getRemainingWishes());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<WishHistory>> getHistory() {
        return ResponseEntity.ok(wishService.getHistory());
    }

    @GetMapping("/remaining")
    public ResponseEntity<Map<String, Integer>> getRemaining() {
        Map<String, Integer> response = new HashMap<>();
        response.put("remainingWishes", wishService.getRemainingWishes());
        return ResponseEntity.ok(response);
    }
}
