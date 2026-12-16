package com.example.todo;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/todos")
public class TodoController {

	private final TodoService service;

	// Spring thấy cần TodoService nên tự tạo và đưa vào (Dependency Injection)
	public TodoController(TodoService service) {
		this.service = service;
	}

	@GetMapping
	public PagedModel<Todo> list(
			@RequestParam(required = false) String keyword,
			@RequestParam(required = false) Boolean done,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "id") String sort ) {
		return new PagedModel<>(service.search(keyword, done, page, size, sort));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Todo> get(@PathVariable Long id) {
		return ResponseEntity.of(service.findById(id));
	}

	@PostMapping
	public ResponseEntity<Todo> create(@RequestBody TodoRequest request) {
		Todo todo = service.create(request.title(), request.done());
		return ResponseEntity.created(URI.create("/todos/" + todo.getId())).body(todo);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Todo> update(@PathVariable Long id, @RequestBody TodoRequest request) {
		return ResponseEntity.of(service.update(id, request.title(), request.done()));
	}

	@PatchMapping("/{id}/done")
	public ResponseEntity<Todo> markDone(@PathVariable Long id) {
		return ResponseEntity.of(service.markDone(id));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	@GetMapping("/count")
	public Map<String, Long> count() {
		return Map.of("count", service.count());
	}

    @GetMapping("/pending")
    public List<Todo> pending() {
        return service.findByDoneFalse();
    }
}
