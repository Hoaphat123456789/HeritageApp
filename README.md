# Heritage Guesser — API (BackEnd)

Tài liệu cho team FrontEnd / client kết nối tới Express server (mặc định **port `8081`**).

## Base URL

| Môi trường | Prefix API |
|------------|------------|
| Dev (Vite proxy) | `http://localhost:5173` hoặc `http://localhost:3000` → gọi **`/api`** (relative) |
| Trực tiếp backend | `http://localhost:8081/api` |
| Ngrok / production | `https://<host>/api` |

Tất cả route dưới đây nằm sau **`/api`** (ví dụ đăng nhập: `POST /api/login`).

---

## Xác thực (JWT + cookie)

- **Access token:** cookie tên **`token`** (httpOnly).
- **Refresh token:** cookie **`refreshToken`** (httpOnly).
- Các endpoint ghi **🔒** cần gửi kèm cookie: trên web dùng `fetch`/`axios` với **`credentials: 'include'`** hoặc **`withCredentials: true`**.

Cookie do server set khi `POST /register` hoặc `POST /login`; không lưu JWT trong `localStorage` theo code hiện tại.

---

## Tóm tắt endpoint

| Method | Path | Auth |
|--------|------|------|
| `POST` | `/register` | Không |
| `POST` | `/login` | Không |
| `GET` | `/logout` | Không (xóa cookie nếu có) |
| `GET` | `/player` | 🔒 |
| `POST` | `/refresh-token` | Cookie refresh |
| `GET` | `/locations` | Không |
| `GET` | `/locations/random` | Không |
| `POST` | `/heritage/check` | Không |
| `GET` | `/leaderboard` | Không |
| `POST` | `/chat` | 🔒 |
| `POST` | `/player/update-level` | 🔒 |
| `POST` | `/player/update-rank` | 🔒 |
| `POST` | `/player/history` | 🔒 |
| `GET` | `/personalize/next-set` | 🔒 |
| `GET` | `/discover/search` | Không |
| `POST` | `/contribute` | 🔒 |
| `GET` | `/contribute` | 🔒 |

---

## Auth

### `POST /api/register`

**Body (JSON):**

```json
{
  "name": "string (2–50 ký tự)",
  "email": "string",
  "password": "string (≥ 8 ký tự)"
}
```

**Thành công `201`:**

```json
{
  "status": "Success",
  "user": {
    "name": "...",
    "email": "...",
    "id": 1,
    "level": 0,
    "rank": 1,
    "rank_progress": 0
  }
}
```

Set cookie `token`, `refreshToken`.

**Lỗi:** `400` validation, `409` email/name trùng, `500` server.

---

### `POST /api/login`

**Body:**

```json
{
  "email": "string",
  "password": "string"
}
```

**Thành công `200`:**

```json
{
  "status": "Success",
  "user": {
    "id": 1,
    "name": "...",
    "email": "...",
    "level": 0,
    "rank": 1,
    "rank_progress": 0
  }
}
```

Set cookie. **`401`** nếu sai email/mật khẩu.

---

### `GET /api/logout`

Xóa cookie auth.

**`200`:** `{ "Status": "Success" }`

---

### `GET /api/player` 🔒

Trả về user hiện tại theo JWT trong cookie.

**`200`:**

```json
{
  "status": "Success",
  "id": 1,
  "name": "...",
  "email": "...",
  "level": 0,
  "rank": 1,
  "rank_progress": 0
}
```

**`401`** không có / hết token; **`404`** không tìm thấy user.

---

### `POST /api/refresh-token`

Đọc cookie `refreshToken`, cấp access token mới (cookie `token`).

**`200`:** `{ "status": "Success" }`

**`401`** không có refresh token; **`403`** refresh token không hợp lệ.

---

## Địa điểm (locations)

### `GET /api/locations`

Danh sách toàn bộ địa điểm trong DB.

**`200`:** mảng object location (các field từ bảng `locations`), có thêm **`years_old`** (number), **`lat`/`lng`** dạng number.

---

### `GET /api/locations/random?count=3`

**Query:**

| Param | Mặc định | Giới hạn |
|-------|----------|----------|
| `count` | `3` | tối đa `20` |

**`200`:** mảng location (cùng dạng xử lý như trên).

---

## Kiểm tra đáp án (NLP)

### `POST /api/heritage/check`

Forward sang service NLP (`API_BASE_URL` trên server, ví dụ `http://localhost:8000/heritage/check`). Cần NLP server chạy.

**Body:**

```json
{
  "answer": "string (bắt buộc, tối đa 200 ký tự)",
  "locationId": 1
}
```

**`200`:** gộp **bản ghi location** từ MySQL với kết quả NLP, ví dụ:

```json
{
  "location": { "...các cột locations..." },
  "user_input": "...",
  "translated_input": "...",
  "expected": "...",
  "aliases": [],
  "similarity": 0.95,
  "nameScore": 4
}
```

(`nameScore` 0–5; chi tiết logic trong `nlp/routers/heritage.py`.)

**`400` / `404` / `500`** — xem message `error` trong body.

---

## Bảng xếp hạng

### `GET /api/leaderboard`

**`200`:** mảng tối đa **20** user:

```json
[
  {
    "id": 1,
    "name": "...",
    "level": 0,
    "rank": 1,
    "rank_progress": 0
  }
]
```

Sắp xếp: `rank` DESC, `rank_progress` DESC, `level` DESC.

---

## Chat (Toto / Gemini)

### `POST /api/chat` 🔒

**Body:**

```json
{
  "message": "string (bắt buộc, tối đa 500 ký tự)",
  "locationId": 123
}
```

`locationId` optional — nếu có, server nạp thêm ngữ cảnh từ DB.

**`200`:** `{ "reply": "string" }`

**`400` / `500`** — lỗi validation hoặc Gemini.

---

## Player

### `POST /api/player/update-level` 🔒

**Body:**

```json
{
  "levelGain": 10
}
```

**`200`:** `{ "success": true, "message": "+10 level added" }`

**`400`** `levelGain` không hợp lệ.

---

### `POST /api/player/update-rank` 🔒

**Body:**

```json
{
  "levelGain": 10,
  "result": "win"
}
```

`result`: **`"win"`** hoặc **`"lose"`**.

**`200`:**

```json
{
  "success": true,
  "message": "...",
  "newData": {
    "rank": 2,
    "rank_progress": 1,
    "level": 20
  }
}
```

---

### `POST /api/player/history` 🔒

Ghi lịch sử ván chơi.

**Body:**

```json
{
  "locationId": 1,
  "score": 85.5,
  "nameScore": 4,
  "ageScore": 3,
  "difficulty": 2
}
```

`difficulty` optional (mặc định `1` nếu thiếu).

**`200`:** `{ "ok": true }`

---

## Personalize (Gemini)

### `GET /api/personalize/next-set` 🔒

Gợi ý **3** địa điểm dựa trên lịch sử (cache ~5 phút / user).

**`200`:** ví dụ:

```json
{
  "strategy": "mix",
  "reason": "...",
  "locations": [ { "...": "..." } ]
}
```

Hoặc `strategy: "random"` khi chưa có lịch sử. Có thể có thêm field tùy fallback Gemini.

**`500`** lỗi server/Gemini.

---

## Discover (Geocoding)

### `GET /api/discover/search?query=...`

**Query:** `query` — chuỗi địa chỉ (bắt buộc).

Giới hạn **4 lần / ngày / IP** (hoặc user nếu có mở rộng).

**`200`:**

```json
{
  "place": {
    "name": "...",
    "lat": 10.0,
    "lng": 106.0
  },
  "remaining": 3
}
```

**`400`** thiếu query; **`404`** Geocoding không có kết quả; **`429`** hết quota ngày; **`500`** lỗi server/Google.

---

## Đóng góp địa điểm

### `POST /api/contribute` 🔒

**Body:**

```json
{
  "name": "string (≤ 255)",
  "mapsUrl": "https://www.google.com/maps/...",
  "userDescription": "optional string"
}
```

**`201`:**

```json
{
  "message": "Your heritage submission has been received...",
  "id": 123
}
```

**`400`** validation / URL không parse được tọa độ; **`500`** lỗi lưu DB.

---

### `GET /api/contribute` 🔒

**`200`:** mảng bản ghi đóng góp của user:

```json
[
  {
    "id": 1,
    "name": "...",
    "description": "...",
    "lat": 0,
    "lng": 0,
    "built_year": null,
    "aliases": "...",
    "region": "...",
    "era": "...",
    "difficulty": 2,
    "status": "pending",
    "created_at": "..."
  }
]
```

---

## Biến môi trường server (tham khảo)

| Biến | Ý nghĩa |
|------|---------|
| `DB_*` | MySQL |
| `JWT_SECRET`, `JWT_REFRESH_SECRET` | Ký / verify JWT |
| `GEMINI_API_KEY` | Chat, personalize, contribute |
| `GOOGLE_MAPS_API_KEY` | Discover geocoding |
| `API_BASE_URL` | URL NLP (vd `http://localhost:8000`) cho `/heritage/check` |
| `PORT` | Cổng HTTP (mặc định `8081`) |

---

## Lỗi thường gặp khi tích hợp FE

1. **401 sau login:** gọi API không kèm `credentials` → cookie không gửi.
2. **CORS khi dùng ngrok:** ưu tiên `VITE_API_BASE_URL=/api` + tunnel tới Vite; hoặc bật CORS phía BE và URL API đúng host.
3. **`/heritage/check` 500:** kiểm tra NLP (`API_BASE_URL`) và MySQL có location `locationId`.

---

_File này phản ánh code trong `BackEnd/` tại thời điểm tạo; khi đổi route hoặc controller, cập nhật README tương ứng._
