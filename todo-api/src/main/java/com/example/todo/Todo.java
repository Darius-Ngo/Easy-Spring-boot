package com.example.todo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity // class này ứng với một bảng trong database
public class Todo {

	@Id // khoá chính
	@GeneratedValue(strategy = GenerationType.IDENTITY) // database tự tăng
	private Long id;

	private String title;

	private boolean done;

	@ManyToOne(fetch = FetchType.LAZY) // nhiều Todo thuộc một User
	@JoinColumn(name = "user_id") // cột khoá ngoại trong bảng todo
	@JsonIgnore // không đưa cả object User vào JSON, chỉ trả userId
	private User user;

	protected Todo() {
		// JPA bắt buộc có constructor rỗng
	}

	public Todo(String title, boolean done, User user) {
		this.title = title;
		this.done = done;
		this.user = user;
	}

	public Long getId() {
		return id;
	}

	// null với Todo tạo từ trước bài 7
	public Long getUserId() {
		return user == null ? null : user.getId();
	}

	public void setUser(User user) {
		this.user = user;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public boolean isDone() {
		return done;
	}

	public void setDone(boolean done) {
		this.done = done;
	}
}
