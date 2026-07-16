# AUTH — Tài liệu Backend (JWT Security)

Tài liệu mô tả module xác thực Admin cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/auth.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.auth` |
| Bảo mật | Spring Security + JWT (stateless) |
| Role hiện tại | `ADMIN` (duy nhất) |
| Base path | `/api/auth` |
| Swagger | `http://localhost:8080/swagger-ui.html` → nhóm **Auth** |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Response envelope chung](#2-response-envelope-chung)
3. [Cấu trúc file](#3-cấu-trúc-file)
4. [Database](#4-database)
5. [Cấu hình application](#5-cấu-hình-application)
6. [Chi tiết từng API](#6-chi-tiết-từng-api)
7. [Phân quyền toàn hệ thống](#7-phân-quyền-toàn-hệ-thống)
8. [Luồng xác thực JWT](#8-luồng-xác-thực-jwt)
9. [Mã lỗi & HTTP status](#9-mã-lỗi--http-status)
10. [Tài khoản admin dev](#10-tài-khoản-admin-dev)
11. [Cách test](#11-cách-test)
12. [Tích hợp Frontend](#12-tích-hợp-frontend)
13. [Checklist production](#13-checklist-production)
14. [Phụ lục — Tất cả response mẫu](#14-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

Portfolio API chia thành **3 vùng truy cập**:

```
┌─────────────────────────────────────────────────────────────┐
│  VÙNG 1 — PUBLIC (không cần token)                          │
│  GET  /api/public/*                                         │
│  POST /api/contact                                          │
│  POST /api/auth/login                                       │
│  POST /api/auth/refresh                                     │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  VÙNG 2 — ADMIN (bắt buộc Bearer JWT, role = ADMIN)         │
│  GET  /api/auth/me                                          │
│  POST /api/auth/logout                                      │
│  /api/admin/**                                              │
│  /api/messages/**                                           │
│  /api/upload/**                                             │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│  VÙNG 3 — MỞ (tạm thời, chưa khóa)                          │
│  /api/test-apis/**  (module demo)                           │
│  Các route khác chưa khai báo trong SecurityConfig          │
└─────────────────────────────────────────────────────────────┘
```

**Nguyên tắc:**
- Password **không bao giờ** trả về client — chỉ lưu `password_hash` (bcrypt) trong DB.
- Access token ngắn hạn (mặc định **1 giờ**).
- Refresh token dài hạn (mặc định **30 ngày**), lưu hash trong DB.
- Phân quyền thật sự nằm ở **Backend** — FE guard chỉ ẩn UI.

---

## 2. Response envelope chung

Mọi endpoint trả về `ApiResponse<T>`:

| Field | Type | Mô tả |
|-------|------|-------|
| `success` | `boolean` | `true` khi thành công, `false` khi lỗi |
| `message` | `string` \| `null` | Thông báo cho người dùng. Bỏ qua khi `null` |
| `data` | `T` \| `null` | Payload chính. Bỏ qua khi `null` |
| `timestamp` | `string` (ISO-8601) | Thời điểm server tạo response |
| `error` | `string` \| `null` | Tên enum `ApiError` khi lỗi, vd `"AUTH_UNAUTHORIZED"`, `"VALIDATION_FAILED"`. Bỏ qua khi `null` |

> **Lưu ý:** `error` serialize dạng **string** (tên enum), không phải object `{ code, message }`. Chi tiết mã HTTP ↔ enum xem [§9](#9-mã-lỗi--http-status).

**Validation error (422)** — field lỗi nằm trong `data`:

```json
{
  "success": false,
  "message": "Validation failed for 2 field(s)",
  "data": {
    "email": "must not be blank",
    "password": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-13T09:00:00Z"
}
```

**Business error (4xx)** — không có `data`:

```json
{
  "success": false,
  "message": "Invalid email or password",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T09:00:00Z"
}
```

---

## 3. Cấu trúc file

```
src/main/java/com/portfolio/
├── module/auth/
│   ├── AuthController.java
│   ├── AuthService.java
│   ├── domain/ (AdminUser, RefreshToken, AdminRole, *Repository)
│   └── dto/ (AuthDto, AuthMapper)
├── infrastructure/security/ (JwtService, JwtAuthenticationFilter, ...)
├── config/ (SecurityConfig, JwtProperties, AdminUserSeeder, ...)
└── shared/ (ApiError, GlobalExceptionHandler)
```

---

## 4. Database

### Bảng `admin_users`

| Column | Type | Mô tả |
|--------|------|-------|
| `id` | UUID PK | Khóa chính |
| `email` | VARCHAR UNIQUE | Email đăng nhập |
| `password_hash` | VARCHAR | bcrypt cost 12 |
| `name` | VARCHAR(150) | Tên hiển thị |
| `avatar` | VARCHAR(500) | URL avatar, có thể `null` |
| `role` | VARCHAR | `ADMIN` |
| `is_active` | BOOLEAN | `false` = khóa tài khoản |
| `last_login_at` | TIMESTAMP | Lần login cuối |
| + audit columns | | `created_at`, `updated_at`, `deleted`... |

### Bảng `refresh_tokens`

| Column | Type | Mô tả |
|--------|------|-------|
| `id` | UUID PK | Khóa chính |
| `user_id` | UUID FK | → `admin_users.id` |
| `token_hash` | VARCHAR UNIQUE | SHA-256 của raw refresh token |
| `expires_at` | TIMESTAMP | Hết hạn (30 ngày) |
| `revoked_at` | TIMESTAMP NULL | Set khi logout |

> Refresh token **không lưu plain text** trong DB — chỉ lưu hash SHA-256.

---

## 5. Cấu hình application

| Setting | Default | Mô tả |
|---------|---------|-------|
| `app.jwt.access-token-expiration-seconds` | `3600` | Access token TTL (giây) |
| `app.jwt.refresh-token-expiration-days` | `30` | Refresh token TTL (ngày) |
| `app.auth.login-rate-limit` | `10` | Số lần login tối đa |
| `app.auth.login-rate-window-seconds` | `60` | Cửa sổ rate limit (giây) |
| `app.admin.seed-enabled` | `false` (prod) / `true` (dev) | Tự seed admin |

**JWT payload (access token):**

| Claim | Type | Mô tả |
|-------|------|-------|
| `sub` | `string` (UUID) | ID admin user |
| `email` | `string` | Email admin |
| `role` | `string` | `"ADMIN"` |
| `iat` | `number` | Issued-at (Unix seconds) |
| `exp` | `number` | Expiry (Unix seconds) |

---

## 6. Chi tiết từng API

> **Response mẫu đầy đủ (success + error):** xem [Phụ lục §14](#14-phụ-lục--tất-cả-response-mẫu).

### 6.1 `POST /api/auth/login` — Đăng nhập

| | |
|---|---|
| **Auth** | Không cần (public) |
| **Rate limit** | 10 lần / 60 giây / IP |
| **Content-Type** | `application/json` |
| **HTTP success** | `200` |

#### Request body — `LoginRequest`

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `email` | `string` | ✅ | `@NotBlank`, `@Email` | Email đăng nhập. Server trim whitespace trước khi lookup. Lookup **không phân biệt hoa thường** |
| `password` | `string` | ✅ | `@NotBlank` | Mật khẩu plain-text. **Không trim** bởi server. So sánh với bcrypt hash |

**Ví dụ:**
```json
{
  "email": "admin@yenhs.dev",
  "password": "Admin@123456"
}
```

#### Response `data` — `LoginResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `accessToken` | `string` | JWT access token (HS256) |
| `refreshToken` | `string` | Raw refresh token (48 bytes, Base64 URL). Chỉ trả 1 lần tại login |
| `expiresIn` | `number` | Thời gian sống access token (giây), mặc định `3600` |
| `user` | `UserResponse` | Thông tin admin (xem bảng dưới) |

**`user` — `UserResponse`:**

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID admin |
| `email` | `string` | Email |
| `name` | `string` | Tên hiển thị |
| `avatar` | `string` \| `null` | URL avatar |
| `role` | `string` | `"ADMIN"` |

**Side effects:** Cập nhật `last_login_at`; tạo refresh token mới trong DB.

#### Response mẫu (`200`)

```json
{
  "success": true,
  "message": "Đăng nhập thành công",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "kR3f8xP2mN9vL1qW7yT0uA5bC6dE4gH8jK2lM3nO",
    "expiresIn": 3600,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "admin@yenhs.dev",
      "name": "Yen Hoang",
      "avatar": "https://api.dicebear.com/7.x/avataaars/svg?seed=Yen",
      "role": "ADMIN"
    }
  },
  "timestamp": "2026-07-13T10:00:00Z"
}
```

#### Mục đích từng field trong response

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `success` | FE kiểm tra login có thành công không trước khi lưu token |
| `message` | Hiển thị toast/snackbar "Đăng nhập thành công" |
| `data.accessToken` | Lưu vào `localStorage.admin_token`; gắn header `Authorization: Bearer ...` cho mọi API admin |
| `data.refreshToken` | Lưu vào `localStorage.admin_refresh_token`; dùng gọi `/api/auth/refresh` khi access token hết hạn |
| `data.expiresIn` | FE tính thời điểm hết hạn token (giây) để chủ động refresh trước khi expire |
| `data.user.id` | Khóa định danh admin; dùng audit/log nếu cần |
| `data.user.email` | Hiển thị email trên header admin, profile dropdown |
| `data.user.name` | Hiển thị tên admin trên UI (sidebar, avatar label) |
| `data.user.avatar` | Render ảnh đại diện admin; fallback UI nếu `null` |
| `data.user.role` | FE guard kiểm tra quyền (`ADMIN`); ẩn menu không phù hợp |
| `timestamp` | Debug/log; không bắt buộc cho business logic |

#### Lỗi thường gặp

| HTTP | Code | Khi nào |
|------|------|---------|
| `401` | `AUTH_UNAUTHORIZED` | Sai email hoặc password (cùng message, không tiết lộ email tồn tại) |
| `403` | `FORBIDDEN` | Tài khoản bị khóa (`is_active = false`) |
| `422` | `VALIDATION_FAILED` | Thiếu/sai format email, password |
| `429` | `RATE_LIMIT` | Login quá nhiều lần từ cùng IP |
| `400` | `BAD_REQUEST` | JSON không hợp lệ |

#### Response mẫu — Lỗi

**`401` — Sai email hoặc password**

```json
{
  "success": false,
  "message": "Invalid email or password",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:00:01Z"
}
```

**`403` — Tài khoản bị khóa**

```json
{
  "success": false,
  "message": "Account is disabled",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:00:02Z"
}
```

**`422` — Validation thất bại**

```json
{
  "success": false,
  "message": "Validation failed for 2 field(s)",
  "data": {
    "email": "must be a well-formed email address",
    "password": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-13T10:00:03Z"
}
```

**`429` — Rate limit**

```json
{
  "success": false,
  "message": "Too many login attempts. Please try again later.",
  "error": "RATE_LIMIT",
  "timestamp": "2026-07-13T10:00:04Z"
}
```

**`400` — JSON malformed**

```json
{
  "success": false,
  "message": "Malformed JSON request body",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-13T10:00:05Z"
}
```

---

### 6.2 `POST /api/auth/logout` — Đăng xuất

| | |
|---|---|
| **Auth** | ✅ `Authorization: Bearer {accessToken}` + role `ADMIN` |
| **Content-Type** | `application/json` (body tùy chọn) |
| **HTTP success** | `200` |

#### Request header

| Header | Bắt buộc | Mô tả |
|--------|:--------:|-------|
| `Authorization` | ✅ | `Bearer {accessToken}` |

#### Request body — `LogoutRequest` (tùy chọn)

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `refreshToken` | `string` | ❌ | Không có | Nếu gửi và không rỗng → revoke refresh token đó trong DB (`revoked_at`) |

**Các trường hợp:**

| Body | Hành vi |
|------|---------|
| Không gửi body | Xóa SecurityContext, trả success |
| `{ "refreshToken": "..." }` | Revoke token + xóa context |
| `{}` hoặc `refreshToken` rỗng | Không revoke token, vẫn trả success |

#### Response

| Field | Type | Mô tả |
|-------|------|-------|
| `success` | `boolean` | `true` |
| `message` | `string` | `"Đã đăng xuất"` |
| `data` | `null` | Không có payload |

#### Response mẫu (`200`)

```json
{
  "success": true,
  "message": "Đã đăng xuất",
  "timestamp": "2026-07-13T10:05:00Z"
}
```

> `data` không xuất hiện trong JSON (`@JsonInclude(NON_NULL)`).

#### Mục đích từng field trong response

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `success` | FE xác nhận logout server-side thành công |
| `message` | Hiển thị "Đã đăng xuất" cho user |
| `data` | Luôn `null` — không có payload; FE tự xóa token/local storage |
| `timestamp` | Thời điểm server xử lý logout |

**FE sau khi nhận response:** xóa `admin_token`, `admin_refresh_token`, `admin_user` khỏi storage và redirect `/admin/login`.

#### Lỗi thường gặp

| HTTP | Code | Khi nào |
|------|------|---------|
| `401` | `AUTH_UNAUTHORIZED` | Thiếu/invalid/expired JWT |
| `403` | `FORBIDDEN` | Không đủ quyền |

#### Response mẫu — Lỗi

**`401` — Thiếu header Authorization**

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:05:01Z"
}
```

**`401` — Access token hết hạn hoặc invalid**

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:05:02Z"
}
```

**`403` — Token hợp lệ nhưng không có role ADMIN**

```json
{
  "success": false,
  "message": "Access denied",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:05:03Z"
}
```

---

### 6.3 `POST /api/auth/refresh` — Làm mới access token

| | |
|---|---|
| **Auth** | Không cần (public). Xác thực qua refresh token trong body |
| **Content-Type** | `application/json` |
| **HTTP success** | `200` |

> **Lưu ý:** Refresh **không** rotate refresh token — chỉ trả access token mới.

#### Request body — `RefreshRequest`

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `refreshToken` | `string` | ✅ | `@NotBlank` | Raw refresh token từ response login |

**Ví dụ:**
```json
{
  "refreshToken": "raw-refresh-token-string"
}
```

#### Response `data` — `RefreshResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `accessToken` | `string` | JWT access token mới |
| `expiresIn` | `number` | Thời gian sống access token (giây) |

#### Response mẫu (`200`)

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...new",
    "expiresIn": 3600
  },
  "timestamp": "2026-07-13T10:10:00Z"
}
```

#### Mục đích từng field trong response

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `success` | FE biết refresh thành công, có thể retry request bị 401 |
| `message` | Thông báo mặc định; thường không hiển thị UI |
| `data.accessToken` | **Thay thế** token cũ trong storage; interceptor dùng token mới |
| `data.expiresIn` | Cập nhật timer hết hạn token trên FE |
| `timestamp` | Debug/log |

> Response **không** trả `refreshToken` mới — FE giữ refresh token cũ cho đến khi logout.

#### Lỗi thường gặp

| HTTP | Code | Message | Khi nào |
|------|------|---------|---------|
| `401` | `TOKEN_INVALID` | `"Refresh token invalid"` | Hash không tồn tại trong DB |
| `401` | `TOKEN_INVALID` | `"Refresh token expired"` | Token bị revoke hoặc `expires_at` đã qua |
| `403` | `FORBIDDEN` | `"Account is disabled"` | User liên kết bị khóa |
| `422` | `VALIDATION_FAILED` | — | Thiếu `refreshToken` |
| `400` | `BAD_REQUEST` | `"Malformed JSON request body"` | JSON không hợp lệ |

#### Response mẫu — Lỗi

**`401` — Refresh token không tồn tại**

```json
{
  "success": false,
  "message": "Refresh token invalid",
  "error": "TOKEN_INVALID",
  "timestamp": "2026-07-13T10:10:01Z"
}
```

**`401` — Refresh token hết hạn hoặc đã revoke**

```json
{
  "success": false,
  "message": "Refresh token expired",
  "error": "TOKEN_INVALID",
  "timestamp": "2026-07-13T10:10:02Z"
}
```

**`403` — Tài khoản bị khóa**

```json
{
  "success": false,
  "message": "Account is disabled",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:10:03Z"
}
```

**`422` — Thiếu refreshToken**

```json
{
  "success": false,
  "message": "Validation failed for 1 field(s)",
  "data": {
    "refreshToken": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-13T10:10:04Z"
}
```

**`400` — JSON malformed**

```json
{
  "success": false,
  "message": "Malformed JSON request body",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-13T10:10:05Z"
}
```

---

### 6.4 `GET /api/auth/me` — Thông tin admin hiện tại

| | |
|---|---|
| **Auth** | ✅ `Authorization: Bearer {accessToken}` + role `ADMIN` |
| **Request body** | Không có |
| **HTTP success** | `200` |

#### Request header

| Header | Bắt buộc | Mô tả |
|--------|:--------:|-------|
| `Authorization` | ✅ | `Bearer {accessToken}` |

#### Response `data` — `UserResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID admin |
| `email` | `string` | Email |
| `name` | `string` | Tên hiển thị |
| `avatar` | `string` \| `null` | URL avatar |
| `role` | `string` | `"ADMIN"` |

**FE usage:** App khởi động → có token trong storage → gọi `/api/auth/me` → `200` giữ session, `401` logout.

#### Response mẫu (`200`)

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@yenhs.dev",
    "name": "Yen Hoang",
    "avatar": "https://api.dicebear.com/7.x/avataaars/svg?seed=Yen",
    "role": "ADMIN"
  },
  "timestamp": "2026-07-13T10:15:00Z"
}
```

#### Mục đích từng field trong response

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `success` | FE xác nhận session còn hợp lệ khi app khởi động lại |
| `message` | Thông báo mặc định |
| `data.id` | Định danh admin hiện tại |
| `data.email` | Hiển thị trên UI admin; so khớp với JWT claim |
| `data.name` | Render tên trên header/sidebar |
| `data.avatar` | Ảnh profile admin |
| `data.role` | Kiểm tra quyền truy cập route admin |
| `timestamp` | Debug/log |

#### Lỗi thường gặp

| HTTP | Code | Khi nào |
|------|------|---------|
| `401` | `AUTH_UNAUTHORIZED` | Thiếu/invalid JWT, user đã bị xóa |
| `403` | `FORBIDDEN` | Không đủ quyền |

> JWT hợp lệ cho account bị disable vẫn có thể trả `200` cho đến khi token hết hạn (`me()` không re-check `is_active`).

#### Response mẫu — Lỗi

**`401` — Thiếu header Authorization**

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:15:01Z"
}
```

**`401` — Access token hết hạn hoặc invalid**

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:15:02Z"
}
```

**`401` — User đã bị xóa khỏi DB (JWT còn hợp lệ)**

```json
{
  "success": false,
  "message": "User not found",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:15:03Z"
}
```

**`403` — Không có role ADMIN**

```json
{
  "success": false,
  "message": "Access denied",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:15:04Z"
}
```

---

## 7. Phân quyền toàn hệ thống

### Ma trận Auth endpoints

| Endpoint | Method | Auth |
|----------|--------|------|
| `/api/auth/login` | POST | Public |
| `/api/auth/refresh` | POST | Public |
| `/api/auth/logout` | POST | Bearer JWT + `ADMIN` |
| `/api/auth/me` | GET | Bearer JWT + `ADMIN` |

### Pipeline kiểm tra quyền

```
Request → CORS Filter → JwtAuthenticationFilter → Spring Security → Controller
```

| HTTP | Ý nghĩa | Khi nào |
|------|---------|---------|
| **401** | Chưa đăng nhập / token hết hạn / token sai | Không gửi header, token invalid |
| **403** | Đã login nhưng không đủ quyền | Role ≠ ADMIN, account bị khóa |

---

## 8. Luồng xác thực JWT

### Login

```
FE → POST /api/auth/login { email, password }
   → verify bcrypt → generate JWT + refresh token
   → save refresh_tokens → return tokens + user
```

### Token hết hạn

```
FE → API → 401
FE → POST /api/auth/refresh { refreshToken }
   → 200 { accessToken } → retry request
   → 401 → logout + redirect /admin/login
```

---

## 9. Mã lỗi & HTTP status

| Enum `error` | HTTP | Mô tả |
|--------------|------|-------|
| `AUTH_UNAUTHORIZED` | 401 | Sai credentials / chưa login / token invalid |
| `TOKEN_INVALID` | 401 | Refresh token invalid/expired |
| `TOKEN_EXPIRED` | 401 | Định nghĩa trong code; filter thường trả `AUTH_UNAUTHORIZED` |
| `FORBIDDEN` | 403 | Không đủ quyền / account bị khóa |
| `RATE_LIMIT` | 429 | Login quá nhiều lần |
| `VALIDATION_FAILED` | 422 | Validation body thất bại |
| `BAD_REQUEST` | 400 | JSON malformed |

> Mỗi enum còn có `code` nội bộ (vd `ERR_1005` cho `TOKEN_INVALID`) — FE chỉ cần đọc field `error` (string enum name) và `message`.

---

## 10. Tài khoản admin dev

| | |
|---|---|
| **Email** | `admin@yenhs.dev` |
| **Password** | `Admin@123456` |
| **Role** | `ADMIN` |

Tự tạo qua `AdminUserSeeder` khi `app.admin.seed-enabled: true` (dev).

---

## 11. Cách test

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@yenhs.dev\",\"password\":\"Admin@123456\"}"

# Me
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer TOKEN"

# Refresh
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"REFRESH_TOKEN\"}"

# Logout
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"REFRESH_TOKEN\"}"
```

---

## 12. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `AUTH_LOGIN` | `POST /api/auth/login` |
| `AUTH_LOGOUT` | `POST /api/auth/logout` |
| `AUTH_REFRESH` | `POST /api/auth/refresh` |
| `AUTH_ME` | `GET /api/auth/me` |

| API field | FE storage |
|-----------|------------|
| `data.accessToken` | `localStorage.admin_token` |
| `data.user` | `localStorage.admin_user` |
| `data.refreshToken` | `localStorage.admin_refresh_token` |

---

## 13. Checklist production

- [ ] Set `JWT_SECRET` qua env (≥ 32 ký tự, random)
- [ ] `app.admin.seed-enabled: false`
- [ ] Không hardcode password trong YAML
- [ ] Bật HTTPS
- [ ] Review CORS `allowed-origins`
- [ ] Cân nhắc httpOnly cookie cho refresh token

---

## 14. Phụ lục — Tất cả response mẫu

> Tổng hợp **mọi response** của 4 endpoint Auth. Mọi response đều bọc trong `ApiResponse<T>`.

### `POST /api/auth/login`

#### `200` — Thành công

```json
{
  "success": true,
  "message": "Đăng nhập thành công",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAiLCJlbWFpbCI6ImFkbWluQHllbmhzLmRldiIsInJvbGUiOiJBRE1JTiIsImlhdCI6MTc1MjQwMDAwMCwiZXhwIjoxNzUyNDAzNjAwfQ.xxxxx",
    "refreshToken": "kR3f8xP2mN9vL1qW7yT0uA5bC6dE4gH8jK2lM3nO5pQ7rS9tU1vW3xY5zA7bC9dE",
    "expiresIn": 3600,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "admin@yenhs.dev",
      "name": "Yen Hoang",
      "avatar": "https://api.dicebear.com/7.x/avataaars/svg?seed=Yen",
      "role": "ADMIN"
    }
  },
  "timestamp": "2026-07-13T10:00:00Z"
}
```

#### `401` — Sai email hoặc password

```json
{
  "success": false,
  "message": "Invalid email or password",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:00:01Z"
}
```

#### `403` — Tài khoản bị khóa

```json
{
  "success": false,
  "message": "Account is disabled",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:00:02Z"
}
```

#### `422` — Validation thất bại

```json
{
  "success": false,
  "message": "Validation failed for 2 field(s)",
  "data": {
    "email": "must be a well-formed email address",
    "password": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-13T10:00:03Z"
}
```

#### `429` — Rate limit

```json
{
  "success": false,
  "message": "Too many login attempts. Please try again later.",
  "error": "RATE_LIMIT",
  "timestamp": "2026-07-13T10:00:04Z"
}
```

#### `400` — JSON malformed

```json
{
  "success": false,
  "message": "Malformed JSON request body",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-13T10:00:05Z"
}
```

---

### `POST /api/auth/logout`

#### `200` — Thành công (có hoặc không gửi body)

```json
{
  "success": true,
  "message": "Đã đăng xuất",
  "timestamp": "2026-07-13T10:05:00Z"
}
```

> `data` không xuất hiện trong JSON vì `@JsonInclude(NON_NULL)`.

#### `401` — Thiếu hoặc invalid JWT

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:05:01Z"
}
```

#### `403` — Không có role ADMIN

```json
{
  "success": false,
  "message": "Access denied",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:05:02Z"
}
```

---

### `POST /api/auth/refresh`

#### `200` — Thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAiLCJlbWFpbCI6ImFkbWluQHllbmhzLmRldiIsInJvbGUiOiJBRE1JTiIsImlhdCI6MTc1MjQwMDAwMCwiZXhwIjoxNzUyNDAzNjAwfQ.yyyyy",
    "expiresIn": 3600
  },
  "timestamp": "2026-07-13T10:10:00Z"
}
```

#### `401` — Refresh token invalid

```json
{
  "success": false,
  "message": "Refresh token invalid",
  "error": "TOKEN_INVALID",
  "timestamp": "2026-07-13T10:10:01Z"
}
```

#### `401` — Refresh token expired / revoked

```json
{
  "success": false,
  "message": "Refresh token expired",
  "error": "TOKEN_INVALID",
  "timestamp": "2026-07-13T10:10:02Z"
}
```

#### `403` — Tài khoản bị khóa

```json
{
  "success": false,
  "message": "Account is disabled",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:10:03Z"
}
```

#### `422` — Thiếu refreshToken

```json
{
  "success": false,
  "message": "Validation failed for 1 field(s)",
  "data": {
    "refreshToken": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-13T10:10:04Z"
}
```

#### `400` — JSON malformed

```json
{
  "success": false,
  "message": "Malformed JSON request body",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-13T10:10:05Z"
}
```

---

### `GET /api/auth/me`

#### `200` — Thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@yenhs.dev",
    "name": "Yen Hoang",
    "avatar": "https://api.dicebear.com/7.x/avataaars/svg?seed=Yen",
    "role": "ADMIN"
  },
  "timestamp": "2026-07-13T10:15:00Z"
}
```

#### `200` — Avatar null

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@yenhs.dev",
    "name": "Yen Hoang",
    "avatar": null,
    "role": "ADMIN"
  },
  "timestamp": "2026-07-13T10:15:00Z"
}
```

#### `401` — Thiếu hoặc invalid JWT

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:15:01Z"
}
```

#### `401` — User đã bị xóa

```json
{
  "success": false,
  "message": "User not found",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-13T10:15:02Z"
}
```

#### `403` — Không có role ADMIN

```json
{
  "success": false,
  "message": "Access denied",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-13T10:15:03Z"
}
```

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error) cho tất cả Auth API*
