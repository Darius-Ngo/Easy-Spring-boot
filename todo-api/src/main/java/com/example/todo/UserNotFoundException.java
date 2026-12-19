package com.example.todo;

public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException(Long id) {
		super("Không tìm thấy User " + id);
	}
}
