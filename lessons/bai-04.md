# Bài 4: Lưu vào database bằng Spring Data JPA

## 3 khái niệm
| Tên | Là gì |
|---|---|
| **JPA / Hibernate** | Đổi object Java thành dòng trong bảng, bạn ít phải viết SQL |
| **Entity** | Class ứng với một bảng (`Todo` ↔ bảng `todo`) |
| **Repository** | Nơi đọc/ghi database |
| **H2** | Database nhỏ chạy ngay trong app, không cần cài |

Luồng: `Controller → Service → Repository → Database`

## Code
**Entity** ([Todo.java](../todo-api/src/main/java/com/example/todo/Todo.java)): `@Entity` là bảng, `@Id` là khoá chính, `@GeneratedValue` để database tự tăng id. Entity không dùng `record` được vì JPA cần constructor rỗng và cần sửa được field.

**Repository:** chỉ cần khai báo, không viết cài đặt.
```java
public interface TodoRepository extends JpaRepository<Todo, Long> {}
```
Có sẵn `save`, `findById`, `findAll`, `existsById`, `deleteById`, `count`.

| Repository | SQL tương ứng |
|---|---|
| `findAll()` | `SELECT * FROM todo` |
| `save(todoMới)` | `INSERT INTO todo ...` |
| `deleteById(1L)` | `DELETE FROM todo WHERE id = 1` |

**`@Transactional`:**
```java
@Transactional
public Optional<Todo> markDone(Long id) {
    return repository.findById(id).map(todo -> {
        todo.setDone(true);   // không gọi save()
        return todo;
    });
}
```
Trong một transaction, JPA theo dõi object đã đọc ra. Khi method kết thúc, nó thấy object bị sửa và tự chạy `UPDATE`. Gọi là *dirty checking*.

**`TodoRequest`:** dữ liệu client gửi lên, tách khỏi Entity để client không tự đặt được `id`.

## Cấu hình (`application.properties`)
```properties
spring.datasource.url=jdbc:h2:file:./data/tododb   # lưu vào file
spring.jpa.hibernate.ddl-auto=update               # tự tạo/cập nhật bảng (chỉ dùng khi học)
spring.h2.console.enabled=true                     # trang xem database
```

## Xem database
Chạy app, mở http://localhost:8099/h2-console
- JDBC URL: `jdbc:h2:file:./data/tododb`
- User: `sa`, mật khẩu để trống

Thử: `SELECT * FROM todo;`

**Lưu ý:** H2 ghi xuống file trễ một chút. Tắt app đột ngột ngay sau khi sửa dữ liệu có thể mất thay đổi cuối.

## Test thay đổi thế nào
| Test | Annotation | Dựng gì |
|---|---|---|
| `TodoServiceTest` | `@DataJpaTest` | Chỉ phần database |
| `TodoControllerTest` | `@SpringBootTest` | Cả app |

Test dùng H2 trong bộ nhớ (`src/test/resources/application.properties`) và tự rollback sau mỗi test, không đụng dữ liệu thật.

## Bài tập
Thêm `GET /todos/pending` trả các Todo **chưa** hoàn thành.
Gợi ý: chỉ cần khai báo trong Repository một method tên `findByDoneFalse()`, Spring tự hiểu từ tên. Viết test trước.
