package com.example.todo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

// Chỉ khai báo interface, Spring Data tự viết phần cài đặt
//Có sẵn save, findById, findAll, existsById, deleteById, count.
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByDoneFalse();
}
