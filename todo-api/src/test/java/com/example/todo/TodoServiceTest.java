package com.example.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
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

	@Autowired
	UserRepository users;

	Long userId;

	@BeforeEach
	void createOwner() {
		userId = users.save(new User("tester")).getId();
	}

	@Test
	void createAssignsDifferentIds() {
		Todo a = service.create("A", false, userId);
		Todo b = service.create("B", false, userId);
		assertTrue(b.getId() > a.getId());
	}

	@Test
	void findByIdReturnsEmptyWhenMissing() {
		assertTrue(service.findById(999L).isEmpty());
	}

	@Test
	void findAllContainsCreated() {
		Todo a = service.create("A", false, userId);
		assertTrue(service.search(null, null, 0, 100, "id").stream().anyMatch(t -> t.getId().equals(a.getId())));
	}

	@Test
	void updateReplacesTitleAndDone() {
		Todo a = service.create("Cũ", false, userId);
		service.update(a.getId(), "Mới", true, userId);
		Todo found = service.findById(a.getId()).orElseThrow();
		assertEquals("Mới", found.getTitle());
		assertTrue(found.isDone());
	}

	@Test
	void updateMissingReturnsEmpty() {
		assertTrue(service.update(999L, "X", false, userId).isEmpty());
	}

	@Test
	void markDoneKeepsTitle() {
		Todo a = service.create("Giữ", false, userId);
		Todo done = service.markDone(a.getId()).orElseThrow();
		assertEquals("Giữ", done.getTitle());
		assertTrue(done.isDone());
	}

	@Test
	void deleteReturnsTrueOnceThenFalse() {
		Todo a = service.create("Xoá", false, userId);
		assertTrue(service.delete(a.getId()));
		assertFalse(service.delete(a.getId()));
	}

	@Test
	void countReturnsCorrectSize() {
		service.create("A", false, userId);
		service.create("B", false, userId);
		assertEquals(2, service.count());
	}

	@Test
	void searchFiltersByKeywordIgnoringCase() {
		service.create("Hoc Spring", false, userId);
		service.create("Di cho", false, userId);
		var page = service.search("SPRING", null, 0, 10, "id");
		assertEquals(1, page.getTotalElements());
		assertEquals("Hoc Spring", page.getContent().get(0).getTitle());
	}

	@Test
	void searchFiltersByDone() {
		service.create("Xong", true, userId);
		service.create("Chua", false, userId);
		var page = service.search(null, true, 0, 10, "id");
		assertEquals(1, page.getTotalElements());
		assertEquals("Xong", page.getContent().get(0).getTitle());
	}

	@Test
	void searchSplitsIntoPages() {
		service.create("1", false, userId);
		service.create("2", false, userId);
		service.create("3", false, userId);
		var second = service.search(null, null, 1, 2, "id");
		assertEquals(3, second.getTotalElements());
		assertEquals(2, second.getTotalPages());
		assertEquals("3", second.getContent().get(0).getTitle());
	}

	@Test
	void searchFixesBadPagingValues() {
		service.create("A", false, userId);
		assertEquals(1, service.search(null, null, -5, 0, "id").getContent().size());
		assertEquals(100, service.search(null, null, 0, 100000, "id").getSize());
		assertTrue(service.search(null, null, Integer.MAX_VALUE, 100, "id").getContent().isEmpty());
	}
}
