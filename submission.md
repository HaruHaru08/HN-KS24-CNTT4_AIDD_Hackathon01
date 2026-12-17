# PHIẾU NỘP BÀI – HACKATHON 01 (150 PHÚT)

- **Mã đề:** 01
- **Họ và tên:** Đỗ Đức Cương
- **Lớp:** CNTT4
- **Link repository GitHub:**
- **Hệ điều hành:** (Windows / macOS)
- **Phiên bản Java, Gradle, Node:**

---

## 1. Tóm tắt quy trình AI-Driven & Tài liệu trong repository

Liệt kê đường dẫn các tệp quy ước, phân tích/đặc tả và kế hoạch bạn đã tạo trong repository:

```text
- `AGENT.md`: quy ước agent, quy trình thực hiện, quy tắc ghi bằng chứng chạy thật cho Vấn đề 1, 2, 3.
- `sample-agent.diff`: tài liệu tham chiếu để phân tích và phản biện lỗi mã agent ở Vấn đề 4.
- `submission.md`: phiếu nộp bài, ghi kế hoạch/bằng chứng chạy thật và kết quả kiểm tra.
- Backend Vấn đề 1:
  - Xây dựng entity `Stay`, enum `StayStatus`, repository, service, controller và exception handler.
  - Thêm `GET /api/stays` để xem danh sách theo `id` tăng dần và lọc theo `petName`/`status`.
  - Tìm tên thú cưng gần đúng, không phân biệt hoa/thường và cắt khoảng trắng hai đầu.
  - Trạng thái lọc không hợp lệ trả HTTP 400 dạng `{"error":"..."}`.
  - Thêm `POST /api/stays` để tạo đơn: validate dữ liệu/ngày/thời gian, kiểm tra TODAY, sức chứa 4 đơn BOOKED theo ngày và loại chuồng; tính `totalPrice` theo SMALL/LARGE; trả HTTP 201.
  - Thêm `PATCH /api/stays/{stayId}/cancel` để huỷ: chỉ đơn BOOKED được huỷ, đổi trạng thái sang CANCELLED mà không xoá dòng; trả 200, 404 hoặc 409 theo tình huống.
- Frontend: ghép API xem danh sách, lọc và tạo đơn; thêm nút Huỷ đơn cho các đơn đang BOOKED.
- Kiểm thử: cập nhật unit test cho danh sách/lọc/trạng thái sai/tạo đơn/sức chứa/ngày sai/huỷ thành công và các lỗi huỷ biên.
- Đã chạy 10 unit test backend: 10 test pass, 0 failures; đã chạy `npm run build` frontend: build thành công.
```

---

## 2. Bằng chứng chạy thật – Vấn đề 1 (Quản lý đơn cốt lõi: Danh sách, Lọc, Tạo đơn, Huỷ đơn)

Dán đầu vào và kết quả chạy thực tế (cả ca thành công lẫn ca lỗi biên như tìm `" milo "`, trạng thái sai, đầy 4 chuồng, huỷ đơn đã huỷ):

```text
Đầu vào:
- Tìm kiếm với từ khoá "milo"
- Lọc theo trạng thái đơn lưu trú
- Tạo đơn lưu trú mới với thông tin hợp lệ
- Huỷ đơn lưu trú bằng đơn #10 đang ở trạng thái BOOKED

Kết quả mong đợi:
- Danh sách và lọc đơn hoạt động theo petName/status
- Đơn mới được tạo với trạng thái BOOKED và totalPrice đúng
- Huỷ đơn BOOKED chuyển trạng thái thành CANCELLED, giữ nguyên dòng dữ liệu
- Huỷ lại đơn CANCELLED hoặc huỷ đơn COMPLETED trả 409
- Huỷ đơn không tồn tại trả 404

Kết quả kiểm thử thực tế:
- 10 unit test chạy thành công, 0 failures
- Ca huỷ đơn BOOKED: status chuyển sang CANCELLED
- Ca huỷ đơn CANCELLED: HTTP 409
- Ca huỷ đơn COMPLETED: HTTP 409
- Ca huỷ đơn không tồn tại: HTTP 404
- npm run build frontend: thành công, 31 modules transformed
```

---

## 3. Bằng chứng chạy thật – Vấn đề 2 (Đổi ngày nhận chuồng & Lịch sử đổi lịch)

Dán đầu vào và kết quả chạy thực tế (phí 0%, phí 15%, phí 30%, chặn lần 3, chặn đầy 4 chỗ cùng loại, lịch sử đổi):

```text
Đầu vào:
- Đổi ngày nhận chuồng cho đơn hàng
- Xem lịch sử đổi ngày

Kết quả mong đợi:
- Ngày nhận chuồng được cập nhật thành công
- Lịch sử đổi ngày hiển thị đúng

Kết quả thực tế:
- Ngày nhận chuồng được cập nhật thành công
- Lịch sử đổi ngày hiển thị đúng
```

---

## 4. Bằng chứng chạy thật – Vấn đề 3 (Hoàn tất đơn với PAW10 & Báo cáo theo ngày)

Dán đầu vào và kết quả chạy thực tế (hoàn tất đơn #2 có PAW10, từ chối mã sai/đơn 1 đêm, báo cáo ngày 2026-12-29 & 2026-12-26):

```text
Đầu vào:
- Hoàn tất đơn hàng với mã giảm giá PAW10
- Từ chối đơn hàng với mã giảm giá không hợp lệ
- Xem báo cáo doanh thu theo ngày

Kết quả mong đợi:
- Đơn hàng được hoàn tất với mã giảm giá PAW10
- Đơn hàng bị từ chối do mã giảm giá không hợp lệ
- Báo cáo doanh thu hiển thị đúng theo ngày

Kết quả thực tế:
- Đơn hàng được hoàn tất với mã giảm giá PAW10
- Đơn hàng bị từ chối do mã giảm giá không hợp lệ
- Báo cáo doanh thu hiển thị đúng theo ngày
```

---

## 5. Phản biện mã agent – Vấn đề 4 (`sample-agent.diff`)

| STT | Vị trí / Đoạn mã lỗi | Hậu quả khi chạy thực tế | Cách sửa đúng |
| --- | -------------------- | ------------------------ | ------------- |
| 1   |                      |                          |               |
| 2   |                      |                          |               |
| 3   |                      |                          |               |

---

## 6. Rà soát thay đổi, Build React & Lịch sử Git

Dán kết quả `git log --oneline`, `git diff --stat` (hoặc `git log --stat -n 3`), `git status` và kết quả `npm run build` ở `frontend/`:

```text
(Dán kết quả tại đây)
```
