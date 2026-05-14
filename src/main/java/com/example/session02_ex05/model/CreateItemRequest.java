package com.example.session02_ex05.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateItemRequest {
    @NotBlank(message = "Tên vật phẩm không được để trống")
    private String name;

    @NotBlank(message = "Loại vật phẩm không được để trống")
    private String type;
}