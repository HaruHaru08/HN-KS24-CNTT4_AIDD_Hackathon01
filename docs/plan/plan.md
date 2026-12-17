# Plan triển khai PawCare — Vấn đề 1 và Vấn đề 2

Tài liệu này chuyển đặc tả tại `docs/spec/PawCare-VanDe-1-2.md` thành kế hoạch thực thi có thứ tự, tiêu chí hoàn thành và cách xác minh.

## Mục tiêu

Hoàn thiện luồng quản lý đơn lưu trú cốt lõi và đổi ngày nhận chuồng gồm:

- Xem/lọc đơn.
- Tạo đơn.
- Huỷ đơn bằng cập nhật trạng thái.
- Đổi ngày, tính phí, giới hạn lần đổi và kiểm tra sức chứa.
- Lưu lịch sử đổi ngày bền vững trong MySQL.
- Ghép React và ghi bằng chứng thực tế vào `submission.md`.

## Giai đoạn 1 — Chuẩn bị dữ liệu và môi trường

1. Kiểm tra MySQL đang chạy và tài khoản đăng nhập có quyền truy cập.
2. Chạy `pawcare-clinic/database/init.sql` để tạo `pawcare_db`, bảng `stays`, bảng `reschedule_logs` và seed dữ liệu.
3. Cấu hình biến môi trường nếu cần:

```text
DB_URL
DB_USERNAME
DB_PASSWORD
PAWCARE_TODAY
```

4. Khởi động backend và xác nhận `/api/health` hoạt động.

**Tiêu chí hoàn thành:** Backend kết nối được MySQL và không còn lỗi database khi khởi động.

## Giai đoạn 2 — Hoàn thiện danh sách và lọc đơn

1. Xác nhận entity `Stay` ánh xạ đúng bảng `stays`.
2. Hoàn thiện `GET /api/stays`:
   - Hỗ trợ `petName` và `status`.
   - Sắp xếp theo `id ASC`.
   - Tìm tên gần đúng, không phân biệt hoa/thường.
   - Trim tên trước khi truy vấn.
   - Trả `400` với `{ "error": "..." }` khi status sai.
3. Kiểm tra frontend tải danh sách ban đầu và lọc lại bằng API.

**Tiêu chí hoàn thành:**

- Không lọc trả toàn bộ danh sách theo ID tăng dần.
- `petName=" milo "` tìm thấy Milo.
- Trạng thái hợp lệ lọc đúng.
- Trạng thái sai trả `400`.

## Giai đoạn 3 — Hoàn thiện tạo đơn

1. Xác nhận DTO `CreateStayRequest` nhận đủ 5 trường.
2. Validate:
   - Tên thú cưng và chủ nuôi không rỗng.
   - Loại chuồng chỉ SMALL hoặc LARGE.
   - Ngày đúng định dạng và ngày lịch hợp lệ.
   - Ngày không trước TODAY.
   - Số đêm là số nguyên 1–30.
3. Tính giá:
   - SMALL: 200.000 VND/đêm.
   - LARGE: 250.000 VND/đêm.
4. Kiểm tra số đơn `BOOKED` cùng ngày/cùng loại chuồng.
5. Lưu trạng thái `BOOKED` và trả HTTP `201`.

**Tiêu chí hoàn thành:**

- Tạo thành công với `totalPrice` đúng.
- Dữ liệu đầu vào sai hoặc ngày không hợp lệ trả `400`.
- Ngày/loại chuồng đã đủ 4 đơn trả `409`.

## Giai đoạn 4 — Hoàn thiện huỷ đơn

1. Cài `PATCH /api/stays/{stayId}/cancel`.
2. Tìm đơn bằng repository:
   - Không tồn tại → `404`.
   - Không phải `BOOKED` → `409`.
3. Cập nhật trạng thái thành `CANCELLED` bằng `save`, không gọi delete.
4. Ghép nút Huỷ vào bảng React chỉ cho đơn `BOOKED`.

**Tiêu chí hoàn thành:**

- Huỷ đơn thành công trả `200` kèm đơn đã cập nhật.
- Huỷ lại đơn CANCELLED hoặc huỷ đơn COMPLETED trả `409`.
- Huỷ đơn thiếu trả `404`.
- Dòng dữ liệu vẫn tồn tại trong MySQL.

## Giai đoạn 5 — Hoàn thiện đổi ngày

1. Cài DTO `RescheduleRequest` với trường `newDate`.
2. Cài `PATCH /api/stays/{stayId}/reschedule`.
3. Tìm đơn và kiểm tra trạng thái:
   - Không tồn tại → `404`.
   - Không phải `BOOKED` → `409`.
4. Kiểm tra giới hạn `rescheduleCount` tối đa 2.
5. Parse `newDate` nghiêm ngặt bằng định dạng `YYYY-MM-DD` và ngày lịch hợp lệ.
6. Kiểm tra `newDate` khác ngày cũ và không trước TODAY.
7. Kiểm tra đơn đã quá ngày nhận cũ:

```text
TODAY - checkInDate > 0
```

Nếu quá hạn thì trả `409`.

8. Kiểm tra sức chứa ngày mới theo loại chuồng. Nếu đã có 4 đơn `BOOKED` thì trả `409`.
9. Tính phí theo ngày nhận chuồng cũ:
   - Cách TODAY >= 3 ngày: `0`.
   - Cách 1–2 ngày: `Math.round(totalPrice * 0.15)`.
   - Cách 0 ngày: `Math.round(totalPrice * 0.30)`.
10. Cập nhật ngày mới, tăng số lần đổi và cộng `totalFee`.
11. Lưu bản ghi `RescheduleLog` trong transaction.

**Tiêu chí hoàn thành:**

- Đổi thành công trả `200` theo cấu trúc:

```json
{ "stay": {}, "fee": 60000, "history": [] }
```

- Dữ liệu `checkInDate`, `rescheduleCount`, `totalFee` được lưu bền vững.
- `reschedule_logs` lưu đầy đủ ngày cũ, ngày mới, số ngày báo trước, phí và ngày thực hiện.

## Giai đoạn 6 — Hoàn thiện lịch sử và React

1. Cài `GET /api/stays/{stayId}/reschedules`.
2. Trả lịch sử theo thứ tự `id` tăng dần.
3. Trong React:
   - Thêm form đổi ngày với `stayId` và `newDate`.
   - Gọi API đổi lịch.
   - Hiển thị phí lần đổi trong banner.
   - Thêm nút xem lịch sử theo từng đơn.
   - Hiển thị lịch sử gồm ngày cũ, ngày mới, số ngày báo trước, phí và ngày thực hiện.
   - Reload danh sách sau khi đổi hoặc huỷ thành công.

**Tiêu chí hoàn thành:** Frontend gọi được cả API đổi lịch và API lịch sử, xử lý thành công và lỗi bằng banner.

## Giai đoạn 7 — Kiểm thử

### Unit test backend

Tối thiểu các ca:

- Danh sách tăng dần theo ID.
- Tìm `" milo "` và trạng thái hợp lệ.
- Trạng thái lọc sai → `400`.
- Tạo đơn thành công và tính giá.
- Ngày `2026-02-31` → `400`.
- Tạo đơn khi sức chứa đầy → `409`.
- Huỷ đơn BOOKED → `CANCELLED`.
- Huỷ CANCELLED/COMPLETED → `409`.
- Huỷ đơn thiếu → `404`.
- Đổi lịch phí `0%`.
- Đổi lịch phí `15%`.
- Đổi lịch phí `30%`.
- Lần đổi thứ 3 → `409`.
- Ngày mới đầy 4 chỗ → `409`.
- Đơn quá ngày nhận → `409`.
- Lịch sử được lưu đầy đủ trường.

### Kiểm thử HTTP thực tế

1. Khởi tạo MySQL bằng `database/init.sql`.
2. Khởi động backend.
3. Kiểm tra bằng curl hoặc Postman:
   - `GET /api/stays`.
   - `GET /api/stays?petName=%20milo%20`.
   - `GET /api/stays?status=PENDING`.
   - `POST /api/stays` với ca thành công.
   - `POST /api/stays` khi đầy capacity.
   - `PATCH .../cancel` ca success/409/404.
   - `PATCH .../reschedule` ca phí 0/15/30.
   - `PATCH .../reschedule` chặn lần 3 và capacity đầy.
   - `GET .../reschedules`.

### Build

```powershell
cd pawcare-clinic/backend
gradle test

cd ../frontend
npm run build
```

## Giai đoạn 8 — Ghi bằng chứng

Cập nhật `submission.md` mục 1, 2 và 3 theo quy tắc trong `AGENT.md`:

- Ghi riêng đầu vào và kết quả thực tế.
- Ghi HTTP status và response JSON.
- Ghi cả ca thành công và lỗi biên.
- Không ghi kết quả giả định.
- Ghi lệnh và kết quả build/test thực tế.

## Trạng thái hiện tại

- Vấn đề 1 đã có implementation và unit test cơ bản.
- Vấn đề 2 đã có entity, repository lịch sử, service, controller và giao diện khởi tạo.
- Cần hoàn thiện/kiểm chứng MySQL thực tế trước khi xem là hoàn tất hoàn toàn.
