# Bài 7 (phần 1): Quan hệ User - Todo

## Ý tưởng
Một User có nhiều Todo, mỗi Todo thuộc **một** User. Trong database là khoá ngoại:

```
users(id, username)        todo(id, title, done, user_id → users.id)
```

## Khai báo quan hệ
```java
@ManyToOne(fetch = FetchType.LAZY)   // nhiều Todo - một User
@JoinColumn(name = "user_id")        // tên cột khoá ngoại
@JsonIgnore                          // không đưa object User vào JSON
private User user;
```
- **`@ManyToOne`:** trong Java bạn giữ cả object `User`, database chỉ lưu `user_id`.
- **`LAZY`:** chỉ đọc bảng `users` khi thật sự cần. Mặc định của `@ManyToOne` là `EAGER` (luôn đọc), thường gây truy vấn thừa.
- **`@JsonIgnore` + `getUserId()`:** JSON chỉ có `userId`, tránh lộ dữ liệu User.

Bảng đặt tên `users` vì `user` là từ khoá của SQL.

## API mới
| API | Việc |
|---|---|
| `POST /users` `{"username":"an"}` | Tạo user (trùng tên → 409) |
| `GET /users/{id}/todos` | Todo của một user |
| `POST /todos` `{"title":..,"done":..,"userId":1}` | `userId` giờ **bắt buộc** |

## Cái bẫy tên method
```java
findByUserIdOrderById      // ❌ lỗi: Could not resolve attribute 'userId'
findByUser_IdOrderById     // ✅ field user, rồi tới id
```
Entity chỉ có field `user`. Vì có thêm getter `getUserId()`, Spring tưởng có thuộc tính `userId`. Dấu `_` chỉ rõ đường đi.

## Lưu ý
- `userId` client tự gửi lên nghĩa là **ai cũng giả làm người khác được**. Bài 9 sẽ lấy user từ đăng nhập và bỏ `userId` khỏi request.

## Tự chạy
```powershell
cd todo-api
.\gradlew.bat test
.\gradlew.bat bootRun
```
Trong [requests.http](../todo-api/requests.http): tạo user trước, rồi mới tạo Todo.

## Bài tập
Hiện hai user khác nhau không được đặt Todo trùng tên. Sửa để chỉ cấm trùng **trong cùng một user**.
Gợi ý: `existsByUser_IdAndTitleIgnoreCase(...)` và bản `...AndIdNot`. Viết test trước: An và Bình cùng tạo "Đi chợ" đều được 201.

## Phần 2 (sắp tới)
Chuyển từ H2 sang PostgreSQL.
