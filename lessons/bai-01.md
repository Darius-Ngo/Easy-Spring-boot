# Bài 1: API Hello

## Spring và Spring Boot
- **Spring:** framework tạo và quản lý các object trong app thay bạn.
- **Spring Boot:** Spring đã cấu hình sẵn, kèm web server (Tomcat). Chạy `main` là có web.

## Các file cần quan tâm (trong `todo-api/`)
| File | Vai trò |
|---|---|
| `build.gradle` | Khai báo thư viện. `starter-webmvc` = đủ đồ để làm web |
| `TodoApiApplication.java` | Điểm khởi động (`main`) |
| `HelloController.java` | API đầu tiên |
| `application.properties` | Cấu hình (ở đây: đổi cổng) |
| `HelloControllerTest.java` | Test tự động cho `/hello` |

## Giải thích code
```java
@RestController                  // class này nhận request web, kết quả trả thẳng cho client
public class HelloController {

    @GetMapping("/hello")        // GET /hello sẽ chạy method bên dưới
    public Map<String, String> hello() {
        return Map.of("message", "Xin chào Spring");  // Spring tự đổi Map thành JSON
    }
}
```
Bạn không hề viết `new HelloController()`. Lúc khởi động, Spring quét package `com.example.todo`, thấy `@RestController` thì tự tạo object.

Luồng chạy:
```
Trình duyệt → Tomcat → Spring tìm method khớp "/hello" → hello() → JSON
```

## Tự chạy
Mở terminal trong `todo-api/`:
```powershell
.\gradlew.bat bootRun     # chạy app, dừng bằng Ctrl+C
.\gradlew.bat test        # chạy test
```
Rồi mở http://localhost:8099/hello

`bootRun` đứng ở khoảng 80% là bình thường: app đang chạy.

Cổng mặc định của Spring là 8080, nhưng máy bạn đang có `httpd` (Apache) dùng cổng đó, nên đổi sang 8099.

## Bài tập
Thêm API `GET /hello/{name}` trả về `{"message":"Xin chào <name>"}`.
Gợi ý: dùng `@PathVariable String name`. Sửa code xong phải chạy lại app.
