package com.example.todo;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class UserControllerTest {

	@Autowired
	MockMvc mockMvc;

	private long createUser(String username) throws Exception {
		String body = mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"" + username + "\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		return ((Number) JsonPath.read(body, "$.id")).longValue();
	}

	private void createTodo(String title, long userId) throws Exception {
		mockMvc.perform(post("/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"" + title + "\",\"done\":false,\"userId\":" + userId + "}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.userId").value(userId));
	}

	@Test
	void duplicateUsernameReturns409() throws Exception {
		createUser("an");
		mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\"AN\"}"))
				.andExpect(status().isConflict());
	}

	@Test
	void blankUsernameReturns400() throws Exception {
		mockMvc.perform(post("/users").contentType(MediaType.APPLICATION_JSON).content("{\"username\":\" \"}"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void userTodosContainOnlyThatUsersTodos() throws Exception {
		long an = createUser("an");
		long binh = createUser("binh");
		createTodo("Việc của An", an);
		createTodo("Việc của Bình", binh);

		mockMvc.perform(get("/users/" + an + "/todos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].title", contains("Việc của An")));
	}

	@Test
	void todosOfUnknownUserReturns404() throws Exception {
		mockMvc.perform(get("/users/999999/todos")).andExpect(status().isNotFound());
	}

	@Test
	void createTodoForUnknownUserReturns404() throws Exception {
		mockMvc.perform(post("/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"X\",\"done\":false,\"userId\":999999}"))
				.andExpect(status().isNotFound());
	}

	@Test
	void createTodoWithoutUserIdReturns400() throws Exception {
		mockMvc.perform(post("/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"X\",\"done\":false}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.userId").exists());
	}
}
