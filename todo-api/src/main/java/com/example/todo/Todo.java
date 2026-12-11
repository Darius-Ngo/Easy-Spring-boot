package com.example.todo;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // class này ứng với một bảng trong database
public class Todo {

	@Id // khoá chính
	@GeneratedValue(strategy = GenerationType.IDENTITY) // database tự tăng
	private Long id;

	private String title;

	private boolean done;

	protected Todo() {
		// JPA bắt buộc có constructor rỗng
	}

	public Todo(String title, boolean done) {
		this.title = title;
		this.done = done;
	}

	public Long getId() {
		return id;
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
