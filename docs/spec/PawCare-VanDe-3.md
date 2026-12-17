# Đặc tả đã chốt – Vấn đề 3

## 1. Phạm vi

Vấn đề 3 gồm hai luồng:

1. Hoàn tất đơn lưu trú và thanh toán.
2. Báo cáo công suất và doanh thu theo ngày.

## 2. API hoàn tất đơn

### 2.1 Endpoint

```text
PATCH /api/stays/{stayId}/complete
```

### 2.2 Request body

```json
{
  "loyaltyCode": "PAW10"
}
```

- `loyaltyCode` là tuỳ chọn.
- Không truyền, truyền `null` hoặc chuỗi rỗng đều đồng nghĩa không áp dụng mã.
- Chỉ hỗ trợ mã `PAW10`.
- Không lưu riêng `loyaltyCode`; chỉ lưu `discount` và `finalAmount`.

### 2.3 Quy tắc trạng thái

- Chỉ hoàn tất đơn đang `BOOKED`.
- Đơn `CANCELLED` hoặc `COMPLETED` trả `409`.
- Đơn không tồn tại trả `404`.
- Sau khi hoàn tất trạng thái là `COMPLETED`.
- Sau khi `COMPLETED`, đơn không được huỷ hoặc đổi lịch; các API huỷ/đổi lịch phải tiếp tục trả `409`.

### 2.4 Quy tắc mã ưu đãi PAW10

- Không nhập mã: `discount = 0`.
- Mã bất kỳ khác `PAW10`: trả `400`.
- `PAW10` chỉ được dùng cho đơn có `nights >= 2`.
- `PAW10` trên đơn `nights < 2`: trả `400`.
- Tính:

```text
discount = Math.round(totalPrice * 10%)
```

- Sau đó giới hạn tối đa:

```text
discount = min(discount, 100000)
```

### 2.5 Thanh toán

Công thức:

```text
finalAmount = totalPrice + totalFee - discount
```

Giá trị cần lưu bền vững trong MySQL:

- `discount`
- `finalAmount`
- `status = COMPLETED`

### 2.6 Response thành công

Trả HTTP `200` với toàn bộ đơn đã cập nhật, ví dụ:

```json
{
  "id": 2,
  "petName": "Bong",
  "ownerName": "Tran Quoc Bao",
  "kennelType": "SMALL",
  "checkInDate": "2026-12-22",
  "nights": 3,
  "totalPrice": 600000,
  "totalFee": 0,
  "rescheduleCount": 0,
  "status": "COMPLETED",
  "discount": 60000,
  "finalAmount": 540000
}
```

## 3. API báo cáo theo ngày

### 3.1 Endpoint

```text
GET /api/reports/daily?date=YYYY-MM-DD
```

### 3.2 Validation

- Thiếu tham số `date`: `400`.
- Sai định dạng không phải `YYYY-MM-DD`: `400`.
- Ngày không hợp lệ theo lịch: `400`.
- Không giới hạn ngày phải >= TODAY.
- Ngày hợp lệ được báo cáo kể cả quá khứ hoặc tương lai.

### 3.3 Công suất chuồng

Công suất đếm các đơn `BOOKED` có `checkInDate` trùng ngày báo cáo:

- SMALL tính riêng.
- LARGE tính riêng.
- Mỗi loại có tổng sức chứa 4.

Cấu trúc JSON:

```json
{
  "date": "2026-12-26",
  "capacity": {
    "SMALL": {
      "used": 4,
      "available": 0,
      "total": 4
    },
    "LARGE": {
      "used": 1,
      "available": 3,
      "total": 4
    }
  },
  "revenue": {
    "completedCount": 2,
    "originalRevenue": 800000,
    "totalRescheduleFee": 60000,
    "totalDiscount": 60000,
    "actualRevenue": 800000
  }
}
```

### 3.4 Doanh thu

Chỉ thống kê các đơn `COMPLETED` có `checkInDate` trùng ngày báo cáo.

Các trường:

- `completedCount`: số đơn hoàn tất.
- `originalRevenue`: tổng `totalPrice`.
- `totalRescheduleFee`: tổng `totalFee`.
- `totalDiscount`: tổng `discount`.
- `actualRevenue`: tổng `finalAmount`.

## 4. Giao diện React

### 4.1 Hoàn tất đơn

- Cho phép nhập `loyaltyCode` tuỳ chọn.
- Dùng thao tác trực tiếp trên giao diện để hoàn tất một đơn `BOOKED`.
- Hiển thị kết quả: trạng thái mới, discount và finalAmount.
- Sau hoàn tất tải lại danh sách đơn để dữ liệu cập nhật.
- Dữ liệu phải vẫn còn sau reload trang vì được lấy lại từ MySQL qua API.

### 4.2 Báo cáo

- Cho phép nhập hoặc chọn ngày báo cáo.
- Gọi `GET /api/reports/daily?date=...`.
- Hiển thị bằng hai bảng nhỏ:
  - Bảng công suất SMALL/LARGE gồm used, available, total.
  - Bảng doanh thu gồm completedCount, originalRevenue, totalRescheduleFee, totalDiscount, actualRevenue.

## 5. Quy tắc HTTP

- Hoàn tất thành công: `200`.
- Báo cáo thành công: `200`.
- Dữ liệu hoàn tất/báo cáo không hợp lệ: `400`.
- Đơn không tồn tại: `404`.
- Đơn không ở trạng thái `BOOKED` hoặc đã hết quyền huỷ/đổi: `409`.
- Response lỗi:

```json
{ "error": "..." }
```

## 6. Schema MySQL

Cập nhật bảng `stays` trong `database/init.sql`:

```sql
discount INT NOT NULL DEFAULT 0,
final_amount INT NOT NULL DEFAULT 0
```

Không lưu riêng loyalty code.

## 7. Trạng thái kế hoạch

- Chưa triển khai.
- Chưa sửa mã backend/frontend.
- Chưa chạy test hoặc build cho Vấn đề 3.
