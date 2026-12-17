import { useEffect, useState } from "react";

const INITIAL_FORM = {
  petName: "",
  ownerName: "",
  kennelType: "SMALL",
  checkInDate: "2026-12-24",
  nights: 2,
};

export default function App() {
  const [today, setToday] = useState("...");
  const [stays, setStays] = useState([]);
  const [form, setForm] = useState(INITIAL_FORM);
  const [statusFilter, setStatusFilter] = useState("");
  const [petNameFilter, setPetNameFilter] = useState("");
  const [reportDate, setReportDate] = useState("2026-12-26");
  const [banner, setBanner] = useState(null);
  const [rescheduleStayId, setRescheduleStayId] = useState("");
  const [newCheckInDate, setNewCheckInDate] = useState("");
  const [historyStayId, setHistoryStayId] = useState(null);
  const [rescheduleHistory, setRescheduleHistory] = useState([]);

  useEffect(() => {
    fetch("/api/health")
      .then((res) => res.json())
      .then((data) => setToday(data.today || "2026-12-20"))
      .catch(() => setBanner({ type: "err", text: "Chưa kết nối được Backend tại cổng 8080." }));
  }, []);

  async function loadStays(petName = "", status = "") {
    const params = new URLSearchParams();
    if (petName.trim()) params.set("petName", petName.trim());
    if (status) params.set("status", status);

    try {
      const query = params.toString();
      const response = await fetch(`/api/stays${query ? `?${query}` : ""}`);
      const data = await response.json();

      if (!response.ok) {
        setBanner({ type: "err", text: data.error || "Không thể tải danh sách đơn." });
        return;
      }

      setStays(data);
      setBanner(null);
    } catch (_error) {
      setBanner({ type: "err", text: "Không thể kết nối Backend tại cổng 8080." });
    }
  }

  useEffect(() => {
    loadStays();
  }, []);

  async function createStay(event) {
    event.preventDefault();

    try {
      const response = await fetch("/api/stays", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          petName: form.petName,
          ownerName: form.ownerName,
          kennelType: form.kennelType,
          checkInDate: form.checkInDate,
          nights: Number(form.nights),
        }),
      });
      const data = await response.json();

      if (!response.ok) {
        setBanner({ type: "err", text: data.error || "Không thể tạo đơn lưu trú." });
        return;
      }

      setBanner({ type: "ok", text: `Tạo đơn #${data.id} thành công.` });
      setForm(INITIAL_FORM);
      await loadStays(petNameFilter, statusFilter);
    } catch (_error) {
      setBanner({ type: "err", text: "Không thể kết nối Backend tại cổng 8080." });
    }
  }

  async function cancelStay(stayId) {
    try {
      const response = await fetch(`/api/stays/${stayId}/cancel`, { method: "PATCH" });
      const data = await response.json();

      if (!response.ok) {
        setBanner({ type: "err", text: data.error || "Không thể huỷ đơn lưu trú." });
        return;
      }

      setBanner({ type: "ok", text: `Đã huỷ đơn #${data.id}.` });
      await loadStays(petNameFilter, statusFilter);
    } catch (_error) {
      setBanner({ type: "err", text: "Không thể kết nối Backend tại cổng 8080." });
    }
  }

  async function rescheduleStay() {
    if (!rescheduleStayId || !newCheckInDate) {
      setBanner({ type: "err", text: "Vui lòng nhập ID đơn và ngày nhận mới." });
      return;
    }

    try {
      const response = await fetch(`/api/stays/${rescheduleStayId}/reschedule`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ newDate: newCheckInDate }),
      });
      const data = await response.json();

      if (!response.ok) {
        setBanner({ type: "err", text: data.error || "Không thể đổi ngày nhận chuồng." });
        return;
      }

      setBanner({
        type: "ok",
        text: `Đổi ngày thành công. Phí lần đổi: ${data.fee} VND.`,
      });
      setNewCheckInDate("");
      await loadStays(petNameFilter, statusFilter);
    } catch (_error) {
      setBanner({ type: "err", text: "Không thể kết nối Backend tại cổng 8080." });
    }
  }

  async function loadRescheduleHistory(stayId) {
    try {
      const response = await fetch(`/api/stays/${stayId}/reschedules`);
      const data = await response.json();

      if (!response.ok) {
        setBanner({ type: "err", text: data.error || "Không thể tải lịch sử đổi lịch." });
        return;
      }

      setHistoryStayId(stayId);
      setRescheduleHistory(data);
      setBanner(null);
    } catch (_error) {
      setBanner({ type: "err", text: "Không thể kết nối Backend tại cổng 8080." });
    }
  }

  function notifyNotConnected(featureName) {
    setBanner({
      type: "err",
      text: `Chức năng "${featureName}" chưa được cài đặt và ghép nối API.`,
    });
  }

  return (
    <div>
      <h1>PawCare - Quản lý lịch lưu trú thú cưng</h1>
      <div className="meta">Ngày hệ thống (TODAY): {today}</div>

      {banner && <div className={`banner ${banner.type}`}>{banner.text}</div>}

      <div className="card">
        <h3>Tạo đơn lưu trú mới</h3>
        <form
          className="form-grid"
          onSubmit={createStay}
        >
          <input
            placeholder="Tên thú cưng"
            value={form.petName}
            onChange={(e) => setForm({ ...form, petName: e.target.value })}
            required
          />
          <input
            placeholder="Tên chủ nuôi"
            value={form.ownerName}
            onChange={(e) => setForm({ ...form, ownerName: e.target.value })}
            required
          />
          <select
            value={form.kennelType}
            onChange={(e) => setForm({ ...form, kennelType: e.target.value })}
          >
            <option value="SMALL">Chuồng SMALL (200.000/đêm)</option>
            <option value="LARGE">Chuồng LARGE (250.000/đêm)</option>
          </select>
          <input
            type="date"
            value={form.checkInDate}
            onChange={(e) => setForm({ ...form, checkInDate: e.target.value })}
            required
          />
          <input
            type="number"
            min="1"
            max="30"
            value={form.nights}
            onChange={(e) => setForm({ ...form, nights: e.target.value })}
            required
          />
          <button type="submit">Đặt lịch</button>
        </form>
      </div>

      <div className="card">
        <h3>Đổi ngày nhận chuồng</h3>
        <div className="form-grid">
          <input
            type="number"
            min="1"
            placeholder="ID đơn lưu trú"
            value={rescheduleStayId}
            onChange={(e) => setRescheduleStayId(e.target.value)}
          />
          <input
            type="date"
            value={newCheckInDate}
            onChange={(e) => setNewCheckInDate(e.target.value)}
          />
          <button type="button" onClick={rescheduleStay}>Đổi ngày</button>
        </div>
        <h4>Lịch sử đổi ngày</h4>
        {historyStayId ? (
          <>
            <p><strong>Chi tiết đơn #{historyStayId}</strong></p>
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Ngày cũ</th>
                  <th>Ngày mới</th>
                  <th>Số ngày báo trước</th>
                  <th>Phí đổi</th>
                  <th>Ngày thực hiện</th>
                </tr>
              </thead>
              <tbody>
                {rescheduleHistory.length === 0 ? (
                  <tr><td colSpan="6">Đơn chưa có lịch sử đổi ngày.</td></tr>
                ) : (
                  rescheduleHistory.map((item) => (
                    <tr key={item.id}>
                      <td>{item.id}</td>
                      <td>{item.oldDate}</td>
                      <td>{item.newDate}</td>
                      <td>{item.daysBefore}</td>
                      <td>{item.fee}</td>
                      <td>{item.performedOn}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </>
        ) : (
          <p>Chọn “Xem lịch sử” ở danh sách đơn hoặc đổi lịch để xem chi tiết.</p>
        )}
      </div>

      <div className="card">
        <h3>Danh sách đơn lưu trú</h3>
        <div className="filter-row">
          <input
            placeholder="Tìm theo tên thú cưng..."
            value={petNameFilter}
            onChange={(e) => setPetNameFilter(e.target.value)}
          />
          <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
            <option value="">Tất cả trạng thái</option>
            <option value="BOOKED">BOOKED</option>
            <option value="CANCELLED">CANCELLED</option>
            <option value="COMPLETED">COMPLETED</option>
          </select>
          <button
            type="button"
            onClick={() => loadStays(petNameFilter, statusFilter)}
          >
            Lọc
          </button>
        </div>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Thú cưng</th>
              <th>Chủ nuôi</th>
              <th>Chuồng</th>
              <th>Ngày nhận</th>
              <th>Số đêm</th>
              <th>Tổng tiền</th>
              <th>Phí đổi</th>
              <th>Số lần đổi</th>
              <th>Trạng thái</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {stays.length === 0 ? (
              <tr>
                <td colSpan="11">Không có đơn lưu trú phù hợp với bộ lọc.</td>
              </tr>
            ) : (
              stays.map((stay) => (
                <tr key={stay.id}>
                  <td>{stay.id}</td>
                  <td>{stay.petName}</td>
                  <td>{stay.ownerName}</td>
                  <td>{stay.kennelType}</td>
                  <td>{stay.checkInDate}</td>
                  <td>{stay.nights}</td>
                  <td>{stay.totalPrice}</td>
                  <td>{stay.totalFee || 0}</td>
                  <td>{stay.rescheduleCount || 0}</td>
                  <td>{stay.status}</td>
                  <td>
                    {stay.status === "BOOKED" ? (
                      <button onClick={() => cancelStay(stay.id)}>Huỷ đơn</button>
                    ) : (
                      "-"
                    )}
                    <button onClick={() => loadRescheduleHistory(stay.id)}>Xem lịch sử</button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3>Báo cáo công suất và doanh thu theo ngày</h3>
        <div className="filter-row">
          <input type="date" value={reportDate} onChange={(e) => setReportDate(e.target.value)} />
          <button type="button" onClick={() => notifyNotConnected("Báo cáo ngày")}>
            Xem báo cáo
          </button>
        </div>
      </div>
    </div>
  );
}