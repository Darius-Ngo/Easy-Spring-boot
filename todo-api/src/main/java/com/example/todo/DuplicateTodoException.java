package com.example.todo;

public class DuplicateTodoException extends RuntimeException {

	public DuplicateTodoException(String title) {
		super("Todo với tiêu đề '" + title + "' đã tồn tại");
	}
}
