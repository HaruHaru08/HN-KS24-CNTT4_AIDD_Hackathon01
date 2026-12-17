# Đặc tả đã chốt – Vấn đề 1 và Vấn đề 2

## 1. Phạm vi

Tài liệu tổng hợp các quyết định đã chốt cho:

1. Vấn đề 1: Quản lý đơn lưu trú cốt lõi — xem danh sách, lọc, tạo đơn và huỷ đơn.
2. Vấn đề 2: Đổi ngày nhận chuồng, tính phí và lưu lịch sử đổi lịch.

Công nghệ:

- Backend: Java 17, Spring Boot 3.3.5, Spring Data JPA, Gradle.
- Database: MySQL.
- Frontend: React 18, Vite.
- Ngày hệ thống: cấu hình `pawcare.today` / `PAWCARE_TODAY`, mặc định `2026-12-20`.

## 2. Vấn đề 1 — Quản lý đơn cốt lõi

### 2.1 Danh sách và lọc đơn

Endpoint:

```text
GET /api/stays
GET /api/stays?petName=<tên>&status=<trạng thái>
```

Quy tắc:

- Hiển thị toàn bộ đơn lưu trú từ MySQL.
- Sắp xếp tăng dần theo `id`.
- `petName` tìm gần đúng, không phân biệt chữ hoa/thường.
- Cắt khoảng trắng hai đầu của `petName`; ví dụ `" milo "` phải tìm thấy `Milo`.
- `status` chỉ nhận `BOOKED`, `CANCELLED`, `COMPLETED`.
- Trạng thái không hợp lệ trả `400` với body:

```json
{ "error": "..." }
```

### 2.2 Tạo đơn lưu trú

Endpoint:

```text
POST /api/stays
```

Request JSON:

```json
{
  "petName": "Milo",
  "ownerName": "Nguyen Minh Anh",
  "kennelType": "SMALL",
  "checkInDate": "2026-12-24",
  "nights": 2
}
```

Quy tắc:

- `petName`, `ownerName` không được rỗng; dữ liệu phải được trim trước khi lưu.
- `kennelType` chỉ nhận `SMALL` hoặc `LARGE`.
- `SMALL`: 200.000 VND/đêm.
- `LARGE`: 250.000 VND/đêm.
- `checkInDate` bắt buộc, đúng định dạng `YYYY-MM-DD`, là ngày lịch hợp lệ.
- `2026-02-31` là ngày sai và phải trả `400`.
- `checkInDate` không được nhỏ hơn TODAY.
- `nights` là số nguyên từ `1` đến `30`.
- Mỗi ngày nhận tối đa 4 đơn `BOOKED` cho cùng loại chuồng. SMALL và LARGE được tính riêng.
- Khi đầy sức chứa, trả `409`.
- Công thức:

```text
totalPrice = pricePerNight * nights
```

- Trạng thái ban đầu là `BOOKED`.
- Tạo thành công trả HTTP `201` kèm đơn vừa tạo.

### 2.3 Huỷ đơn lưu trú

Endpoint:

```text
PATCH /api/stays/{stayId}/cancel
```

Quy tắc:

- Chỉ huỷ đơn đang `BOOKED`.
- Đơn `CANCELLED` hoặc `COMPLETED` trả `409`.
- Đơn không tồn tại trả `404`.
- Không xoá dòng khỏi MySQL.
- Chỉ cập nhật `status` thành `CANCELLED`.
- Huỷ thành công trả HTTP `200` kèm đơn đã cập nhật.

## 3. Vấn đề 2 — Đổi ngày nhận chuồng và lịch sử

### 3.1 Đổi lịch

Endpoint:

```text
PATCH /api/stays/{stayId}/reschedule
```

Request JSON:

```json
{
  "newDate": "2026-12-27"
}
```

Quy tắc:

- Chỉ đổi được đơn đang `BOOKED`.
- Đơn `CANCELLED` hoặc `COMPLETED` trả `409`.
- Đơn không tồn tại trả `404`.
- `newDate` bắt buộc, đúng định dạng `YYYY-MM-DD`, là ngày lịch hợp lệ.
- `newDate` phải khác ngày nhận chuồng hiện tại.
- `newDate` không được trước TODAY.
- Mỗi đơn tối đa 2 lần đổi; lần thứ 3 trả `409`.
- Ngày mới tối đa 4 đơn `BOOKED` cho cùng loại chuồng. SMALL và LARGE tính riêng.
- Khi đầy sức chứa trả `409`.
- Khi ngày nhận chuồng hiện tại đã quá TODAY, trả `409`.

### 3.2 Tính phí đổi lịch

Phí được căn cứ theo số ngày báo trước, tính từ TODAY đến ngày nhận chuồng cũ:

```text
Báo trước >= 3 ngày: fee = 0 VND
Báo trước 1 hoặc 2 ngày: fee = round(totalPrice * 15%)
Báo trước 0 ngày: fee = round(totalPrice * 30%)
Ngày cũ < TODAY: không cho đổi, HTTP 409
```

Quy tắc làm tròn:

- Dùng `Math.round` để làm tròn số thập phân đến số nguyên gần nhất.
- Phí mỗi lần được cộng dồn vào `totalFee`.

### 3.3 Lưu trạng thái và lịch sử

Sau khi đổi thành công:

- Cập nhật `checkInDate` sang ngày mới.
- Tăng `rescheduleCount` lên 1.
- Cộng phí lần đổi vào `totalFee`.
- Lưu một bản ghi lịch sử với:
  - `oldDate`: ngày nhận trước đổi.
  - `newDate`: ngày nhận sau đổi.
  - `daysBefore`: số ngày báo trước tính theo TODAY.
  - `fee`: phí của lần đổi.
  - `performedOn`: ngày thực hiện, dùng TODAY cấu hình.

Endpoint xem lịch sử:

```text
GET /api/stays/{stayId}/reschedules
```

Response đổi lịch thành công đã chốt:

```json
{
  "stay": {},
  "fee": 60000,
  "history": []
}
```

Trong đó:

- `stay` là đơn sau khi cập nhật.
- `fee` là phí của lần đổi vừa thực hiện.
- `history` là toàn bộ lịch sử đổi lịch của đơn.

## 4. Bảng dữ liệu

### 4.1 Bảng `stays`

Các trường cốt lõi:

- `id`
- `pet_name`
- `owner_name`
- `kennel_type`
- `check_in_date`
- `nights`
- `total_price`
- `status`
- `reschedule_count`
- `total_fee`

### 4.2 Bảng `reschedule_logs`

- `id`
- `stay_id`
- `old_date`
- `new_date`
- `days_before`
- `fee`
- `performed_on`

## 5. Quy ước REST và lỗi

- Thành công tạo đơn: `201`.
- Thành công xem/lọc, huỷ hoặc đổi lịch: `200`.
- Dữ liệu đầu vào không hợp lệ: `400`.
- Đơn không tồn tại: `404`.
- Vi phạm trạng thái, giới hạn lần đổi, ngày quá khứ hoặc sức chứa: `409`.
- Response lỗi:

```json
{ "error": "..." }
```

## 6. Giao diện React

- Form tạo đơn lưu trú.
- Danh sách và lọc đơn theo tên thú cưng/trạng thái.
- Nút huỷ cho đơn đang `BOOKED`.
- Form nhập ID đơn và ngày nhận mới.
- Nút xem lịch sử đổi lịch.
- Khi tải lại trang, danh sách đơn và dữ liệu lịch sử vẫn được lấy lại từ MySQL qua API; không lưu state React làm dữ liệu duy nhất.
- Hiển thị `checkInDate`, `totalFee`, `rescheduleCount` trong danh sách hoặc bảng liên quan.

## 7. Trạng thái kiểm chứng hiện tại

- Backend đã có unit test cho danh sách/lọc/trạng thái sai/tạo đơn/sức chứa/ngày sai/huỷ đơn và đổi lịch cơ bản.
- Frontend đã chạy `npm run build` thành công.
- Cần tiếp tục chạy database/init.sql và kiểm chứng API bằng HTTP thực tế trước khi ghi kết quả trong `submission.md`.
