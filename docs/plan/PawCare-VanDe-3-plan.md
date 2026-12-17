# Plan triển khai PawCare — Vấn đề 3

Tài liệu này được lập trực tiếp từ `docs/spec/PawCare-VanDe-3.md`.

## Mục tiêu

Thêm hai luồng:

1. Hoàn tất đơn và thanh toán với mã ưu đãi tùy chọn.
2. Báo cáo công suất và doanh thu theo ngày.

## Giai đoạn 1 — Cập nhật schema MySQL

1. Cập nhật `pawcare-clinic/database/init.sql`.
2. Thêm hai cột vào bảng `stays`:

```sql
discount INT NOT NULL DEFAULT 0,
final_amount INT NOT NULL DEFAULT 0
```

3. Không thêm cột `loyalty_code`.
4. Tạo lại database bằng init.sql khi cần seed lại.

**Tiêu chí:** Schema khớp entity và seed dữ liệu không mất nghiệp vụ cũ.

## Giai đoạn 2 — Cập nhật model hoàn tất đơn

1. Thêm field `discount` và `finalAmount` vào `Stay`.
2. Ánh xạ đúng tên cột:
   - `discount`.
   - `final_amount`.
3. Khởi tạo giá trị mặc định là `0`.
4. Giữ nguyên các field hiện có: trạng thái, phí đổi lịch, số lần đổi lịch.

**Tiêu chí:** JPA/Persistence đọc ghi đúng hai trường thanh toán.

## Giai đoạn 3 — Tạo DTO hoàn tất

Tạo request DTO:

```java
class CompleteStayRequest {
    String loyaltyCode;
}
```

Quy tắc:

- `loyaltyCode` có thể null hoặc chuỗi rỗng.
- Không dùng tên/field khác nếu chưa thay đổi đặc tả.

## Giai đoạn 4 — Triển khai API hoàn tất đơn

Endpoint:

```text
PATCH /api/stays/{stayId}/complete
```

Logic backend:

1. Tìm đơn theo `stayId`.
2. Không tồn tại → `404`.
3. Trạng thái khác `BOOKED` → `409`.
4. Chuẩn hoá `loyaltyCode`: null hoặc trim rỗng → mã không áp dụng.
5. Nếu mã không rỗng:
   - Chỉ nhận `PAW10`.
   - Mã sai → `400`.
   - `nights < 2` → `400`.
6. Tính discount:

```text
round(totalPrice * 0.10)
min(discount, 100000)
```

7. Tính:

```text
finalAmount = totalPrice + totalFee - discount
```

8. Cập nhật:
   - `status = COMPLETED`
   - `discount`
   - `finalAmount`
9. Lưu bằng repository.
10. Trả nguyên đơn đã cập nhật với HTTP `200`.

**Tiêu chí:**

- Không nhập mã → discount = 0.
- PAW10 với 2 đêm trở lên → discount đúng và không vượt 100.000.
- Mã sai hoặc PAW10 1 đêm → `400`.
- CANCELLED/COMPLETED → `409`.
- Không tìm thấy → `404`.

## Giai đoạn 5 — Chặn đổi huỷ sau hoàn tất

1. Kiểm tra lại `cancelStay`.
2. Kiểm tra lại `rescheduleStay`.
3. Nếu trạng thái không phải `BOOKED`, cả hai trả `409`.
4. Đảm bảo COMPLETED không còn thay đổi ngày hoặc huỷ.

**Tiêu chí:** Sau hoàn tất, mọi thao tác huỷ/đổi đều bị chặn.

## Giai đoạn 6 — Triển khai báo cáo ngày

Endpoint:

```text
GET /api/reports/daily?date=YYYY-MM-DD
```

Logic:

1. Bắt buộc tham số `date`.
2. Parse nghiêm ngặt `YYYY-MM-DD` bằng lịch hợp lệ.
3. Thiếu/sai ngày → `400`.
4. Không hạn chế ngày theo TODAY.
5. Đếm đơn `BOOKED` theo `checkInDate = date` và tách `SMALL`, `LARGE`.
6. Với mỗi loại:

```text
used = số đơn BOOKED
available = 4 - used
total = 4
```

7. Lấy đơn `COMPLETED` theo `checkInDate = date`.
8. Tính:
   - `completedCount`
   - `originalRevenue = SUM(totalPrice)`
   - `totalRescheduleFee = SUM(totalFee)`
   - `totalDiscount = SUM(discount)`
   - `actualRevenue = SUM(finalAmount)`
9. Trả cấu trúc theo đặc tả.

**Tiêu chí:**

- Công suất SMALL/LARGE đúng used/available/total.
- Doanh thu chỉ tính đơn COMPLETED trùng ngày nhận.
- Ngày không hợp lệ trả `400`.

## Giai đoạn 7 — Repository báo cáo

Cài các truy vấn repository cần thiết:

1. Đếm đơn `BOOKED` theo ngày và loại chuồng.
2. Lấy đơn `COMPLETED` theo ngày nhận chuồng.
3. Có thể gom tính tổng bằng Java stream hoặc truy vấn aggregate nếu phù hợp, nhưng kết quả cuối phải đúng đặc tả.

Không thay đổi endpoint hoặc tên field đã chốt trong spec.

## Giai đoạn 8 — Ghép React

### 8.1 Hoàn tất đơn

1. Thêm trường `loyaltyCode` trong form hoá đơn hoặc action từng đơn.
2. Gọi `PATCH /api/stays/{stayId}/complete`.
3. Body:

```json
{ "loyaltyCode": "PAW10" }
```

hoặc không gửi mã khi không áp dụng.

4. Hiển thị:
   - Trạng thái mới.
   - Discount.
   - FinalAmount.
5. Reload danh sách sau hoàn tất.

### 8.2 Báo cáo

1. Thêm ô nhập hoặc chọn ngày.
2. Gọi `GET /api/reports/daily?date=...`.
3. Hiển thị hai bảng nhỏ:
   - Công suất SMALL và LARGE.
   - Doanh thu COMPLETED theo ngày.
4. Dữ liệu sau reload phải lấy lại từ API; không dùng state React làm nguồn lưu bền vững.

**Tiêu chí:** Giao diện hoạt động trực tiếp với backend và hiển thị đầy đủ phản hồi API.

## Giai đoạn 9 — Unit test

Thêm test backend tối thiểu:

- Hoàn tất đơn BOOKED không mã → discount 0, finalAmount đúng.
- Hoàn tất đơn 2 đêm với PAW10 → discount 10%, có cap 100.000.
- Đơn dưới 2 đêm dùng PAW10 → `400`.
- Mã sai → `400`.
- Hoàn tất đơn CANCELLED/COMPLETED → `409`.
- Hoàn tất đơn không tồn tại → `404`.
- Sau COMPLETED không thể huỷ/đổi lịch → `409`.
- Báo cáo thiếu ngày → `400`.
- Báo cáo sai định dạng/ngày lịch → `400`.
- Báo cáo công suất SMALL/LARGE và doanh thu đúng.

## Giai đoạn 10 — Kiểm thử HTTP thực tế

Sau khi MySQL đã chạy và init.sql hoàn tất:

1. Chạy backend `bootRun`.
2. Kiểm tra:
   - Hoàn tất đơn #2 với PAW10.
   - Từ chối mã sai.
   - Từ chối PAW10 cho đơn 1 đêm.
   - Hoàn tất đơn không ở BOOKED.
   - Đổi/huỷ đơn sau COMPLETED.
   - Báo cáo ngày `2026-12-29`.
   - Báo cáo ngày `2026-12-26`.

Ghi kết quả vào `submission.md` mục 4 theo quy tắc trong `AGENT.md`.

## Giai đoạn 11 — Build và xác minh

```powershell
cd pawcare-clinic/backend
gradle test

cd ../frontend
npm run build
```

Xác nhận:

- Unit test pass.
- Frontend build pass.
- Không còn compile error hoặc diagnostic.

## Giai đoạn 12 — Ghi bằng chứng

Cập nhật `submission.md` mục 4:

- Ghi đầu vào HTTP/UI.
- Ghi HTTP status.
- Ghi JSON response thực tế.
- Ghi trạng thái dữ liệu sau chạy.
- Ghi kết quả npm build và backend test.
- Không ghi kết quả giả định.
