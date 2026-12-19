package com.example.todo;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest // dựng cả app: Controller, Service, Repository, database
@AutoConfigureMockMvc
@Transactional // mỗi test xong tự rollback, không để lại dữ liệu
class TodoControllerTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	UserRepository users;

	long userId;

	@BeforeEach
	void createOwner() {
		userId = users.save(new User("tester")).getId();
	}

	// Tạo một Todo qua API, trả về id do server cấp
	private long createTodo(String title) throws Exception {
		String body = mockMvc.perform(post("/todos")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"" + title + "\",\"done\":false,\"userId\":" + userId + "}"))
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

	@Test
	void createReturns201WithGeneratedId() throws Exception {
		mockMvc.perform(post("/todos")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Học Spring\",\"done\":false,\"userId\":" + userId + "}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").value("Học Spring"))
				.andExpect(jsonPath("$.done").value(false));
	}

	@Test
	void getByIdReturnsTheTodo() throws Exception {
		long id = createTodo("Đọc sách");
		mockMvc.perform(get("/todos/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Đọc sách"));
	}

	@Test
	void getUnknownIdReturns404() throws Exception {
		mockMvc.perform(get("/todos/999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void listContainsCreatedTodo() throws Exception {
		createTodo("Việc trong danh sách");
		mockMvc.perform(get("/todos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[*].title", hasItem("Việc trong danh sách")));
	}

	@Test
	void listFiltersAndReturnsPageInfo() throws Exception {
		createTodo("Tìm thấy tôi");
		createTodo("Việc khác");
		mockMvc.perform(get("/todos?keyword=tìm&done=false&page=0&size=1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Tìm thấy tôi"))
				.andExpect(jsonPath("$.page.size").value(1))
				.andExpect(jsonPath("$.page.totalElements").value(1));
	}

	@Test
	void listWithBadPagingDoesNotFail() throws Exception {
		mockMvc.perform(get("/todos?page=-1&size=-1"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/todos?page=2147483647&size=100"))
				.andExpect(status().isOk());
	}

	@Test
	void sortByTitleReturnsSorted() throws Exception {
		createTodo("B");
		createTodo("A");
		mockMvc.perform(get("/todos?sort=title"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("A"))
				.andExpect(jsonPath("$.content[1].title").value("B"));
		mockMvc.perform(get("/todos?sort=id"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("B"))
				.andExpect(jsonPath("$.content[1].title").value("A"));
		mockMvc.perform(get("/todos?sort=unknown"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("B"))
				.andExpect(jsonPath("$.content[1].title").value("A"));
	}

	@Test
	void updateChangesTitleAndDone() throws Exception {
		long id = createTodo("Cũ");
		mockMvc.perform(put("/todos/" + id)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Mới\",\"done\":true,\"userId\":" + userId + "}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(id))
				.andExpect(jsonPath("$.title").value("Mới"))
				.andExpect(jsonPath("$.done").value(true));
	}

	@Test
	void updateUnknownIdReturns404() throws Exception {
		mockMvc.perform(put("/todos/999999")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"X\",\"done\":false,\"userId\":" + userId + "}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteReturns204ThenTodoIsGone() throws Exception {
		long id = createTodo("Xoá tôi");
		mockMvc.perform(delete("/todos/" + id))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/todos/" + id))
				.andExpect(status().isNotFound());
	}

	@Test
	void deleteUnknownIdReturns404() throws Exception {
		mockMvc.perform(delete("/todos/999999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void markDoneSetsDoneTrueAndKeepsTitle() throws Exception {
		long id = createTodo("Giữ tên");                    // 1. chuẩn bị: tạo Todo (done=false)

		mockMvc.perform(patch("/todos/" + id + "/done"))    // 2. hành động: gọi API
				.andExpect(status().isOk())                 // 3. kiểm tra mã trạng thái
				.andExpect(jsonPath("$.done").value(true))  //    done đã đổi
				.andExpect(jsonPath("$.title").value("Giữ tên")); // title không bị mất
	}

	@Test
	void countReturnsNumberInJsonObject() throws Exception {
		createTodo("Đếm tôi");
		mockMvc.perform(get("/todos/count"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.count").isNumber());
	}

	@Test
	void markDoneUnknownIdReturns404() throws Exception {
		mockMvc.perform(patch("/todos/999999/done"))
				.andExpect(status().isNotFound());
	}

	@Test
	void pendingReturnsOnlyNotDoneTodos() throws Exception {
		long doneId = createTodo("Đã xong");
		mockMvc.perform(patch("/todos/" + doneId + "/done"));
		createTodo("Chưa xong");

		mockMvc.perform(get("/todos/pending"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].done", everyItem(is(false))))
				.andExpect(jsonPath("$[*].title", hasItem("Chưa xong")))
				.andExpect(jsonPath("$[*].title", not(hasItem("Đã xong"))));
	}

	// ---- Bài 6: kiểm tra dữ liệu đầu vào và xử lý lỗi ----

	private void assertCreateRejected(String json) throws Exception {
		mockMvc.perform(post("/todos").contentType(MediaType.APPLICATION_JSON).content(json))
				.andExpect(status().isBadRequest());
	}

	@Test
	void createWithBlankTitleReturns400WithFieldError() throws Exception {
		mockMvc.perform(post("/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"   \",\"done\":false,\"userId\":" + userId + "}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errors.title").exists());
	}

	@Test
	void createWithMissingTitleReturns400() throws Exception {
		assertCreateRejected("{\"done\":false,\"userId\":" + userId + "}");
	}

	@Test
	void createWithTitleLongerThan255Returns400() throws Exception {
		assertCreateRejected("{\"title\":\"" + "x".repeat(256) + "\",\"done\":false,\"userId\":" + userId + "}");
	}

	@Test
	void createWithMalformedJsonReturns400() throws Exception {
		assertCreateRejected("{\"title\": ");
	}

	@Test
	void updateWithBlankTitleReturns400() throws Exception {
		long id = createTodo("Cũ");
		mockMvc.perform(put("/todos/" + id).contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"\",\"done\":true,\"userId\":" + userId + "}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void nonNumericIdReturns400() throws Exception {
		mockMvc.perform(get("/todos/abc"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void unknownIdReturns404WithProblemBody() throws Exception {
		mockMvc.perform(get("/todos/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.detail").value("Không tìm thấy Todo 999999"));
	}

	@Test
	void createDuplicateTitleReturns409() throws Exception {
		createTodo("Hoc Spring");

		mockMvc.perform(post("/todos")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"HOC SPRING\",\"done\":false,\"userId\":" + userId + "}"))   // cùng tên, khác hoa thường
				.andExpect(status().isConflict());
	}

	@Test
	void updateKeepingSameTitleReturns200() throws Exception {
		long id = createTodo("Giữ nguyên");
		mockMvc.perform(put("/todos/" + id)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Giữ nguyên\",\"done\":true,\"userId\":" + userId + "}"))
				.andExpect(status().isOk());
	}
}
