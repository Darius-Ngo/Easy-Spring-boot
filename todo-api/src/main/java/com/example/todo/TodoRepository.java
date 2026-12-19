package com.example.todo;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Chỉ khai báo interface, Spring Data tự viết phần cài đặt
//Có sẵn save, findById, findAll, existsById, deleteById, count.
public interface TodoRepository extends JpaRepository<Todo, Long> {
    List<Todo> findByDoneFalse();
	List<Todo> findByUser_IdOrderById(Long userId); // dấu _ : đi vào field user, rồi tới id
	boolean existsByTitleIgnoreCase(String title); // "không phân biệt hoa thường"
	boolean existsByTitleIgnoreCaseAndIdNot(String title, Long id);
	// Điều kiện nào không truyền (keyword rỗng, done = null) thì được bỏ qua
	@Query("""
			select t from Todo t
			where (:keyword = '' or lower(t.title) like lower(concat('%', :keyword, '%')))
			  and (:done is null or t.done = :done)
			""")
	Page<Todo> search(@Param("keyword") String keyword, @Param("done") Boolean done, Pageable pageable);
}
