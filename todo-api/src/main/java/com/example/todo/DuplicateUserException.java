package com.example.todo;

public class DuplicateUserException extends RuntimeException {

	public DuplicateUserException(String username) {
		super("Tên đăng nhập '" + username + "' đã tồn tại");
	}
}
