package com.example.session02_ex05.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class WishHistory {
    private LocalDateTime timestamp;
    private String endpoint;
    private String method;
    private String requestSummary;
    private String status;
    private String message;
}