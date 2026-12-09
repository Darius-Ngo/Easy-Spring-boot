package com.example.todo;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/todos")
public class TodoController {

	// Tạm lưu trong bộ nhớ (mất khi tắt app). Bài 4 sẽ chuyển sang database.
	private final Map<Long, Todo> store = new ConcurrentHashMap<>();
	private final AtomicLong nextId = new AtomicLong(1);

	@GetMapping
	public List<Todo> list() {
		return List.copyOf(store.values());
	}

	@GetMapping("/{id}")
	public ResponseEntity<Todo> get(@PathVariable Long id) {
		Todo todo = store.get(id);
		return todo == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(todo);
	}

	@PostMapping
	public ResponseEntity<Todo> create(@RequestBody Todo request) {
		long id = nextId.getAndIncrement();
		Todo todo = new Todo(id, request.title(), request.done());
		store.put(id, todo);
		return ResponseEntity.created(URI.create("/todos/" + id)).body(todo);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Todo> update(@PathVariable Long id, @RequestBody Todo request) {
		if (!store.containsKey(id)) {
			return ResponseEntity.notFound().build();
		}
		Todo todo = new Todo(id, request.title(), request.done());
		store.put(id, todo);
		return ResponseEntity.ok(todo);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		return store.remove(id) == null ? ResponseEntity.notFound().build() : ResponseEntity.noContent().build();
	}

	@PatchMapping("/{id}")
	public ResponseEntity<Todo> patch(@PathVariable Long id, @RequestBody Todo request) {
		Todo todo = store.get(id);
		if (todo == null) {	
			return ResponseEntity.notFound().build();
		}
		Todo updatedTodo = new Todo(id, request.title(), request.done());
		store.put(id, updatedTodo);
		return ResponseEntity.ok(updatedTodo);
	}
}
