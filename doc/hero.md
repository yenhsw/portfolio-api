# HERO — Tài liệu Backend API

Tài liệu module **Hero Section** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/hero.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.hero` |
| Anchor Home | `#home` |
| Section type mặc định | **`1`** (`HeroConstants.SECTION_TYPE`) |
| Base admin | `/api/admin/hero/*` |
| Base public | `/api/public/hero?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |
| Tổng endpoints | **17** (1 public + 16 admin) |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Quy ước chung](#2-quy-ước-chung)
3. [Shared DTO types](#3-shared-dto-types)
4. [Chi tiết từng API — Public](#4-chi-tiết-từng-api--public)
5. [Chi tiết từng API — Admin Section/Avatar/Buttons](#5-chi-tiết-từng-api--admin-sectionavatarbuttons)
6. [Chi tiết từng API — Admin Typing Lines](#6-chi-tiết-từng-api--admin-typing-lines)
7. [Chi tiết từng API — Admin Social Links](#7-chi-tiết-từng-api--admin-social-links)
8. [Enum button](#8-enum-button)
9. [Seed data](#9-seed-data)
10. [Cách test](#10-cách-test)
11. [Tích hợp Frontend](#11-tích-hợp-frontend)
12. [Mã lỗi chung](#12-mã-lỗi-chung)
13. [Phụ lục — Tất cả response mẫu](#13-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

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

## 2. Quy ước chung

### Response envelope — `ApiResponse<T>`

| Field | Type | Mô tả |
|-------|------|-------|
| `success` | `boolean` | `true` khi thành công |
| `message` | `string` | `"Success"` mặc định; delete dùng tiếng Việt |
| `data` | `T` | Payload |
| `timestamp` | `string` | ISO-8601 |
| `error` | `string` \| `null` | Tên enum khi lỗi — xem [`auth.md` §2](auth.md#2-response-envelope-chung) |

> **Response mẫu đầy đủ:** [Phụ lục §13](#13-phụ-lục--tất-cả-response-mẫu).

### Quy tắc `type`

| Context | Cách truyền | Validation |
|---------|-------------|------------|
| GET | Query `?type=` | Bắt buộc, integer ≥ 1 |
| POST/PUT/PATCH body | `"type": N` | `@NotNull`, integer ≥ 1 |
| DELETE | Query `?type=` | Bắt buộc, integer ≥ 1 |
| Response | Field `type` | Luôn có trong mọi DTO |

> Validator (`SectionTypeValidator`) chấp nhận **mọi số nguyên dương** (`>= 1`). Giá trị mặc định của portfolio là `type = 1`.

### HTTP status

| Operation | Status |
|-----------|--------|
| GET, PUT, PATCH, DELETE | `200` |
| POST (create) | `201` |
| Validation lỗi | `422` |
| `type` thiếu/sai | `400` |
| Không tìm thấy | `404` |

### Hành vi chung

| Concern | Hành vi |
|---------|---------|
| Singleton GET | `404` nếu chưa có data cho `type` |
| Singleton PUT | Upsert — tạo mới nếu chưa có |
| Admin list | Trả cả inactive, loại soft-deleted |
| Public aggregate | `typingLines`/`socialLinks` chỉ `isActive=true` |
| Create typing/social | `isActive` mặc định `true` |
| Delete | Soft delete, cần khớp `id` + `type` |

---

## 3. Shared DTO types

### `SectionConfigResponse` / `SectionConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `greeting` | `string` | ✅ | `@NotBlank` | Lời chào, vd `"Xin chào, tôi là"` |
| `nameText` | `string` | ✅ | `@NotBlank` | Phần tên thường, vd `"HOANG SY "` |
| `nameAccent` | `string` | ✅ | `@NotBlank` | Phần tên accent, vd `"YEN"` |
| `description` | `string` | ✅ | `@NotBlank` | Mô tả ngắn / bio |
| `typingPrefix` | `string` \| `null` | ❌ | — | Prefix hiệu ứng typing, vd `"\| "` |

### `AvatarResponse` / `AvatarRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `imageUrl` | `string` | ✅ | `@NotBlank` | URL ảnh avatar |
| `alt` | `string` | ✅ | `@NotBlank` | Alt text cho ảnh |
| `fallbackInitials` | `string` | ✅ | `@NotBlank`, `@Size(max=4)` | Chữ cái fallback khi ảnh lỗi, vd `"YHS"` |
| `isActive` | `boolean` / `Boolean` | ✅ | `@NotNull` | Có hiển thị avatar không |

### `ButtonsResponse` / `ButtonsRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `contactLabel` | `string` | ✅ | `@NotBlank` | Nhãn nút Contact, vd `"Contact Me"` |
| `contactScrollTarget` | `string` | ✅ | `@NotBlank` | ID section scroll tới (không có `#`), vd `"contact"` |
| `contactVariant` | `HeroButtonVariant` | ✅ | `@NotNull` | Kiểu nút Contact |
| `contactBorderBeam` | `HeroButtonBorderBeam` | ✅ | `@NotNull` | Hiệu ứng viền Contact |
| `contactEnabled` | `boolean` / `Boolean` | ✅ | `@NotNull` | Hiển thị nút Contact |
| `cvLabel` | `string` | ✅ | `@NotBlank` | Nhãn nút CV, vd `"Download CV"` |
| `cvUrl` | `string` | ✅ | `@NotBlank` | URL file CV |
| `cvVariant` | `HeroButtonVariant` | ✅ | `@NotNull` | Kiểu nút CV |
| `cvBorderBeam` | `HeroButtonBorderBeam` | ✅ | `@NotNull` | Hiệu ứng viền CV |
| `cvEnabled` | `boolean` / `Boolean` | ✅ | `@NotNull` | Hiển thị nút CV |

### `TypingLineResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID dòng typing |
| `type` | `int` | Mã section |
| `text` | `string` | Nội dung dòng typing |
| `sortOrder` | `int` | Thứ tự hiển thị |
| `isActive` | `boolean` | Trạng thái active |

### `TypingLineCreateRequest`

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `type` | `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `text` | `string` | ✅ | `@NotBlank` | Nội dung dòng |
| `sortOrder` | `Integer` | ✅ | `@NotNull` | Thứ tự |

> Tạo mới: `isActive` mặc định `true`.

### `TypingLineUpdateRequest`

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `type` | `Integer` | ✅ | `@NotNull`, ≥ 1 | Phải khớp entity |
| `text` | `string` | ✅ | `@NotBlank` | Nội dung dòng |
| `sortOrder` | `Integer` | ✅ | `@NotNull` | Thứ tự |
| `isActive` | `Boolean` | ✅ | `@NotNull` | Trạng thái |

### `SocialLinkResponse` / Create / Update

**Response:**

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID social link |
| `type` | `int` | Mã section |
| `name` | `string` | Tên hiển thị, vd `"GitHub"` |
| `icon` | `string` | URL icon |
| `url` | `string` | Link đích |
| `sortOrder` | `int` | Thứ tự |
| `isActive` | `boolean` | Trạng thái |

**CreateRequest:**

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `name` | ✅ | `@NotBlank` | Tên |
| `icon` | ✅ | `@NotBlank` | URL icon |
| `url` | ✅ | `@NotBlank` | Link |
| `sortOrder` | ✅ | `@NotNull` | Thứ tự |

**UpdateRequest:** giống Create + thêm `isActive` (`@NotNull`).

### `StatusRequest` (PATCH status)

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `type` | `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `isActive` | `Boolean` | ✅ | `@NotNull` | Trạng thái mới |

### `PublicAggregateResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `type` | `int` | Mã section |
| `section` | `SectionConfigResponse` | Cấu hình section |
| `avatar` | `AvatarResponse` | Avatar |
| `buttons` | `ButtonsResponse` | Nút hành động |
| `typingLines` | `TypingLineResponse[]` | Chỉ active, sort `sortOrder` ASC |
| `socialLinks` | `SocialLinkResponse[]` | Chỉ active, sort `sortOrder` ASC |

---

## 4. Chi tiết từng API — Public

### `GET /api/public/hero`

| | |
|---|---|
| **Auth** | Không cần |
| **Mô tả** | Aggregate toàn bộ Hero cho trang Home |

#### Query params

| Param | Type | Bắt buộc | Mô tả |
|-------|------|:--------:|-------|
| `type` | `Integer` | ✅ | Mã section, ≥ 1 |

#### Response `data` — `PublicAggregateResponse`

Xem [Shared DTO types](#3-shared-dto-types).

> **Response mẫu đầy đủ + mục đích từng field:** [Phụ lục §13.1](#131-get-apipublichero)

#### Lỗi

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` |
| `404` | `NOT_FOUND` | Không có section/avatar/buttons cho `type` |

---

## 5. Chi tiết từng API — Admin Section/Avatar/Buttons

> Tất cả admin endpoints yêu cầu `Authorization: Bearer {token}` + role `ADMIN`.

> **Response mẫu:** [§13.2–13.4](#132-section--avatar--buttons)

### `GET /api/admin/hero/section`

| Query | `type` (bắt buộc) |
| Response | `SectionConfigResponse` |
| Lỗi `404` | `"HeroSectionConfig with type [X] not found"` |

### `PUT /api/admin/hero/section`

| Body | `SectionConfigRequest` |
| Response | `SectionConfigResponse` (upsert) |

### `GET /api/admin/hero/avatar`

| Query | `type` (bắt buộc) |
| Response | `AvatarResponse` |
| Lỗi `404` | `"HeroAvatar with type [X] not found"` |

### `PUT /api/admin/hero/avatar`

| Body | `AvatarRequest` |
| Response | `AvatarResponse` (upsert) |

### `GET /api/admin/hero/buttons`

| Query | `type` (bắt buộc) |
| Response | `ButtonsResponse` |
| Lỗi `404` | `"HeroButtons with type [X] not found"` |

### `PUT /api/admin/hero/buttons`

| Body | `ButtonsRequest` |
| Response | `ButtonsResponse` (upsert) |

---

## 6. Chi tiết từng API — Admin Typing Lines

> **Response mẫu:** [§13.5](#135-typing-lines)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `/typing?type=` | `TypingLineResponse[]` | `200` |
| `POST` | `/typing` | `TypingLineResponse` | `201` |
| `PUT` | `/typing/{id}` | `TypingLineResponse` | `200` |
| `DELETE` | `/typing/{id}?type=` | message | `200` |
| `PATCH` | `/typing/{id}/status` | `TypingLineResponse` | `200` |

Lỗi `404`: `"HeroTypingLine with id [uuid] not found"`. DELETE → `"Đã xóa typing line"`.

---

## 7. Chi tiết từng API — Admin Social Links

> **Response mẫu:** [§13.6](#136-social-links)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `/social?type=` | `SocialLinkResponse[]` | `200` |
| `POST` | `/social` | `SocialLinkResponse` | `201` |
| `PUT` | `/social/{id}` | `SocialLinkResponse` | `200` |
| `DELETE` | `/social/{id}?type=` | message | `200` |
| `PATCH` | `/social/{id}/status` | `SocialLinkResponse` | `200` |

Lỗi `404`: `"HeroSocialLink with id [uuid] not found"`. DELETE → `"Đã xóa social link"`.

---

## 8. Enum button

**`HeroButtonVariant`:** `primary`, `secondary`, `outline`, `ghost`, `link`, `glow`

**`HeroButtonBorderBeam`:** `none`, `cw`, `ccw`, `contour`, `pulse`, `diagonal`

---

## 9. Seed data

`HeroDataSeeder` — nếu DB trống: 1 section, 1 avatar, 1 buttons, 5 typing lines, 4 social links.

---

## 10. Cách test

```bash
# Public
curl "http://localhost:8080/api/public/hero?type=1"

# Admin
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@yenhs.dev","password":"Admin@123456"}' \
  | jq -r '.data.accessToken')

curl "http://localhost:8080/api/admin/hero/section?type=1" \
  -H "Authorization: Bearer $TOKEN"
```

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

---

## 12. Mã lỗi chung

| Enum `error` | HTTP | Khi nào |
|--------------|------|---------|
| `BAD_REQUEST` | 400 | Thiếu/sai `type`, JSON malformed |
| `NOT_FOUND` | 404 | Singleton/collection item không tồn tại |
| `VALIDATION_FAILED` | 422 | Body validation |
| `AUTH_UNAUTHORIZED` / `FORBIDDEN` | 401/403 | JWT / ADMIN |

---

## 13. Phụ lục — Tất cả response mẫu

> Mọi response bọc trong `ApiResponse<T>`. Dữ liệu mẫu từ `HeroDataSeeder` (`type=1`).

### 13.1 `GET /api/public/hero`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "greeting": "Xin chào, tôi là",
      "nameText": "HOANG SY ",
      "nameAccent": "YEN",
      "description": "Chuyên gia phát triển Full Stack với 3+ năm kinh nghiệm. Đam mê xây dựng các ứng dụng web hiện đại, có khả năng mở rộng và dễ bảo trì. Thành thạo Angular, Spring Boot và PostgreSQL.",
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
      { "id": "t1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "text": "Software Engineer", "sortOrder": 1, "isActive": true },
      { "id": "t2b3c4d5-e6f7-8901-bcde-f12345678901", "type": 1, "text": "Full Stack Developer", "sortOrder": 2, "isActive": true }
    ],
    "socialLinks": [
      { "id": "s1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "name": "GitHub", "icon": "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/github/github-original.svg", "url": "https://github.com", "sortOrder": 1, "isActive": true }
    ]
  },
  "timestamp": "2026-07-16T04:00:00Z"
}
```

#### `400` / `404`

```json
{
  "success": false,
  "message": "HeroSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:00:01Z"
}
```

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data.type` | Xác định section đang load; FE map đúng component Hero |
| `data.section.greeting` | Dòng chữ nhỏ phía trên tên trên Home |
| `data.section.nameText` | Phần tên render font thường |
| `data.section.nameAccent` | Phần tên highlight/màu accent |
| `data.section.description` | Đoạn mô tả ngắn dưới tên |
| `data.section.typingPrefix` | Ký tự hiển thị trước mỗi dòng typing effect |
| `data.avatar.imageUrl` | `src` của thẻ `<img>` avatar |
| `data.avatar.alt` | Thuộc tính `alt` cho accessibility/SEO |
| `data.avatar.fallbackInitials` | Hiển thị chữ cái khi ảnh lỗi hoặc đang load |
| `data.avatar.isActive` | Public chỉ trả active; FE ẩn avatar nếu `false` |
| `data.buttons.contactLabel` | Text nút scroll tới contact |
| `data.buttons.contactScrollTarget` | `id` DOM section để `scrollIntoView` (không có `#`) |
| `data.buttons.contactVariant` | Class/style nút Contact (outline, glow...) |
| `data.buttons.contactBorderBeam` | Animation viền nút Contact |
| `data.buttons.contactEnabled` | Ẩn/hiện nút Contact |
| `data.buttons.cvLabel` | Text nút tải CV |
| `data.buttons.cvUrl` | Link download/mở file CV |
| `data.buttons.cvVariant` / `cvBorderBeam` / `cvEnabled` | Tương tự contact cho nút CV |
| `data.typingLines[].text` | Mảng string luân phiên trong typing animation |
| `data.typingLines[].sortOrder` | Thứ tự xoay vòng typing |
| `data.socialLinks[].name` | Tooltip/aria-label icon social |
| `data.socialLinks[].icon` | URL icon hiển thị |
| `data.socialLinks[].url` | `href` khi click icon |

---

### 13.2 Section / Avatar / Buttons

#### `GET/PUT /api/admin/hero/section` — `SectionConfigResponse`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "greeting": "Xin chào, tôi là",
    "nameText": "HOANG SY ",
    "nameAccent": "YEN",
      "description": "Chuyên gia phát triển Full Stack với 3+ năm kinh nghiệm. Đam mê xây dựng các ứng dụng web hiện đại, có khả năng mở rộng và dễ bảo trì. Thành thạo Angular, Spring Boot và PostgreSQL.",
      "typingPrefix": "| "
  },
  "timestamp": "2026-07-16T04:05:00Z"
}
```

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data.type` | Khóa section; form admin bind `type` khi save |
| `data.greeting` | Bind input "Lời chào" trên form admin |
| `data.nameText` | Bind input phần tên thường |
| `data.nameAccent` | Bind input phần tên accent |
| `data.description` | Bind textarea mô tả |
| `data.typingPrefix` | Bind input prefix typing; preview trên admin |

`PUT` trả cùng shape — FE dùng response để cập nhật store sau save.

---

### 13.3 Avatar — `GET/PUT /api/admin/hero/avatar`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "imageUrl": "/assets/images/avatar.jpg",
    "alt": "Hoang Sy Yen",
    "fallbackInitials": "YHS",
    "isActive": true
  },
  "timestamp": "2026-07-13T10:00:00Z"
}
```

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data.imageUrl` | Preview ảnh trên form admin; URL public Home |
| `data.alt` | Bind field alt text |
| `data.fallbackInitials` | Bind field initials fallback |
| `data.isActive` | Toggle hiển thị avatar trên public |

---

### 13.4 Buttons — `GET/PUT /api/admin/hero/buttons`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "contactLabel": "Contact Me",
    "contactScrollTarget": "contact",
    "contactVariant": "outline",
    "contactBorderBeam": "cw",
    "contactEnabled": true,
    "cvLabel": "Download CV",
    "cvUrl": "/assets/cv/cv.pdf",
    "cvVariant": "glow",
    "cvBorderBeam": "contour",
    "cvEnabled": true
  },
  "timestamp": "2026-07-13T10:00:00Z"
}
```

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data.contactLabel` | Bind nhãn nút Contact trên form admin |
| `data.contactScrollTarget` | Bind target scroll (section id) |
| `data.contactVariant` | Dropdown chọn style nút Contact |
| `data.contactBorderBeam` | Dropdown chọn animation viền Contact |
| `data.contactEnabled` | Checkbox bật/tắt nút Contact |
| `data.cvLabel` | Bind nhãn nút CV |
| `data.cvUrl` | Bind URL file CV (upload hoặc path) |
| `data.cvVariant` / `cvBorderBeam` / `cvEnabled` | Cấu hình tương tự cho nút CV |

---

### 13.5 Typing Lines

#### `GET /api/admin/hero/typing` — `TypingLineResponse[]`

```json
{
  "success": true,
  "data": [
    { "id": "uuid-1", "type": 1, "text": "Software Engineer", "sortOrder": 1, "isActive": true },
    { "id": "uuid-2", "type": 1, "text": "Angular Developer", "sortOrder": 2, "isActive": false }
  ],
  "timestamp": "2026-07-13T10:00:00Z"
}
```

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data[].id` | Khóa row trong bảng admin; dùng cho PUT/DELETE/PATCH |
| `data[].text` | Nội dung dòng typing — hiển thị cột "Text" |
| `data[].sortOrder` | Sắp xếp thứ tự trong bảng admin |
| `data[].isActive` | Badge trạng thái; admin thấy cả inactive (khác public) |

### `POST /api/admin/hero/typing` — `201` | `PUT` — `TypingLineResponse`

Trả 1 object `TypingLineResponse` — FE thêm/cập nhật item trong list store.

### `DELETE /api/admin/hero/typing/{id}` — `200`

```json
{ "success": true, "message": "Đã xóa typing line", "timestamp": "2026-07-16T04:10:00Z" }
```

#### Lỗi `404`

```json
{
  "success": false,
  "message": "HeroTypingLine with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:10:01Z"
}
```

### 13.6 Social Links

#### `GET /api/admin/hero/social` — `SocialLinkResponse[]`

```json
{
  "success": true,
  "data": [
    { "id": "uuid-1", "type": 1, "name": "GitHub", "icon": "https://...", "url": "https://github.com/...", "sortOrder": 1, "isActive": true }
  ],
  "timestamp": "2026-07-13T10:00:00Z"
}
```

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data[].id` | Khóa CRUD trên bảng admin |
| `data[].name` | Tên hiển thị trong bảng (GitHub, LinkedIn...) |
| `data[].icon` | Preview icon; bind input URL icon |
| `data[].url` | Link đích; validate trước khi publish |
| `data[].sortOrder` | Thứ tự icon trên Home |
| `data[].isActive` | Toggle hiển thị trên public |

`POST` → `201`, `PUT`/`PATCH` → `SocialLinkResponse` đơn.

#### `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa social link", "timestamp": "2026-07-16T04:15:00Z" }
```

#### Lỗi `404`

```json
{
  "success": false,
  "message": "HeroSocialLink with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:15:01Z"
}
```

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error)*
