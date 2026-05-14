# Phân tích thiết kế Web Service "Thần Đèn"

## 1. Ý tưởng tổng quát
"Thần Đèn" là một Web Service cho phép người dùng thực hiện tối đa 3 điều ước trong suốt vòng đời của ứng dụng (in-memory). Mỗi API endpoint đại diện cho một loại điều ước khác nhau. Thần đèn sẽ xử lý thông minh, phản hồi rõ ràng và giải thích chi tiết khi không thể thực hiện điều ước.

## 2. Thiết kế 3 API Endpoints (3 Điều Ước)

| STT | Tên Điều Ước              | Endpoint                    | Method | Mô tả                                      | Input                                      | Output thành công                     |
|-----|---------------------------|-----------------------------|--------|--------------------------------------------|--------------------------------------------|---------------------------------------|
| 1   | Tạo vật phẩm thần kỳ      | /api/wish/create-item       | POST   | Tạo một món đồ mới                         | JSON: { "name": "...", "type": "..." }    | Thông tin vật phẩm đã tạo             |
| 2   | Thay đổi vận mệnh         | /api/wish/change-fate       | PUT    | Thay đổi trạng thái của một mục tiêu       | JSON: { "target": "...", "newStatus": "..." } | Kết quả sau khi thay đổi              |
| 3   | Biết trước tương lai      | /api/wish/fortune           | GET    | Nhận lời tiên tri ngẫu nhiên               | Query param: ?topic=career (tùy chọn)     | Lời tiên tri chi tiết và ý nghĩa      |

### Lý do chọn HTTP Methods:
- **POST**: Dùng cho việc tạo mới (non-idempotent) → Phù hợp với điều ước tạo vật phẩm.
- **PUT**: Dùng để cập nhật/thay đổi trạng thái → Phù hợp với điều ước thay đổi vận mệnh.
- **GET**: Dùng để lấy thông tin (idempotent và an toàn) → Phù hợp với điều ước xem tương lai.

## 3. Quản lý trạng thái & Giới hạn điều ước
- Sử dụng biến static `private static int wishCount = 0;` để theo dõi số lượt đã sử dụng.
- Mỗi request đến 3 endpoint trên đều kiểm tra `wishCount`.
- Nếu `wishCount >= 3`, từ chối ngay lập tức trước khi xử lý logic nghiệp vụ.

## 4. Mã trạng thái HTTP và xử lý lỗi

| Trường hợp                        | HTTP Status | Ví dụ Response                                      | Giải thích |
|-----------------------------------|-------------|-----------------------------------------------------|----------|
| Điều ước thành công               | 200 OK      | { "message": "...", "data": {...} }                | Thực hiện bình thường |
| Hết lượt điều ước (lượt thứ 4)    | 403 Forbidden | { "message": "Thần đèn đã hết lượt ước!" }        | Business Logic Error |
| Dữ liệu đầu vào không hợp lệ      | 400 Bad Request | { "message": "Tên vật phẩm không được để trống" } | Validation Error |
| Method hoặc endpoint không tồn tại | 405 / 404   | -                                                   | Spring Boot xử lý mặc định |

## 5. Lưu trữ và truy xuất lịch sử điều ước
- Sử dụng `List<WishHistory>` trong bộ nhớ (static hoặc Spring @Component).
- Mỗi bản ghi lưu thông tin:
    - timestamp
    - endpoint
    - method
    - request data (tóm tắt)
    - status (SUCCESS / REJECTED)
    - message phản hồi
- Cung cấp endpoint GET `/api/wish/history` để xem toàn bộ lịch sử.

## 6. Xử lý lỗi tập trung
- Sử dụng `@ControllerAdvice` + `@ExceptionHandler` để tạo GlobalExceptionHandler.
- Xử lý các exception: `MethodArgumentNotValidException` (400), `WishLimitExceededException` (403 tùy chỉnh).

Thiết kế này đảm bảo API rõ ràng, dễ sử dụng, an toàn và tuân thủ RESTful principles.