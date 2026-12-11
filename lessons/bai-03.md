# Bài 3: Service và Dependency Injection

## Vì sao tách Service
Bài 2, Controller vừa nhận request vừa tự cất dữ liệu. Tách ra:

| Lớp | Việc duy nhất |
|---|---|
| **Controller** | Nhận request HTTP, chọn mã trạng thái (200, 201, 404...) |
| **Service** | Logic nghiệp vụ và dữ liệu |

Lợi ích: test Service không cần web, và bài 4 chỉ đổi chỗ lưu dữ liệu trong Service mà Controller không đổi.

## Dependency Injection (DI)
```java
public class TodoController {
    private final TodoService service;

    public TodoController(TodoService service) {   // Spring tự điền vào đây
        this.service = service;
    }
}
```
- Controller **cần** `TodoService`, nhưng **không tự `new`**. Nó khai báo cần gì qua constructor.
- Lúc khởi động, Spring tạo một `TodoService` (vì class có `@Service`), rồi đưa vào constructor.
- Những object Spring tạo và quản lý gọi là **bean**. `@RestController`, `@Service` đều tạo ra bean.

Lợi ích: khi test có thể đưa Service khác (giả) vào mà không sửa Controller.

## `Optional` thay cho `null`
```java
public Optional<Todo> findById(Long id)
```
`Optional` buộc người gọi xử lý trường hợp "không có". Controller chỉ cần:
```java
return ResponseEntity.of(service.findById(id));  // có → 200, rỗng → 404
```

## Hai loại test trong bài này
| Test | Cách chạy | Tốc độ |
|---|---|---|
| `TodoServiceTest` | `new TodoService()` rồi gọi như class thường | Rất nhanh |
| `TodoControllerTest` | `@WebMvcTest`, Spring dựng một phần app | Chậm hơn |

**Điều thú vị:** sau khi sửa Controller, 10 test cũ lập tức fail với `No qualifying bean of type TodoService`. Lý do: `@WebMvcTest` chỉ nạp Controller, không nạp Service. Cách sửa là thêm `@Import(TodoService.class)`. Đó là lý do ta chạy test sau mỗi thay đổi.

## Tự chạy
```powershell
cd todo-api
.\gradlew.bat test
.\gradlew.bat bootRun
```
Các API trong `requests.http` hoạt động y như bài 2.

## Bài tập
Thêm `GET /todos/count` trả về số lượng Todo, dạng `{"count": 3}`.
Làm theo thứ tự: viết test cho `TodoService.count()` → viết `count()` → viết test Controller → viết endpoint.
Cẩn thận: `/todos/count` và `/todos/{id}` có thể xung đột không? Hãy thử và quan sát.
