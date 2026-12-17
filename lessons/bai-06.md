# Bài 6: Kiểm tra dữ liệu và xử lý lỗi

## Vấn đề
Trước bài này, gửi `{"title": ""}` hay JSON hỏng đều không bị chặn đúng cách, và lỗi trả về mỗi nơi một kiểu.

## Hai nửa của bài
| Việc | Công cụ |
|---|---|
| Chặn dữ liệu sai | **Validation**: `@NotBlank`, `@Size`, `@Valid` |
| Trả lỗi thống nhất | **`@RestControllerAdvice`** + `ProblemDetail` |

## 1. Validation
```java
public record TodoRequest(
        @NotBlank(message = "Tiêu đề không được để trống")   // không null, không rỗng, không toàn khoảng trắng
        @Size(max = 255, message = "Tiêu đề tối đa 255 ký tự")
        String title,
        boolean done) {}
```
```java
public ResponseEntity<Todo> create(@Valid @RequestBody TodoRequest request)
```
Thiếu `@Valid` thì các quy tắc ở trên **không được kiểm tra**.

Vì sao `@Size(max = 255)`: cột `title` trong database mặc định dài 255. Không chặn thì title dài hơn gây lỗi 500 từ database.

Cần thư viện `spring-boot-starter-validation` trong `build.gradle`.

## 2. Xử lý lỗi tập trung
Controller không còn tự trả 404. Nó **ném exception**:
```java
return service.findById(id).orElseThrow(() -> new TodoNotFoundException(id));
```
Rồi [GlobalExceptionHandler.java](../todo-api/src/main/java/com/example/todo/GlobalExceptionHandler.java) bắt exception và đổi thành phản hồi:
```java
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(TodoNotFoundException.class)
    ProblemDetail handleNotFound(TodoNotFoundException ex) { ... }
}
```
Lợi ích: một chỗ sửa cho mọi API, Controller gọn hơn.

`extends ResponseEntityExceptionHandler` giúp Spring đã xử lý sẵn: JSON sai cú pháp, `/todos/abc` (id không phải số), method không hỗ trợ... đều ra 400/405 đúng chuẩn.

## `ProblemDetail`: định dạng lỗi chuẩn (RFC 9457)
```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Dữ liệu không hợp lệ",
  "errors": { "title": "Tiêu đề không được để trống" }
}
```
`errors` là phần ta tự thêm để client biết **field nào sai**.

## Bảng mã trạng thái
| Tình huống | Mã |
|---|---|
| Dữ liệu sai, JSON hỏng, id không phải số | **400** |
| Không có Todo với id đó | **404** |
| Lỗi của server (lỗi code, database sập) | 500 |

**400** là lỗi do client, **500** là lỗi do mình. Client gửi sai mà trả 500 là lỗi thiết kế.

## Tự chạy
```powershell
cd todo-api
.\gradlew.bat test
```
Dùng [requests.http](../todo-api/requests.http) gửi `{"title": ""}` và xem phản hồi.

## Bài tập
Tên Todo không được trùng nhau (không phân biệt hoa thường). Trùng thì trả **409 Conflict** với `ProblemDetail`.
Gợi ý: Repository thêm `existsByTitleIgnoreCase(String title)`, Service ném `DuplicateTodoException`, Handler đổi thành 409. Viết test trước.
