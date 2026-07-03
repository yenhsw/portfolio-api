# HERO — Tài liệu Backend API

Tài liệu module **Hero Section** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/hero.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.hero` |
| Anchor Home | `#home` |
| Section type | **`1`** (Hero) |
| Base admin | `/api/admin/hero/*` |
| Base public | `/api/public/hero?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Các bước triển khai](#2-các-bước-triển-khai)
3. [Cấu trúc file & vai trò](#3-cấu-trúc-file--vai-trò)
4. [Database (Code-first)](#4-database-code-first)
5. [Quy tắc `type`](#5-quy-tắc-type)
6. [Phân quyền API](#6-phân-quyền-api)
7. [Danh sách endpoint](#7-danh-sách-endpoint)
8. [Chi tiết request/response](#8-chi-tiết-requestresponse)
9. [Seed data mặc định](#9-seed-data-mặc-định)
10. [Cách test](#10-cách-test)
11. [Tích hợp Frontend](#11-tích-hợp-frontend)

---

## 1. Tổng quan

Section Hero gồm **4 nhóm dữ liệu**:

```
HERO SECTION (type = 1)
├── 0. Cấu hình Section   → greeting, name, description (singleton)
├── 1. Avatar             → imageUrl, alt, fallbackInitials (singleton)
├── 2. Typing effect      → danh sách dòng typing (collection)
├── 3. Social badges      → icon + link (collection)
└── 4. Nút hành động      → Contact Me + Download CV (singleton)
```

**Public aggregate** (`GET /api/public/hero?type=1`) trả 1 response gộp tất cả — FE Home chỉ cần 1 request.

---

## 2. Các bước triển khai

### Bước 1 — Thiết kế JPA Entity (Code-first)

Tạo 5 entity → Hibernate tự tạo bảng (`ddl-auto: update`):

| Entity | Bảng | Loại |
|--------|------|------|
| `HeroSectionConfig` | `hero_section_configs` | Singleton (unique `section_type`) |
| `HeroAvatar` | `hero_avatars` | Singleton |
| `HeroButtons` | `hero_buttons` | Singleton |
| `HeroTypingLine` | `hero_typing_lines` | Collection |
| `HeroSocialLink` | `hero_social_links` | Collection |

### Bước 2 — Repository + DTO + Mapper

- Repository cho từng entity, filter theo `section_type`
- `HeroDto` — request/response records khớp FE model
- `HeroMapper` — map Entity ↔ DTO, field JSON `type` map từ `sectionType`

### Bước 3 — Service layer

- `HeroService` — CRUD + upsert singleton + public aggregate
- `HeroTypeValidator` — validate `type = 1` trên mọi request

### Bước 4 — Controllers

- `HeroAdminController` — `/api/admin/hero/**` (JWT ADMIN)
- `HeroPublicController` — `/api/public/hero` (public)

### Bước 5 — Seed data

- `HeroDataSeeder` — tự insert dữ liệu mock (giống FE) lần đầu chạy app

### Bước 6 — Index DB

- Bổ sung index trong `src/main/resources/db/schema-dev.sql`

---

## 3. Cấu trúc file & vai trò

```
src/main/java/com/portfolio/module/hero/
├── HeroConstants.java           ← Hằng SECTION_TYPE = 1
├── HeroTypeValidator.java       ← Validate type query/body
├── HeroService.java             ← Logic nghiệp vụ
├── HeroAdminController.java     ← REST admin (JWT)
├── HeroPublicController.java    ← REST public (Home)
├── HeroDataSeeder.java          ← Seed dữ liệu mặc định
├── domain/
│   ├── HeroSectionConfig.java
│   ├── HeroAvatar.java
│   ├── HeroButtons.java
│   ├── HeroTypingLine.java
│   ├── HeroSocialLink.java
│   ├── HeroButtonVariant.java   ← Enum: primary, outline, glow...
│   ├── HeroButtonBorderBeam.java← Enum: none, cw, ccw, contour...
│   └── *Repository.java         ← 5 repository interfaces
└── dto/
    ├── HeroDto.java             ← Request/Response records
    └── HeroMapper.java          ← Entity ↔ DTO

src/main/resources/db/schema-dev.sql  ← Index hero_*
doc/hero.md                           ← Tài liệu này
```

| File | Vai trò |
|------|---------|
| `HeroAdminController` | Expose CRUD admin cho FE `/admin/hero-section` |
| `HeroPublicController` | 1 endpoint aggregate cho `HeroComponent` Home |
| `HeroService` | Upsert singleton, CRUD collection, lọc public |
| `HeroTypeValidator` | Từ chối request nếu `type ≠ 1` |
| `HeroDataSeeder` | Tạo data mẫu khi DB trống |
| `HeroMapper` | `id` UUID → string cho FE |

---

## 4. Database (Code-first)

### `hero_section_configs` (singleton)

| Column | Type | Mô tả |
|--------|------|-------|
| `id` | UUID PK | |
| `section_type` | INT UNIQUE | Luôn `1` cho Hero |
| `greeting` | VARCHAR | Lời chào |
| `name_text` | VARCHAR | Tên (phần thường) |
| `name_accent` | VARCHAR | Tên accent |
| `description` | TEXT | Mô tả |
| `typing_prefix` | VARCHAR | Prefix typing, vd `\| ` |
| + audit columns | | `created_at`, `updated_at`, `deleted`... |

### `hero_avatars` (singleton)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT UNIQUE | `1` |
| `image_url` | VARCHAR | URL ảnh |
| `alt` | VARCHAR | Alt text |
| `fallback_initials` | VARCHAR(4) | Initials fallback |
| `is_active` | BOOLEAN | Hiển thị avatar |

### `hero_buttons` (singleton)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT UNIQUE | `1` |
| `contact_label` | VARCHAR | Nhãn nút Contact |
| `contact_scroll_target` | VARCHAR | Section id scroll (không có `#`) |
| `contact_variant` | VARCHAR | Enum button variant |
| `contact_border_beam` | VARCHAR | Enum border beam |
| `contact_enabled` | BOOLEAN | Hiển thị nút Contact |
| `cv_label` | VARCHAR | Nhãn nút CV |
| `cv_url` | VARCHAR | URL file CV |
| `cv_variant` | VARCHAR | Enum |
| `cv_border_beam` | VARCHAR | Enum |
| `cv_enabled` | BOOLEAN | Hiển thị nút CV |

### `hero_typing_lines` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `text` | VARCHAR | Nội dung typing |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

### `hero_social_links` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `name` | VARCHAR | Tên (GitHub, LinkedIn...) |
| `icon` | VARCHAR | URL icon |
| `url` | VARCHAR | Link |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

---

## 5. Quy tắc `type`

| HTTP Method | Cách truyền | Ví dụ |
|-------------|-------------|-------|
| GET | Query `?type=1` | `GET /api/public/hero?type=1` |
| POST / PUT / PATCH | Body `"type": 1` | `PUT /api/admin/hero/section` |
| Response | Field `type` | `{ "type": 1, ... }` |
| DELETE | Query `?type=1` | `DELETE /api/admin/hero/typing/{id}?type=1` |

Backend **từ chối** nếu `type ≠ 1` → HTTP 400.

---

## 6. Phân quyền API

Cấu hình trong `SecurityConfig.java`:

| Endpoint | Auth | Role |
|----------|------|------|
| `GET /api/public/hero?type=1` | ❌ Public | — |
| `GET /api/admin/hero/**` | ✅ JWT | ADMIN |
| `PUT /api/admin/hero/**` | ✅ JWT | ADMIN |
| `POST /api/admin/hero/**` | ✅ JWT | ADMIN |
| `PATCH /api/admin/hero/**` | ✅ JWT | ADMIN |
| `DELETE /api/admin/hero/**` | ✅ JWT | ADMIN |

Thiếu token → **401**. Token hợp lệ nhưng không phải ADMIN → **403**.

---

## 7. Danh sách endpoint

### Public

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/public/hero?type=1` | Aggregate public (typing/social chỉ `isActive=true`) |

### Admin — Singleton

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/hero/section?type=1` | Đọc config section |
| PUT | `/api/admin/hero/section` | Cập nhật config section |
| GET | `/api/admin/hero/avatar?type=1` | Đọc avatar |
| PUT | `/api/admin/hero/avatar` | Cập nhật avatar |
| GET | `/api/admin/hero/buttons?type=1` | Đọc nút hành động |
| PUT | `/api/admin/hero/buttons` | Cập nhật nút hành động |

### Admin — Typing lines

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/hero/typing?type=1` | Danh sách (admin thấy cả inactive) |
| POST | `/api/admin/hero/typing` | Tạo mới |
| PUT | `/api/admin/hero/typing/{id}` | Cập nhật |
| DELETE | `/api/admin/hero/typing/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/hero/typing/{id}/status` | Bật/tắt `isActive` |

### Admin — Social links

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/hero/social?type=1` | Danh sách |
| POST | `/api/admin/hero/social` | Tạo mới |
| PUT | `/api/admin/hero/social/{id}` | Cập nhật |
| DELETE | `/api/admin/hero/social/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/hero/social/{id}/status` | Bật/tắt `isActive` |

---

## 8. Chi tiết request/response

### Public aggregate — `GET /api/public/hero?type=1`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "greeting": "Xin chào, tôi là",
      "nameText": "HOANG SY ",
      "nameAccent": "YEN",
      "description": "...",
      "typingPrefix": "| "
    },
    "avatar": {
      "type": 1,
      "imageUrl": "/assets/images/avatar.jpg",
      "alt": "Hoang Sy Yen",
      "fallbackInitials": "YHS",
      "isActive": true
    },
    "buttons": {
      "type": 1,
      "contactLabel": "Contact Me",
      "contactScrollTarget": "contact",
      "contactVariant": "outline",
      "contactBorderBeam": "cw",
      "contactEnabled": true,
      "cvLabel": "Download CV",
      "cvUrl": "/assets/cv/hoang-sy-yen-cv.pdf",
      "cvVariant": "glow",
      "cvBorderBeam": "contour",
      "cvEnabled": true
    },
    "typingLines": [
      { "id": "uuid", "type": 1, "text": "Software Engineer", "sortOrder": 1, "isActive": true }
    ],
    "socialLinks": [
      { "id": "uuid", "type": 1, "name": "GitHub", "icon": "...", "url": "...", "sortOrder": 1, "isActive": true }
    ]
  }
}
```

> Public: `typingLines` và `socialLinks` **chỉ trả item `isActive = true`**, sort theo `sortOrder`.

### PUT section — `PUT /api/admin/hero/section`

```json
{
  "type": 1,
  "greeting": "Xin chào, tôi là",
  "nameText": "HOANG SY ",
  "nameAccent": "YEN",
  "description": "...",
  "typingPrefix": "| "
}
```

### POST typing — `POST /api/admin/hero/typing`

```json
{
  "type": 1,
  "text": "Software Engineer",
  "sortOrder": 1
}
```

Mặc định `isActive = true` khi tạo mới.

### PATCH status — `PATCH /api/admin/hero/typing/{id}/status`

```json
{
  "type": 1,
  "isActive": false
}
```

### Enum button

**Variant:** `primary`, `secondary`, `outline`, `ghost`, `link`, `glow`

**Border beam:** `none`, `cw`, `ccw`, `contour`, `pulse`, `diagonal`

---

## 9. Seed data mặc định

`HeroDataSeeder` chạy khi app khởi động — nếu chưa có data Hero:

- 1 section config (greeting, name, description...)
- 1 avatar
- 1 buttons config
- 5 typing lines
- 4 social links (GitHub, Facebook, Instagram, LinkedIn)

Dữ liệu khớp mock FE trong `hero-section.model.ts`.

---

## 10. Cách test

### Public (không token)

```bash
curl "http://localhost:8080/api/public/hero?type=1"
```

### Admin (cần token)

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@yenhs.dev","password":"Admin@123456"}' \
  | jq -r '.data.accessToken')

# 2. GET section
curl "http://localhost:8080/api/admin/hero/section?type=1" \
  -H "Authorization: Bearer $TOKEN"

# 3. PUT section
curl -X PUT http://localhost:8080/api/admin/hero/section \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"type":1,"greeting":"Xin chào","nameText":"HOANG SY ","nameAccent":"YEN","description":"Test","typingPrefix":"| "}'
```

Swagger: `http://localhost:8080/swagger-ui.html` → **Hero Admin** / **Hero Public**

---

## 11. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `HERO_SECTION_PUBLIC` | `GET /api/public/hero?type=1` |
| `HERO_SECTION_CONFIG` | `GET/PUT /api/admin/hero/section` |
| `HERO_SECTION_AVATAR` | `GET/PUT /api/admin/hero/avatar` |
| `HERO_SECTION_BUTTONS` | `GET/PUT /api/admin/hero/buttons` |
| `HERO_SECTION_TYPING` | CRUD `/api/admin/hero/typing` |
| `HERO_SECTION_SOCIAL` | CRUD `/api/admin/hero/social` |

FE files:
```
portfolio-fe/src/app/features/admin/models/hero-section.model.ts
portfolio-fe/src/app/features/admin/store/hero-section.store.ts
portfolio-fe/doc/hero.md
```

**Wire FE:** Thay `localStorage` mock trong `HeroSectionStore` bằng `HttpClient` gọi các endpoint trên.

---

## Checklist Backend Hero

- [x] `GET /api/public/hero?type=1` — aggregate public
- [x] Singleton GET/PUT: section, avatar, buttons
- [x] CRUD typing + PATCH status
- [x] CRUD social + PATCH status
- [x] Response luôn có field `type`
- [x] Validate `type = 1`
- [x] Seed data mặc định
- [x] Phân quyền JWT ADMIN cho `/api/admin/hero/**`

---

*Cập nhật: 2026-07-03 — Phase Hero API hoàn thành*
