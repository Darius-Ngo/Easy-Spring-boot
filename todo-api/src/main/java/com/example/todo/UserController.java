package com.example.todo;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

	private final UserService service;

	public UserController(UserService service) {
		this.service = service;
	}

	@PostMapping
	public ResponseEntity<User> create(@Valid @RequestBody UserRequest request) {
		User user = service.create(request.username());
		return ResponseEntity.created(URI.create("/users/" + user.getId())).body(user);
	}

	@GetMapping("/{id}/todos")
	public List<Todo> todos(@PathVariable Long id) {
		return service.findTodos(id);
	}
}
