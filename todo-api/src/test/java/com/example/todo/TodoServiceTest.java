package com.example.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

// @DataJpaTest: dựng phần database (H2 trong bộ nhớ), mỗi test xong tự rollback
@DataJpaTest
@Import(TodoService.class)
class TodoServiceTest {

	@Autowired
	TodoService service;

	@Test
	void createAssignsDifferentIds() {
		Todo a = service.create("A", false);
		Todo b = service.create("B", false);
		assertTrue(b.getId() > a.getId());
	}

	@Test
	void findByIdReturnsEmptyWhenMissing() {
		assertTrue(service.findById(999L).isEmpty());
	}

	@Test
	void findAllContainsCreated() {
		Todo a = service.create("A", false);
		assertTrue(service.findAll().stream().anyMatch(t -> t.getId().equals(a.getId())));
	}

	@Test
	void updateReplacesTitleAndDone() {
		Todo a = service.create("Cũ", false);
		service.update(a.getId(), "Mới", true);
		Todo found = service.findById(a.getId()).orElseThrow();
		assertEquals("Mới", found.getTitle());
		assertTrue(found.isDone());
	}

	@Test
	void updateMissingReturnsEmpty() {
		assertTrue(service.update(999L, "X", false).isEmpty());
	}

	@Test
	void markDoneKeepsTitle() {
		Todo a = service.create("Giữ", false);
		Todo done = service.markDone(a.getId()).orElseThrow();
		assertEquals("Giữ", done.getTitle());
		assertTrue(done.isDone());
	}

	@Test
	void deleteReturnsTrueOnceThenFalse() {
		Todo a = service.create("Xoá", false);
		assertTrue(service.delete(a.getId()));
		assertFalse(service.delete(a.getId()));
	}

	@Test
	void countReturnsCorrectSize() {
		service.create("A", false);
		service.create("B", false);
		assertEquals(2, service.count());
	}
}
