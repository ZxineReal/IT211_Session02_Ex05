package com.example.session02_ex05.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeFateRequest {
    @NotBlank(message = "Mục tiêu không được để trống")
    private String target;

    @NotBlank(message = "Trạng thái mới không được để trống")
    private String newStatus;
}
