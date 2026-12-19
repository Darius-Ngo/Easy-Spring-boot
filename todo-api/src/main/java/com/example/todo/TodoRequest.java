package com.example.todo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Dữ liệu client được phép gửi lên (không có id)
public record TodoRequest(
		@NotBlank(message = "Tiêu đề không được để trống")
		@Size(max = 255, message = "Tiêu đề tối đa 255 ký tự")
		String title,
		boolean done,
		@NotNull(message = "Thiếu userId")
		Long userId) {
}
