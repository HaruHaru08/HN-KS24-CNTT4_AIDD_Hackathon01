# Quy ước làm việc cho AI Agent — PawCare Clinic

Tài liệu này là nguồn quy tắc bắt buộc khi agent phân tích, cài đặt, sửa mã hoặc chạy dự án trong workspace này.

## 1. Mục tiêu dự án

- Xây dựng ứng dụng quản lý đơn lưu trú thú cưng PawCare.
- Backend: Java 17, Spring Boot 3, Gradle, JPA và MySQL.
- Frontend: React 18, Vite và JavaScript ES Modules.
- Luôn giữ API backend và giao diện frontend có thể ghép nối được với nhau.

## 2. Cấu trúc repository

- `pawcare-clinic/backend/`: Spring Boot application.
- `pawcare-clinic/backend/src/main/java/com/pawcare/`: mã nguồn Java theo cấu trúc controller, service, repository, entity/model và DTO/config nếu cần.
- `pawcare-clinic/backend/src/main/resources/application.properties`: cấu hình ứng dụng.
- `pawcare-clinic/frontend/`: ứng dụng React/Vite.
- `pawcare-clinic/frontend/src/`: mã giao diện React.
- `pawcare-clinic/database/init.sql`: khởi tạo database, dữ liệu seed và cấu trúc bảng.
- `submission.md`: phiếu nộp bài; không thay nội dung khi chưa được yêu cầu.
- `sample-agent.diff`: mã agent sai cần phân tích, không dùng làm nguồn duy nhất cho yêu cầu nghiệp vụ.

## 3. Quy tắc thay đổi mã

- Ưu tiên giải quyết đúng nghiệp vụ, giữ thay đổi nhỏ và dễ rà soát.
- Không tự ý đổi tên field/API đã tồn tại nếu không cần thiết.
- Không commit secret, mật khẩu database, khóa API hoặc dữ liệu nhạy cảm.
- Dùng tên tiếng Anh cho class, method, package và REST resource, tên biến phải có ý nghĩa.
- Không thêm dependency mới nếu thư viện hiện có đã đáp ứng đủ.
- Không chỉnh `build/` hoặc thư mục sinh ra; chỉ thay source, cấu hình và migration/schema.
- Khi thay đổi database, cập nhật đồng bộ entity/model, repository, SQL seed và tài liệu liên quan.
- Khi thay đổi API, cập nhật frontend và xử lý lỗi HTTP trên giao diện.

## 4. Quy tắc REST và lỗi

- Base path API: `/api/**`.
- Dùng HTTP method đúng nghĩa: `GET` đọc, `POST` tạo, `PUT/PATCH` cập nhật và `DELETE` huỷ/xoá.
- Trả JSON có cấu trúc nhất quán; không trả stack trace hoặc thông tin nội bộ cho client.
- Dùng mã trạng thái phù hợp:
  - `200` cho thao tác thành công.
  - `201` cho tài nguyên mới được tạo.
  - `400` cho dữ liệu không hợp lệ.
  - `404` cho tài nguyên không tồn tại.
  - `409` cho vi phạm trạng thái hoặc ràng buộc nghiệp vụ.
- Kiểm tra dữ liệu ở backend; validation frontend không thay thế validation backend.

## 5. Quy ước quy trình PawCare

- Trạng thái đơn: `BOOKED`, `CANCELLED`, `COMPLETED`.
- Giá chuồng: `SMALL` là 200.000 VND/đêm, `LARGE` là 250.000 VND/đêm.
- Đơn chỉ được huỷ hoặc đổi lịch khi đang ở trạng thái `BOOKED`.
- Một đơn đổi lịch tối đa 2 lần; lần thứ 3 phải bị từ chối.
- Khi đổi ngày, kiểm tra công suất theo đúng loại chuồng và ngày nhận mới.
- Công thức phí đổi ngày:
  - Đổi sang chính ngày nhận ban đầu: 30% tổng tiền đơn.
  - Đổi sang ngày sớm hơn 1–2 ngày: 15% tổng tiền đơn.
  - Các trường hợp còn lại theo đặc tả bài thi; không tự suy diễn ngoài tài liệu.
- Không cho đặt quá công suất, số lượt, ngày hoặc điều kiện đã quy định.
- Tên thú cưng tìm kiếm: trim khoảng trắng hai đầu và tìm không phân biệt hoa/thường nếu đặc tả yêu cầu.
- Ngày hệ thống sử dụng cấu hình `pawcare.today` / `PAWCARE_TODAY`; không dùng ngày máy khi ngày hệ thống đã được cấu hình.

## 6. Quy tắc kiểm thử

- Bất kỳ thay đổi backend nào đều yêu cầu thêm hoặc cập nhật unit test khi có thể.
- Test ít nhất 1 ca thành công và 1 ca lỗi biên cho mỗi nghiệp vụ mới/sửa.
- Test frontend bằng build; thêm test tương tác nếu dự án có framework test.
- Khi sửa lỗi nghiệp vụ, kiểm tra cả ca lỗi cũ để tránh regression.
- Không báo hoàn thành nếu chưa chạy lệnh build/test phù hợp.

## 7. Lệnh build và chạy

Từ thư mục workspace:

```powershell
cd pawcare-clinic/backend
gradlew.bat test
gradlew.bat bootRun
```

Frontend:

```powershell
cd pawcare-clinic/frontend
npm install
npm run dev
npm run build
```

Database:

```text
Chạy pawcare-clinic/database/init.sql bằng MySQL client trước khi khởi động backend nếu database cần seed lại.
```

## 8. Quy trình trước và sau khi sửa

Trước khi sửa:

1. Đọc file liên quan và xác định luồng dữ liệu end-to-end.
2. Xác nhận API, model/entity, service, repository và UI có liên quan.
3. Kiểm tra build/test hiện tại nếu thay đổi có khả năng ảnh hưởng mã cũ.

Sau khi sửa:

1. Chạy test/build phù hợp.
2. Rà soát `git diff` để phát hiện thay đổi ngoài phạm vi.
3. Báo rõ file đã thay đổi, kết quả test/build và lỗi còn tồn tại nếu có.
4. Không xóa, không ghi đè hoặc reset thay đổi chưa được yêu cầu của người dùng.

## 9. Báo cáo kết quả

- Trả lời ngắn gọn, bằng tiếng Việt.
- Nêu thay đổi chính; không gửi toàn bộ diff trong phản hồi nếu agent đã áp dụng thay đổi.
- Với lỗi, nêu nguyên nhân, file/lệnh liên quan và cách xử lý.
- Không giả định rằng build, test hoặc API đã chạy nếu chưa có bằng chứng thực thi.

## 10. Quy tắc ghi bằng chứng chạy thực tế

- Khi hoàn thành Vấn đề 1, 2 hoặc 3, agent phải ghi kết quả vào mục tương ứng trong `submission.md`.
- Mỗi tình huống phải ghi tách bạch: đầu vào, kết quả thực tế, trạng thái HTTP khi gọi API và dữ liệu JSON/text hoặc thông báo giao diện.
- Phải ghi cả tình huống thành công lẫn tình huống lỗi biên; không ghi chung chung rằng “đã chạy thành công” nếu chưa có bằng chứng đầu ra.
- Không ghi kết quả giả định, kết quả từ dự đoán hoặc output chưa được chạy; chỉ ghi dữ liệu thu được từ lệnh, API hoặc giao diện thực tế.
- Khi có nhiều bước trong cùng ca chạy, ghi đầy đủ chuỗi đầu vào và kết quả theo thứ tự để người chấm có thể tái hiện.

### Vấn đề 1 – Quản lý đơn cốt lõi

Ghi riêng ít nhất các ca sau:

- Liệt kê danh sách đơn thành công.
- Tìm tên với chuỗi có khoảng trắng hai đầu, ví dụ `" milo " `.
- Lọc bằng trạng thái hợp lệ và trạng thái sai.
- Tạo đơn thành công.
- Tạo đơn bị từ chối khi đầy 4 chuồng cùng loại trên cùng ngày nhận.
- Huỷ đơn thành công.
- Huỷ lại đơn đã huỷ hoặc huỷ đơn không ở trạng thái `BOOKED`.

### Vấn đề 2 – Đổi ngày và lịch sử đổi lịch

Ghi riêng các ca sau:

- Đổi ngày với phí 0%.
- Đổi ngày với phí 15%.
- Đổi ngày với phí 30%.
- Từ chối lần đổi thứ 3.
- Từ chối đổi sang ngày mới đã đầy 4 chỗ cùng loại.
- Kiểm tra và ghi lịch sử đổi lịch sau mỗi thay đổi thành công.

### Vấn đề 3 – Hoàn tất đơn và báo cáo

Ghi riêng các ca sau:

- Hoàn tất đơn #2 bằng mã `PAW10` và ghi kết quả giảm giá/thành tiền sau áp dụng.
- Từ chối khi mã giảm giá sai.
- Từ chối khi đơn có số đêm bằng 1.
- Xem báo cáo ngày `2026-12-29`.
- Xem báo cáo ngày `2026-12-26`.

### Mẫu ghi bằng chứng

Khi bổ sung bằng chứng, mỗi ca nên theo cấu trúc:

```text
TÌNH HUỐNG:
- Đầu vào:
- HTTP status / thao tác UI:
- Kết quả thực tế:
- Trạng thái dữ liệu sau chạy:
```
