package com.example.todo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
		@NotBlank(message = "Tên đăng nhập không được để trống")
		@Size(max = 50, message = "Tên đăng nhập tối đa 50 ký tự")
		String username) {
}
