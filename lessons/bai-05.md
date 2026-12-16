# Bài 5: Tìm kiếm và phân trang

## Mục tiêu
```
GET /todos?keyword=hoc&done=false&page=0&size=10
```
Tham số nào không gửi thì bỏ qua. `page` bắt đầu từ **0**.

## Vì sao phải phân trang
Có 1 triệu Todo mà trả hết một lần thì app và trình duyệt đều chết. Mỗi lần chỉ trả một trang.

## Code

**1. Controller: nhận tham số**
```java
@RequestParam(required = false) String keyword,   // không gửi → null
@RequestParam(defaultValue = "0") int page,       // không gửi → 0
```

**2. Service: chặn giá trị vô lý**
```java
int safeSize = Math.clamp(size, 1, 100);          // ép size vào khoảng 1..100
int safePage = Math.clamp(page, 0, Integer.MAX_VALUE / safeSize);
var pageable = PageRequest.of(safePage, safeSize, Sort.by("id"));
```
- Không chặn thì `page=-1` gây lỗi 500, `size=999999` kéo cả database ra.
- Phải sắp xếp (`Sort`), nếu không thứ tự giữa các trang không chắc chắn.

**Đừng bao giờ tin dữ liệu client gửi lên.**

**3. Repository: tự viết câu truy vấn**
```java
@Query("""
        select t from Todo t
        where (:keyword = '' or lower(t.title) like lower(concat('%', :keyword, '%')))
          and (:done is null or t.done = :done)
        """)
Page<Todo> search(@Param("keyword") String keyword, @Param("done") Boolean done, Pageable pageable);
```
- Đây là **JPQL**: giống SQL nhưng dùng tên class và field (`Todo`, `title`) thay cho tên bảng và cột.
- `:keyword` là tham số, được truyền an toàn (không bị SQL injection).
- `Pageable` → Spring tự thêm `LIMIT/OFFSET` và đếm tổng số.

**Hai cách viết truy vấn:**
| Cách | Khi nào dùng |
|---|---|
| Đặt tên method (`findByDoneFalse`) | Điều kiện đơn giản, cố định |
| `@Query` | Điều kiện phức tạp hoặc tuỳ chọn |

**4. Kết quả trả về (đã đổi so với bài 4)**
```json
{
  "content": [ {"id": 1, "title": "Hoc Spring", "done": false} ],
  "page": {"size": 1, "number": 0, "totalElements": 2, "totalPages": 2}
}
```
`GET /todos` không còn trả mảng trần. Danh sách nằm trong `content`, nên test cũ phải đổi từ `$[*]` sang `$.content[*]`.

## Tự chạy
```powershell
cd todo-api
.\gradlew.bat test
.\gradlew.bat bootRun
```
Dùng [requests.http](../todo-api/requests.http): tạo vài Todo rồi thử tìm kiếm.

## Bài tập
Cho client chọn thứ tự: `GET /todos?sort=title` hoặc `sort=id` (mặc định `id`).
Yêu cầu: giá trị khác (`sort=abc`) thì dùng `id`, không được lỗi 500.
Viết test trước: tạo "B" rồi "A", gọi `sort=title`, mong đợi "A" đứng đầu.
