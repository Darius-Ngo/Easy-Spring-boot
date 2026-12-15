package com.example.todo;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoService {

	private final TodoRepository repository;

	public TodoService(TodoRepository repository) {
		this.repository = repository;
	}

	public List<Todo> findAll() {
		return repository.findAll();
	}

	public Optional<Todo> findById(Long id) {
		return repository.findById(id);
	}

	public Todo create(String title, boolean done) {
		return repository.save(new Todo(title, done));
	}

	// Trong transaction, sửa object là đủ: JPA tự UPDATE khi method kết thúc
	@Transactional
	public Optional<Todo> update(Long id, String title, boolean done) {
		return repository.findById(id).map(todo -> {
			todo.setTitle(title);
			todo.setDone(done);
			return todo;
		});
	}

	@Transactional
	public Optional<Todo> markDone(Long id) {
		return repository.findById(id).map(todo -> {
			todo.setDone(true);
			return todo;
		});
	}

	@Transactional
	public boolean delete(Long id) {
		if (!repository.existsById(id)) {
			return false;
		}
		repository.deleteById(id);
		return true;
	}

	public long count() {
		return repository.count();
	}

    public List<Todo> findByDoneFalse() {
        return repository.findByDoneFalse();
    }
}
