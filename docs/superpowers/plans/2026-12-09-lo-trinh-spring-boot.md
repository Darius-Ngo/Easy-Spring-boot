# Kế hoạch: học Spring Boot qua app Todo

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans. Mỗi lượt chỉ làm MỘT task (một bài), rồi dừng chờ người học.

**Goal:** REST API Todo trong `todo-api/`, lớn dần qua 9 bài.
**Architecture:** Controller → Service → Repository.
**Tech Stack:** Java 21, Spring Boot 4.x, Gradle wrapper, H2, PostgreSQL (từ bài 7).
**Spec:** `docs/superpowers/specs/2026-12-09-lo-trinh-spring-boot-design.md`

## Global Constraints
- Package gốc: `com.example.todo`
- Mỗi bài có `lessons/bai-XX.md`: khái niệm, giải thích code, cách chạy, một bài tập. Tiếng Việt, ngắn.
- Mỗi bài: viết test trước, thấy fail, viết code, thấy pass, chạy app và gọi thử bằng `todo-api/requests.http`.
- Chỉ thêm thư viện khi bài đó cần. Thư mục không phải git repo: bỏ bước commit.

## Review Focus
- Id không tồn tại: trả 404, không phải 500 (bài 2, 6)
- Title rỗng hoặc thiếu: trả 400 (bài 6)
- JSON sai cú pháp: trả 400 (bài 6)
- Tham số phân trang âm hoặc quá lớn: không trả 500 (bài 5)
- User đọc hoặc sửa Todo của người khác qua id: trả 404 (bài 9)

## Các task
- [x] **Bài 1:** tạo project từ start.spring.io (dependency `web`); `HelloController`: `GET /hello` → `{"message":"Xin chào Spring"}`
- [x] **Bài 2:** `record Todo(Long id, String title, boolean done)`; `TodoController` CRUD tại `/todos`, lưu trong Map; tạo trả 201, xoá trả 204, không thấy trả 404
- [x] **Bài 3:** chuyển logic sang `TodoService` (`findAll`, `findById`, `create`, `update`, `delete`), tiêm qua constructor
- [x] **Bài 4:** `Todo` thành JPA entity; `TodoRepository extends JpaRepository<Todo, Long>`; H2
- [x] **Bài 5:** `GET /todos?keyword=&done=&page=0&size=10`
- [x] **Bài 6:** `@NotBlank` cho title; `@RestControllerAdvice` trả `ProblemDetail` 400/404
- [ ] **Bài 7:** (xong phần quan hệ; còn chuyển PostgreSQL) chuyển sang PostgreSQL (kiểm tra máy có PostgreSQL hoặc Docker chưa, hỏi trước khi cài); entity `User`, `Todo` many-to-one `User`
- [ ] **Bài 8:** unit test `TodoService` (Mockito), test web, test repository
- [ ] **Bài 9:** Spring Security HTTP Basic, mật khẩu BCrypt, mỗi user chỉ thấy Todo của mình
