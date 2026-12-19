package com.example.todo;

import java.net.URI;
import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.ResponseStatus;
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
	public Todo get(@PathVariable Long id) {
		return service.findById(id).orElseThrow(() -> new TodoNotFoundException(id));
	}

	@PostMapping
	public ResponseEntity<Todo> create(@Valid @RequestBody TodoRequest request) {
		Todo todo = service.create(request.title(), request.done(), request.userId());
		return ResponseEntity.created(URI.create("/todos/" + todo.getId())).body(todo);
	}

	@PutMapping("/{id}")
	public Todo update(@PathVariable Long id, @Valid @RequestBody TodoRequest request) {
		return service.update(id, request.title(), request.done(), request.userId())
				.orElseThrow(() -> new TodoNotFoundException(id));
	}

	@PatchMapping("/{id}/done")
	public Todo markDone(@PathVariable Long id) {
		return service.markDone(id).orElseThrow(() -> new TodoNotFoundException(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		if (!service.delete(id)) {
			throw new TodoNotFoundException(id);
		}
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
