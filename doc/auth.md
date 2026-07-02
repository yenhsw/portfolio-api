# AUTH — Tài liệu Backend (JWT Security)

Tài liệu mô tả module xác thực Admin cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/auth.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.auth` |
| Bảo mật | Spring Security + JWT (stateless) |
| Role hiện tại | `ADMIN` (duy nhất) |
| Swagger | `http://localhost:8080/swagger-ui.html` → nhóm **Auth** |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Các bước triển khai](#2-các-bước-triển-khai)
3. [Cấu trúc file & vai trò từng file](#3-cấu-trúc-file--vai-trò-từng-file)
4. [Thiết kế database (Code-first)](#4-thiết-kế-database-code-first)
5. [Cấu hình application](#5-cấu-hình-application)
6. [API Auth — chi tiết endpoint](#6-api-auth--chi-tiết-endpoint)
7. [Phân quyền toàn hệ thống](#7-phân-quyền-toàn-hệ-thống)
8. [Luồng xác thực JWT](#8-luồng-xác-thực-jwt)
9. [Mã lỗi & HTTP status](#9-mã-lỗi--http-status)
10. [Tài khoản admin dev](#10-tài-khoản-admin-dev)
11. [Cách test](#11-cách-test)
12. [Tích hợp Frontend](#12-tích-hợp-frontend)
13. [Checklist production](#13-checklist-production)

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

## 2. Các bước triển khai

### Bước 1 — Thêm dependencies (`pom.xml`)

| Dependency | Mục đích |
|------------|----------|
| `spring-boot-starter-security` | Filter chain, phân quyền HTTP |
| `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (0.12.6) | Tạo / verify JWT |
| `spring-security-test` | Test security (scope test) |

### Bước 2 — Thiết kế database bằng JPA Entity (Code-first)

- Tạo entity `AdminUser` → bảng `admin_users`
- Tạo entity `RefreshToken` → bảng `refresh_tokens`
- Hibernate `ddl-auto: update` tự tạo/cập nhật bảng khi app khởi động
- Index bổ sung trong `src/main/resources/db/schema-dev.sql`

### Bước 3 — Infrastructure Security

- `JwtService` — ký và parse JWT (HS256)
- `JwtAuthenticationFilter` — đọc header `Authorization: Bearer ...` mỗi request
- `AdminUserDetailsService` + `AdminUserPrincipal` — tích hợp Spring Security
- `LoginRateLimiter` — giới hạn số lần login theo IP

### Bước 4 — Module Auth (Controller / Service / DTO)

- `AuthController` — 4 endpoint REST
- `AuthService` — logic login, logout, refresh, me
- `AuthDto` — request/response wrapper

### Bước 5 — Cấu hình Security

- `SecurityConfig` — khai báo route public vs admin, CORS, stateless session
- `AdminUserSeeder` — tự tạo admin lần đầu (dev)
- `JwtProperties`, `AdminSeedProperties` — đọc config từ YAML

### Bước 6 — Cập nhật shared layer

- `ApiError` — thêm `AUTH_UNAUTHORIZED`, `RATE_LIMIT`
- `GlobalExceptionHandler` — xử lý `AuthenticationException`, `AccessDeniedException`
- `OpenApiConfig` — Bearer JWT trên Swagger UI

---

## 3. Cấu trúc file & vai trò từng file

```
src/main/java/com/portfolio/
│
├── module/auth/                          ← Module nghiệp vụ Auth
│   ├── AuthController.java               ← REST API: login, logout, refresh, me
│   ├── AuthService.java                  ← Logic xác thực, tạo/revoke token
│   ├── domain/
│   │   ├── AdminRole.java                ← Enum role: ADMIN
│   │   ├── AdminUser.java                ← Entity JPA → bảng admin_users
│   │   ├── RefreshToken.java             ← Entity JPA → bảng refresh_tokens
│   │   ├── AdminUserRepository.java      ← Truy vấn user theo email
│   │   └── RefreshTokenRepository.java   ← Truy vấn refresh token theo hash
│   └── dto/
│       ├── AuthDto.java                  ← LoginRequest, LoginResponse, UserResponse...
│       └── AuthMapper.java               ← Map AdminUser → UserResponse
│
├── infrastructure/security/              ← Hạ tầng bảo mật
│   ├── JwtService.java                   ← Tạo/verify JWT access token
│   ├── JwtAuthenticationFilter.java      ← Filter đọc Bearer token mỗi request
│   ├── AdminUserPrincipal.java           ← UserDetails cho Spring Security
│   ├── AdminUserDetailsService.java      ← Load user từ DB theo email/id
│   └── LoginRateLimiter.java             ← Chống brute force login theo IP
│
├── config/
│   ├── SecurityConfig.java               ← ★ Phân quyền route, CORS, password encoder
│   ├── JwtProperties.java                ← Đọc app.jwt.* từ YAML
│   ├── AdminSeedProperties.java          ← Đọc app.admin.* từ YAML
│   ├── AdminUserSeeder.java              ← Seed tài khoản admin lần đầu (dev)
│   └── OpenApiConfig.java                ← Swagger + Bearer auth scheme
│
└── shared/
    ├── response/ApiError.java            ← Mã lỗi AUTH_UNAUTHORIZED, TOKEN_INVALID...
    └── exception/GlobalExceptionHandler.java ← Trả ApiResponse khi 401/403

src/main/resources/
├── application.yml                       ← Config JWT, CORS, rate limit (base)
├── application-dev.yml                   ← Bật seed admin + password dev
├── application-prod.yml                  ← Tắt seed admin
├── application-staging.yml               ← Tắt seed admin
└── db/schema-dev.sql                     ← Index cho admin_users, refresh_tokens

pom.xml                                   ← Dependencies Security + JJWT
```

### Bảng tóm tắt vai trò

| File | Làm gì |
|------|--------|
| `SecurityConfig.java` | **Trung tâm phân quyền** — quyết định API nào public, API nào cần ADMIN |
| `JwtAuthenticationFilter.java` | Parse JWT từ header, gắn user vào `SecurityContext` |
| `JwtService.java` | Ký JWT với secret key, kiểm tra expiry |
| `AuthService.java` | Verify password bcrypt, tạo token, revoke refresh token |
| `AuthController.java` | Expose REST endpoint cho FE gọi |
| `AdminUser.java` | Lưu thông tin admin (email, password hash, role...) |
| `RefreshToken.java` | Lưu refresh token (hash, không lưu plain text) |
| `AdminUserSeeder.java` | Dev: tự insert admin nếu chưa có |
| `LoginRateLimiter.java` | Block IP login quá 10 lần/phút |

---

## 4. Thiết kế database (Code-first)

Hibernate tự tạo bảng từ entity. Schema logic:

### Bảng `admin_users`

| Column | Type | Mô tả |
|--------|------|-------|
| `id` | UUID PK | Primary key |
| `email` | VARCHAR UNIQUE | Email đăng nhập |
| `password_hash` | VARCHAR | bcrypt cost 12 |
| `name` | VARCHAR | Tên hiển thị |
| `avatar` | VARCHAR | URL avatar |
| `role` | VARCHAR | `ADMIN` |
| `is_active` | BOOLEAN | `false` = khóa tài khoản |
| `last_login_at` | TIMESTAMP | Lần login cuối |
| `created_at` | TIMESTAMP | Audit |
| `updated_at` | TIMESTAMP | Audit |
| `created_by` | VARCHAR(100) | Audit |
| `updated_by` | VARCHAR(100) | Audit |
| `deleted` | BOOLEAN | Soft delete |

Entity: `AdminUser.java` extends `BaseEntity`

### Bảng `refresh_tokens`

| Column | Type | Mô tả |
|--------|------|-------|
| `id` | UUID PK | Primary key |
| `user_id` | UUID FK | → `admin_users.id` |
| `token_hash` | VARCHAR UNIQUE | SHA-256 của raw refresh token |
| `expires_at` | TIMESTAMP | Hết hạn (30 ngày) |
| `revoked_at` | TIMESTAMP NULL | Set khi logout |
| + audit columns | | Từ `BaseEntity` |

Entity: `RefreshToken.java` extends `BaseEntity`

> **Lưu ý:** Refresh token **không lưu plain text** trong DB — chỉ lưu hash SHA-256.

---

## 5. Cấu hình application

### `application.yml` (base)

```yaml
app:
  cors:
    allowed-origins: http://localhost:4200
  jwt:
    secret: ${JWT_SECRET:change-me-in-production-use-at-least-256-bit-secret-key!!}
    access-token-expiration-seconds: 3600      # 1 giờ
    refresh-token-expiration-days: 30
  admin:
    seed-enabled: false                          # prod/staging: luôn false
    seed-email: admin@yenhs.dev
    seed-password: ${ADMIN_SEED_PASSWORD:}
    seed-name: Yen Hoang
    seed-avatar: https://api.dicebear.com/7.x/avataaars/svg?seed=Yen
  auth:
    login-rate-limit: 10                         # 10 lần
    login-rate-window-seconds: 60                # / 1 phút / IP

spring:
  profiles:
    active: dev                                  # Mặc định chạy dev
```

### `application-dev.yml`

```yaml
app:
  admin:
    seed-enabled: true
    seed-password: ${ADMIN_SEED_PASSWORD:Admin@123456}
```

### Biến môi trường production

| Biến | Bắt buộc | Mô tả |
|------|----------|-------|
| `JWT_SECRET` | ✅ | Secret key ≥ 32 ký tự |
| `ADMIN_SEED_PASSWORD` | ❌ | Chỉ dùng khi seed admin thủ công |

---

## 6. API Auth — chi tiết endpoint

Tất cả response theo wrapper `ApiResponse<T>`:

```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-07-02T10:00:00Z",
  "error": null
}
```

---

### 6.1 `POST /api/auth/login` — Đăng nhập

| | |
|---|---|
| **Auth** | ❌ Public |
| **Rate limit** | 10 lần/phút/IP |

**Request:**
```json
{
  "email": "admin@yenhs.dev",
  "password": "Admin@123456"
}
```

**Response 200:**
```json
{
  "success": true,
  "message": "Đăng nhập thành công",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIs...",
    "refreshToken": "raw-refresh-token-string",
    "expiresIn": 3600,
    "user": {
      "id": "550e8400-e29b-41d4-a716-446655440000",
      "email": "admin@yenhs.dev",
      "name": "Yen Hoang",
      "avatar": "https://api.dicebear.com/7.x/avataaars/svg?seed=Yen",
      "role": "ADMIN"
    }
  }
}
```

**Lỗi thường gặp:**

| HTTP | Code | Khi nào |
|------|------|---------|
| 401 | `AUTH_UNAUTHORIZED` | Sai email/password |
| 403 | `FORBIDDEN` | Tài khoản bị khóa (`is_active = false`) |
| 422 | `VALIDATION_FAILED` | Thiếu email/password, email không hợp lệ |
| 429 | `RATE_LIMIT` | Login quá nhiều lần |

---

### 6.2 `POST /api/auth/logout` — Đăng xuất

| | |
|---|---|
| **Auth** | ✅ Bearer JWT + role ADMIN |

**Request header:**
```
Authorization: Bearer {accessToken}
```

**Request body (optional):**
```json
{
  "refreshToken": "raw-refresh-token-string"
}
```

**Response 200:**
```json
{
  "success": true,
  "message": "Đã đăng xuất",
  "data": null
}
```

> Gửi kèm `refreshToken` trong body để backend revoke token đó trong DB.

---

### 6.3 `POST /api/auth/refresh` — Làm mới access token

| | |
|---|---|
| **Auth** | ❌ Public (cần refresh token trong body) |

**Request:**
```json
{
  "refreshToken": "raw-refresh-token-string"
}
```

**Response 200:**
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJnew...",
    "expiresIn": 3600
  }
}
```

**Lỗi:** 401 `TOKEN_INVALID` — refresh token hết hạn, bị revoke, hoặc không tồn tại.

---

### 6.4 `GET /api/auth/me` — Thông tin admin hiện tại

| | |
|---|---|
| **Auth** | ✅ Bearer JWT + role ADMIN |

**Request header:**
```
Authorization: Bearer {accessToken}
```

**Response 200:**
```json
{
  "success": true,
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "admin@yenhs.dev",
    "name": "Yen Hoang",
    "avatar": "https://...",
    "role": "ADMIN"
  }
}
```

**FE usage:** App khởi động → nếu có token trong storage → gọi `/api/auth/me` → 200 giữ session, 401 logout.

---

### JWT payload

```json
{
  "sub": "550e8400-e29b-41d4-a716-446655440000",
  "email": "admin@yenhs.dev",
  "role": "ADMIN",
  "iat": 1719900000,
  "exp": 1719903600
}
```

---

## 7. Phân quyền toàn hệ thống

Cấu hình thực tế nằm trong `SecurityConfig.java`.

### 7.1 Ma trận phân quyền chi tiết

#### A. Không cần đăng nhập (Public)

| Endpoint | Method | Ai được gọi | Ghi chú |
|----------|--------|-------------|---------|
| `/api/auth/login` | POST | Ai cũng được | Rate limit 10/phút/IP |
| `/api/auth/refresh` | POST | Ai cũng được | Cần refresh token hợp lệ trong body |
| `/api/public/**` | GET | Ai cũng được | Dữ liệu Home (sẽ implement phase sau) |
| `/api/contact` | POST | Ai cũng được | Form liên hệ (sẽ implement phase sau) |
| `/swagger-ui/**` | GET | Ai cũng được | Swagger UI |
| `/v3/api-docs/**` | GET | Ai cũng được | OpenAPI spec |

#### B. Cần đăng nhập — role ADMIN

| Endpoint | Method | Role | Header bắt buộc |
|----------|--------|------|-----------------|
| `/api/auth/me` | GET | ADMIN | `Authorization: Bearer {token}` |
| `/api/auth/logout` | POST | ADMIN | `Authorization: Bearer {token}` |
| `/api/admin/**` | ALL | ADMIN | `Authorization: Bearer {token}` |
| `/api/messages/**` | ALL | ADMIN | `Authorization: Bearer {token}` |
| `/api/upload/**` | ALL | ADMIN | `Authorization: Bearer {token}` |

#### C. Tạm mở (chưa yêu cầu token)

| Endpoint | Method | Ghi chú |
|----------|--------|---------|
| `/api/test-apis/**` | ALL | Module demo — sẽ khóa hoặc xóa khi production |
| Mọi route khác chưa khai báo | ALL | `anyRequest().permitAll()` |

> **Khi thêm module mới (hero, footer...):** đặt route admin dưới `/api/admin/**` — tự động được bảo vệ bởi `SecurityConfig`.

### 7.2 Pipeline kiểm tra quyền

```
Request
  │
  ▼
[CORS Filter]
  │
  ▼
[JwtAuthenticationFilter]
  ├── Không có Authorization header → SecurityContext rỗng
  ├── Có Bearer token hợp lệ → gắn AdminUserPrincipal + role ADMIN
  └── Token invalid/expired → bỏ qua (coi như chưa login)
  │
  ▼
[Spring Security authorizeHttpRequests]
  ├── Route public → cho qua
  ├── Route cần ADMIN + chưa login → 401 AUTH_UNAUTHORIZED
  ├── Route cần ADMIN + đã login → cho qua
  └── Route cần ADMIN + sai role → 403 FORBIDDEN
  │
  ▼
[Controller]
```

### 7.3 401 vs 403

| HTTP | Ý nghĩa | Khi nào |
|------|---------|---------|
| **401 Unauthorized** | Chưa đăng nhập / token hết hạn / token sai | Không gửi header, token invalid |
| **403 Forbidden** | Đã login nhưng không đủ quyền | Token hợp lệ nhưng role ≠ ADMIN, hoặc account bị khóa |

### 7.4 Ma trận tóm tắt: Ai làm được gì?

| Hành động | Khách (anonymous) | Admin (đã login) |
|-----------|:-----------------:|:----------------:|
| Xem trang Home (`GET /api/public/*`) | ✅ | ✅ |
| Gửi form contact (`POST /api/contact`) | ✅ | ✅ |
| Login (`POST /api/auth/login`) | ✅ | ✅ |
| Refresh token | ✅ (cần refresh token) | ✅ |
| Vào `/admin/*` UI | ❌ FE redirect login | ✅ |
| Sửa nội dung (`/api/admin/**`) | ❌ 401 | ✅ |
| Upload ảnh (`/api/upload/**`) | ❌ 401 | ✅ |
| Đọc inbox (`/api/messages/**`) | ❌ 401 | ✅ |
| Gọi `/api/test-apis/**` | ✅ (tạm thời) | ✅ |

---

## 8. Luồng xác thực JWT

### Login

```
FE                          Backend                         DB
│                              │                              │
│ POST /api/auth/login         │                              │
│ { email, password }          │                              │
├─────────────────────────────►│                              │
│                              │ findByEmail + bcrypt verify  │
│                              ├─────────────────────────────►│
│                              │◄─────────────────────────────┤
│                              │ generate JWT access token    │
│                              │ generate refresh token (hash)│
│                              ├─────────────────────────────►│ save refresh_tokens
│◄─────────────────────────────┤                              │
│ accessToken + refreshToken   │                              │
│ + user                       │                              │
```

### Request admin có token

```
FE                          JwtAuthenticationFilter           Controller
│                              │                              │
│ GET /api/admin/hero          │                              │
│ Authorization: Bearer xxx    │                              │
├─────────────────────────────►│                              │
│                              │ verify JWT signature + exp   │
│                              │ load user → SecurityContext  │
│                              ├─────────────────────────────►│
│                              │                              │ business logic
│◄─────────────────────────────┴──────────────────────────────┤
│ 200 OK                                                       │
```

### Token hết hạn

```
FE → API → 401 TOKEN_EXPIRED
FE → POST /api/auth/refresh { refreshToken }
  → 200 { accessToken } → retry request
  → 401 → logout + redirect /admin/login
```

---

## 9. Mã lỗi & HTTP status

| ApiError code | HTTP | Mô tả |
|---------------|------|-------|
| `AUTH_UNAUTHORIZED` | 401 | Sai credentials / chưa login |
| `TOKEN_EXPIRED` | 401 | Access token hết hạn |
| `TOKEN_INVALID` | 401 | Token sai / refresh token invalid |
| `FORBIDDEN` | 403 | Không đủ quyền / account bị khóa |
| `RATE_LIMIT` | 429 | Login quá nhiều lần |
| `VALIDATION_FAILED` | 422 | Thiếu/sai format email, password |

Response lỗi mẫu:
```json
{
  "success": false,
  "message": "Invalid email or password",
  "data": null,
  "error": {
    "code": "AUTH_UNAUTHORIZED",
    "message": "Unauthorized"
  },
  "timestamp": "2026-07-02T10:00:00Z"
}
```

---

## 10. Tài khoản admin dev

Tự tạo lần đầu qua `AdminUserSeeder` khi `app.admin.seed-enabled: true`.

| | |
|---|---|
| **Email** | `admin@yenhs.dev` |
| **Password** | `Admin@123456` |
| **Role** | `ADMIN` |

> Chỉ dùng dev. Production: `seed-enabled: false`, tạo admin thủ công hoặc qua migration.

---

## 11. Cách test

### Chạy app

```bash
# PostgreSQL + database portfolio_dev phải tồn tại
.\mvnw.cmd spring-boot:run
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@yenhs.dev\",\"password\":\"Admin@123456\"}"
```

### Me (thay TOKEN)

```bash
curl http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer TOKEN"
```

### Refresh

```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"REFRESH_TOKEN\"}"
```

### Logout

```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"REFRESH_TOKEN\"}"
```

### Swagger UI

1. Mở `http://localhost:8080/swagger-ui.html`
2. Gọi `POST /api/auth/login` → copy `accessToken`
3. Click **Authorize** → nhập `Bearer {accessToken}`
4. Test các API admin

---

## 12. Tích hợp Frontend

Mapping với `portfolio-fe`:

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

FE files liên quan:
```
portfolio-fe/src/app/features/admin/store/auth.store.ts
portfolio-fe/src/app/features/admin/services/auth.service.ts
portfolio-fe/src/app/features/admin/interceptors/auth.interceptor.ts
portfolio-fe/src/app/features/admin/guards/auth.guard.ts
portfolio-fe/doc/auth.md
```

---

## 13. Checklist production

- [ ] Set `JWT_SECRET` qua env (≥ 32 ký tự, random)
- [ ] `app.admin.seed-enabled: false`
- [ ] Không hardcode password trong YAML
- [ ] Bật HTTPS
- [ ] Xóa/vô hiệu hóa `/api/test-apis/**` nếu không cần
- [ ] Review CORS `allowed-origins` — chỉ domain FE thật
- [ ] Cân nhắc httpOnly cookie cho refresh token (bảo mật hơn localStorage)

---

## File liên quan (Backend)

```
doc/auth.md                                          ← Tài liệu này
src/main/java/com/portfolio/module/auth/             ← Module Auth
src/main/java/com/portfolio/infrastructure/security/ ← JWT infrastructure
src/main/java/com/portfolio/config/SecurityConfig.java ← ★ Phân quyền
src/main/resources/application.yml
src/main/resources/application-dev.yml
portfolio-fe/doc/auth.md                             ← Spec FE (đối chiếu)
```

---

*Cập nhật: 2026-07-02 — Phase 1 Auth hoàn thành*
