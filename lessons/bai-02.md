# Bài 2: Controller và JSON (CRUD Todo)

## CRUD là gì
4 thao tác cơ bản với dữ liệu, mỗi thao tác ứng với một HTTP method:

| Việc | Method | URL | Kết quả thành công |
|---|---|---|---|
| Xem danh sách | GET | `/todos` | 200 |
| Xem một cái | GET | `/todos/5` | 200, hoặc **404** nếu không có |
| Tạo | POST | `/todos` | **201** Created |
| Sửa | PUT | `/todos/5` | 200, hoặc 404 |
| Xoá | DELETE | `/todos/5` | **204** No Content, hoặc 404 |

## Giải thích code

**`Todo.java`: dữ liệu**
```java
public record Todo(Long id, String title, boolean done) {}
```
`record` là class chỉ chứa dữ liệu, Java tự sinh constructor và getter (`todo.title()`).

**`TodoController.java`: các API**
```java
@RestController
@RequestMapping("/todos")        // mọi API trong class này bắt đầu bằng /todos
public class TodoController {
```

```java
@PostMapping
public ResponseEntity<Todo> create(@RequestBody Todo request) { ... }
```
- `@RequestBody`: Spring đọc JSON client gửi lên và đổi thành object `Todo`.
- Kết quả trả về được đổi ngược lại thành JSON. Việc đổi qua lại này do thư viện Jackson làm.
- `ResponseEntity`: cho bạn tự chọn **mã trạng thái** (201, 404, 204...) thay vì luôn trả 200.

```java
private final Map<Long, Todo> store = new ConcurrentHashMap<>();
private final AtomicLong nextId = new AtomicLong(1);
```
- Dữ liệu tạm nằm trong `Map`. Tắt app là mất hết, bài 4 sẽ chuyển sang database.
- Controller chỉ có **một object** cho cả app, nên `store` được dùng chung cho mọi request. Vì nhiều request chạy cùng lúc nên dùng `ConcurrentHashMap` và `AtomicLong` (an toàn khi chạy song song).
- Server cấp `id`, nên client gửi lên `id` nào cũng bị bỏ qua.

## Test
`TodoControllerTest` dùng `MockMvc` để giả lập request mà không cần mở cổng thật. 8 test, mỗi test một hành vi (kể cả các trường hợp 404).

## Tự chạy
```powershell
cd todo-api
.\gradlew.bat bootRun
```
Mở [requests.http](../todo-api/requests.http) trong VS Code, bấm **Send Request** phía trên mỗi khối. Thử theo thứ tự: tạo, xem danh sách, sửa, xoá, rồi xem lại.

## Bài tập
Thêm `PATCH /todos/{id}/done` để đánh dấu hoàn thành mà không cần gửi body.
Gợi ý: `@PatchMapping`, trả 404 nếu không có id. Viết test trước.
