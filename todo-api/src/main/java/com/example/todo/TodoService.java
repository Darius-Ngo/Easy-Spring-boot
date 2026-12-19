package com.example.todo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TodoService {

	private final TodoRepository repository;

	private final UserRepository users;

	public TodoService(TodoRepository repository, UserRepository users) {
		this.repository = repository;
		this.users = users;
	}

	private User findUser(Long userId) {
		return users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
	}

	public Page<Todo> search(String keyword, Boolean done, int page, int size, String sort) {
		// Chặn giá trị vô lý từ client để không bị lỗi 500
		int safeSize = Math.clamp(size, 1, 100);
		int safePage = Math.clamp(page, 0, Integer.MAX_VALUE / safeSize);
		String sortField = "title".equals(sort) ? "title" : "id"; // Chỉ cho phép sort theo title hoặc id
		var pageable = PageRequest.of(safePage, safeSize, Sort.by(sortField));
		return repository.search(keyword == null ? "" : keyword, done, pageable);
	}

	public Optional<Todo> findById(Long id) {
		return repository.findById(id);
	}

	public Todo create(String title, boolean done, Long userId) {
		if (repository.existsByTitleIgnoreCase(title)) {
			throw new DuplicateTodoException(title);
		}
		return repository.save(new Todo(title, done, findUser(userId)));
	}

	// Trong transaction, sửa object là đủ: JPA tự UPDATE khi method kết thúc
	@Transactional
	public Optional<Todo> update(Long id, String title, boolean done, Long userId) {
		return repository.findById(id).map(todo -> {
			if (repository.existsByTitleIgnoreCaseAndIdNot(title, id)) {   // trùng với Todo KHÁC
				throw new DuplicateTodoException(title);
			}
			todo.setTitle(title);
			todo.setDone(done);
			todo.setUser(findUser(userId));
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
