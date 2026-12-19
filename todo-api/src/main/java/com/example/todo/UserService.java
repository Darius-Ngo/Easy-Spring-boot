package com.example.todo;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class UserService {

	private final UserRepository users;
	private final TodoRepository todos;

	public UserService(UserRepository users, TodoRepository todos) {
		this.users = users;
		this.todos = todos;
	}

	public User create(String username) {
		if (users.existsByUsernameIgnoreCase(username)) {
			throw new DuplicateUserException(username);
		}
		return users.save(new User(username));
	}

	public List<Todo> findTodos(Long userId) {
		if (!users.existsById(userId)) {
			throw new UserNotFoundException(userId);
		}
		return todos.findByUser_IdOrderById(userId);
	}
}
