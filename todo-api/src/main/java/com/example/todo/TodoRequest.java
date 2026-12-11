package com.example.todo;

// Dữ liệu client được phép gửi lên (không có id)
public record TodoRequest(String title, boolean done) {
}
