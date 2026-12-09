# Lộ trình học Spring Boot qua app Todo

## Mục đích
Học dùng Spring để làm web. Người học đã biết Java cơ bản và SQL, mới với Spring.
Claude viết code từng bài, chạy thử, rồi giải thích. Giải thích phải ngắn, dễ hiểu, không lan man.

## Cách làm đã chọn
| Cách | Đánh đổi | Kết quả |
|---|---|---|
| A. REST API, một app lớn dần | Sát công việc thực tế, chưa có giao diện | **Đã chọn** |
| B. Web render bằng Thymeleaf | Thấy giao diện ngay, phải học thêm template | Không chọn |
| C. Mỗi chủ đề một demo | Dễ tra lại, không thấy cách ghép các phần | Không chọn |

## Công nghệ (Claude đề xuất)
- Java 21, Spring Boot 4.x, Gradle (dùng wrapper kèm project)
- H2 cho các bài đầu, chuyển sang PostgreSQL ở bài 7
- Thử API bằng file `.http` trong VS Code
- Project nằm ở thư mục `todo-api/`

## Các bài học
| Bài | Nội dung | Xong khi |
|---|---|---|
| 1 | Tạo project, API Hello | Gọi `/hello` có phản hồi |
| 2 | Controller, JSON | CRUD Todo lưu trong bộ nhớ |
| 3 | Service, Dependency Injection | Logic tách khỏi Controller |
| 4 | Spring Data JPA với H2 | Todo được lưu vào database |
| 5 | Tìm kiếm, phân trang | Lọc theo tên, trạng thái, chia trang |
| 6 | Validation, xử lý lỗi | Dữ liệu sai trả về 400 hoặc 404 rõ ràng |
| 7 | PostgreSQL, quan hệ User - Todo | Mỗi Todo thuộc một User |
| 8 | Viết test | `gradlew test` chạy qua |
| 9 | Spring Security | Đăng nhập, chỉ thấy Todo của mình |

## Mỗi bài diễn ra thế nào
1. Claude viết code và chạy thử.
2. Claude ghi `lessons/bai-XX.md`: khái niệm chính, giải thích code, cách tự chạy, một bài tập nhỏ.
3. Dừng lại để người học hỏi hoặc làm bài tập. Chỉ sang bài sau khi được yêu cầu.

## Không làm
- Giao diện frontend, microservices, deploy.
- Không viết trước nhiều bài một lượt.
- Không đưa vào thư viện hay mẫu thiết kế mà bài đang học chưa cần.
