# CONTACT — Tài liệu Backend API

Tài liệu module **Contact Section** + **Form Submit** + **Messages Inbox** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/contact.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module section | `com.portfolio.module.contact` |
| Module messages | `com.portfolio.module.message` |
| Anchor Home | `#contact` |
| Section type mặc định | **`1`** |
| Admin section | `/api/admin/contact/*` |
| Public section | `/api/public/contact?type=1` |
| Form submit | `POST /api/contact` (public) |
| Admin inbox | `/api/messages/*` (JWT ADMIN) |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Quy ước chung](#2-quy-ước-chung)
3. [Shared DTO types — Contact Section](#3-shared-dto-types--contact-section)
4. [Chi tiết từng API — Public Contact](#4-chi-tiết-từng-api--public-contact)
5. [Chi tiết từng API — Admin Section/Info/Social](#5-chi-tiết-từng-api--admin-sectioninfosocial)
6. [Chi tiết từng API — Admin Map/CTA/Form](#6-chi-tiết-từng-api--admin-mapctaform)
7. [Chi tiết từng API — Admin Mail Config](#7-chi-tiết-từng-api--admin-mail-config)
8. [Chi tiết từng API — Form Submit](#8-chi-tiết-từng-api--form-submit)
9. [Chi tiết từng API — Messages Inbox](#9-chi-tiết-từng-api--messages-inbox)
10. [Cấu hình Email](#10-cấu-hình-email)
11. [Seed data](#11-seed-data)
12. [Cách test](#12-cách-test)
13. [Tích hợp Frontend](#13-tích-hợp-frontend)
14. [Mã lỗi chung](#14-mã-lỗi-chung)
15. [Phụ lục — Tất cả response mẫu](#15-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

```
CONTACT SECTION (type = 1)
├── 0. Cấu hình Section       → singleton
├── 1. Thông tin liên hệ      → collection (icon SVG)
├── 2. Social links           → collection
├── 3. Map                    → singleton
├── 4. CTA                    → singleton
├── 5. Form settings          → singleton
├── 6. Mail send config       → singleton SMTP (không theo type)
└── 7. Mail receive config    → theo type

FORM SUBMIT → contact_messages → email notification → Admin /admin/messages
```

---

## 2. Quy ước chung

| Rule | Mô tả |
|------|-------|
| `type` | Section APIs: query/body bắt buộc, integer ≥ 1 |
| Mail send | **Không có** `type` — dùng chung toàn hệ thống |
| Mail receive | Theo `type` |
| Public contact | Info/social chỉ active; không trả `isActive` |
| Form submit | Rate limit **5 requests / IP / hour** |

### Response envelope

Mọi endpoint trả về `ApiResponse<T>` — xem [`doc/auth.md` §2](auth.md#2-response-envelope-chung).

> **Response mẫu đầy đủ:** [Phụ lục §15](#15-phụ-lục--tất-cả-response-mẫu).

---

## 3. Shared DTO types — Contact Section

### `SectionConfigResponse` / `SectionConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `sectionTag` | `string` | ✅ | `@NotBlank`, `@Size(max=100)` | Tag section |
| `titleAccent` | `string` | ✅ | `@NotBlank`, `@Size(max=100)` | Accent tiêu đề |
| `titleText` | `string` | ✅ | `@NotBlank`, `@Size(max=100)` | Text tiêu đề |
| `subtitle` | `string` | ✅ | `@NotBlank`, `@Size(max=500)` | Mô tả |
| `infoTitle` | `string` | ✅ | `@NotBlank`, `@Size(max=100)` | Tiêu đề khối thông tin |
| `formTitle` | `string` | ✅ | `@NotBlank`, `@Size(max=100)` | Tiêu đề form |
| `socialTitle` | `string` | ✅ | `@NotBlank`, `@Size(max=100)` | Tiêu đề social |

### `InfoPublicResponse` / `InfoResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID item |
| `type` | `int` | ✅ | Mã section |
| `label` | `string` | ✅ | Nhãn, vd `"Email"` |
| `value` | `string` | ✅ | Giá trị hiển thị |
| `link` | `string` \| `null` | ✅ | Link clickable (mailto/tel), có thể null |
| `iconSvg` | `string` | ✅ | SVG icon markup |
| `sortOrder` | `int` | ✅ | Thứ tự |
| `isActive` | `boolean` | ❌ | Trạng thái (admin) |

### `InfoCreateRequest` / `InfoUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `label` | ✅ | `@NotBlank`, `@Size(max=100)` | Nhãn |
| `value` | ✅ | `@NotBlank`, `@Size(max=200)` | Giá trị |
| `link` | ❌ | — | Link tùy chọn |
| `iconSvg` | ✅ | `@NotBlank` | SVG icon |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `SocialPublicResponse` / `SocialResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID social |
| `type` | `int` | ✅ | Mã section |
| `name` | `string` | ✅ | Tên, vd `"GitHub"` |
| `url` | `string` | ✅ | URL |
| `color` | `string` | ✅ | Màu hex `#RRGGBB` |
| `iconSvg` | `string` | ✅ | SVG icon |
| `sortOrder` | `int` | ✅ | Thứ tự |
| `isActive` | `boolean` | ❌ | Trạng thái (admin) |

### `SocialCreateRequest` / `SocialUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `name` | ✅ | `@NotBlank`, `@Size(max=50)` | Tên |
| `url` | ✅ | `@NotBlank` | URL |
| `color` | ✅ | `@NotBlank`, regex `^#[0-9A-Fa-f]{6}$` | Màu hex |
| `iconSvg` | ✅ | `@NotBlank` | SVG icon |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `MapResponse` / `MapRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull` | Mã section |
| `icon` | `string` \| `null` | ❌ | — | Icon map |
| `text` | `string` | ✅ | `@NotBlank`, `@Size(max=200)` | Địa chỉ / text hiển thị |
| `googleMapUrl` | `string` \| `null` | ❌ | — | Link Google Maps |
| `isActive` | `boolean` / `Boolean` | ✅ | `@NotNull` | Hiển thị map |

### `CtaResponse` / `CtaRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull` | Mã section |
| `title` | `string` | ✅ | `@NotBlank` | Tiêu đề CTA |
| `description` | `string` | ✅ | `@NotBlank` | Mô tả |
| `primaryLabel` | `string` | ✅ | `@NotBlank` | Nhãn nút chính |
| `primaryLink` | `string` | ✅ | `@NotBlank` | Link nút chính |
| `secondaryLabel` | `string` | ✅ | `@NotBlank` | Nhãn nút phụ |
| `secondaryLink` | `string` | ✅ | `@NotBlank` | Link nút phụ |
| `isActive` | `boolean` / `Boolean` | ✅ | `@NotNull` | Hiển thị CTA |

### `FormPublicResponse` / `FormResponse` / `FormRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull` | Mã section |
| `enabled` | `boolean` / `Boolean` | ✅ | `@NotNull` | Bật/tắt form |
| `messageMaxLength` | `int` / `Integer` | ✅ | `@NotNull`, `@Min(100)`, `@Max(2000)` | Giới hạn ký tự message |
| `successMessage` | `string` | ✅ | `@NotBlank`, `@Size(max=300)` | Thông báo sau khi gửi thành công |

### `MailSendConfigResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `enabled` | `boolean` | Bật gửi email |
| `smtpHost` | `string` | Host SMTP, vd `"smtp.gmail.com"` |
| `smtpPort` | `int` | Port, vd `587` |
| `smtpUsername` | `string` | Username SMTP |
| `smtpPasswordConfigured` | `boolean` | `true` nếu đã lưu password (không trả password) |
| `fromEmail` | `string` | Email gửi đi |
| `subjectPrefix` | `string` | Prefix subject, vd `"[Portfolio Contact]"` |
| `defaultEncoding` | `string` | Encoding, vd `"UTF-8"` |
| `smtpAuth` | `boolean` | Bật SMTP auth |
| `startTlsEnable` | `boolean` | Bật STARTTLS |

### `MailSendConfigRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `enabled` | ✅ | `@NotNull` | Bật gửi email |
| `smtpHost` | ✅ | `@NotBlank`, `@Size(max=255)` | Host SMTP |
| `smtpPort` | ✅ | `@NotNull`, `@Min(1)`, `@Max(65535)` | Port |
| `smtpUsername` | ✅ | `@NotBlank`, `@Email`, `@Size(max=255)` | Username |
| `smtpPassword` | ❌* | `@Size(max=255)` | *Bắt buộc khi tạo mới; update có thể bỏ trống để giữ cũ |
| `fromEmail` | ✅ | `@NotBlank`, `@Email`, `@Size(max=255)` | Email gửi |
| `subjectPrefix` | ✅ | `@NotBlank`, `@Size(max=100)` | Prefix subject |
| `defaultEncoding` | ✅ | `@NotBlank`, `@Size(max=20)` | Encoding |
| `smtpAuth` | ✅ | `@NotNull` | SMTP auth |
| `startTlsEnable` | ✅ | `@NotNull` | STARTTLS |

### `MailReceiveConfigResponse` / `MailReceiveConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `notificationEmail` | `string` | ✅ | `@NotBlank`, `@Email`, `@Size(max=255)` | Email nhận thông báo contact |

### `StatusRequest`

| Field | Bắt buộc | Mô tả |
|-------|:--------:|-------|
| `type` | ✅ | Mã section |
| `isActive` | ✅ | Trạng thái mới |

### `PublicAggregateResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `type` | `int` | Mã section |
| `section` | `SectionConfigResponse` | Cấu hình section |
| `contactInfo` | `InfoPublicResponse[]` | Chỉ active |
| `socialLinks` | `SocialPublicResponse[]` | Chỉ active |
| `map` | `MapResponse` | Cấu hình map |
| `cta` | `CtaResponse` | Call-to-action |
| `form` | `FormPublicResponse` | Cài đặt form |

---

## 4. Chi tiết từng API — Public Contact

> **Response mẫu:** [§15.1](#151-get-apipubliccontact)

### `GET /api/public/contact`

| | |
|---|---|
| **Auth** | Không cần |
| **Query** | `type` (bắt buộc) |
| **Response** | `PublicAggregateResponse` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` |
| `404` | `NOT_FOUND` | Section/map/cta/form chưa config |

---

## 5. Chi tiết từng API — Admin Section/Info/Social

> Admin: JWT + role `ADMIN`. **Response mẫu:** [§15.2–15.4](#152-section--info--social)

### Section

| Method | Path | Response |
|--------|------|----------|
| `GET` | `/api/admin/contact/section?type=` | `SectionConfigResponse` |
| `PUT` | `/api/admin/contact/section` | `SectionConfigResponse` (upsert) |

### Info — `/api/admin/contact/info`

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=` | `InfoResponse[]` | `200` |
| `POST` | `/` | `InfoResponse` | `201` |
| `PUT` | `/{id}` | `InfoResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `InfoResponse` | `200` |

DELETE → `"Đã xóa thông tin liên hệ"`. 404 → `ContactInfoItem with id [uuid] not found`.

### Social — `/api/admin/contact/social`

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=` | `SocialResponse[]` | `200` |
| `POST` | `/` | `SocialResponse` | `201` |
| `PUT` | `/{id}` | `SocialResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `SocialResponse` | `200` |

DELETE → `"Đã xóa liên kết mạng xã hội"`.

---

## 6. Chi tiết từng API — Admin Map/CTA/Form

> **Response mẫu:** [§15.5](#155-map--cta--form)

| Method | Path | Response |
|--------|------|----------|
| `GET/PUT` | `/api/admin/contact/map` | `MapResponse` (upsert PUT) |
| `GET/PUT` | `/api/admin/contact/cta` | `CtaResponse` |
| `GET/PUT` | `/api/admin/contact/form` | `FormResponse` |

404: `ContactMapConfig`, `ContactCtaConfig`, `ContactFormSettings` with type [X] not found.

---

## 7. Chi tiết từng API — Admin Mail Config

> **Response mẫu:** [§15.6](#156-mail-config)

| Method | Path | Response |
|--------|------|----------|
| `GET/PUT` | `/api/admin/contact/mail/send` | `MailSendConfigResponse` (không có `type`) |
| `GET/PUT` | `/api/admin/contact/mail/receive?type=` | `MailReceiveConfigResponse` |

PUT mail send lần đầu: `smtpPassword` bắt buộc → 422 nếu thiếu.

---

## 8. Chi tiết từng API — Form Submit

> **Response mẫu:** [§15.7](#157-post-apicontact)

### `POST /api/contact` → `201 Created`

| | |
|---|---|
| **Auth** | Không cần |
| **Rate limit** | 5 requests / 3600s / IP |

#### Request body — `SubmitRequest`

| Field | Type | Bắt buộc | Validation | Mô tả |
|-------|------|:--------:|------------|-------|
| `type` | `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section contact form |
| `fullName` | `string` | ✅ | `@NotBlank`, `@Size(2..100)` | Họ tên người gửi |
| `email` | `string` | ✅ | `@NotBlank`, `@Email` | Email người gửi |
| `phone` | `string` | ❌ | `@Size(max=20)` | Số điện thoại |
| `subject` | `string` | ✅ | `@NotBlank`, `@Size(max=150)` | Tiêu đề |
| `message` | `string` | ✅ | `@NotBlank`, `@Size(10..2000)` | Nội dung. Còn bị check thêm với `messageMaxLength` trong form config |

**Ví dụ:**
```json
{
  "type": 1,
  "fullName": "John Doe",
  "email": "john@example.com",
  "phone": "+84 123 456 789",
  "subject": "Project Inquiry",
  "message": "Tell me about your project..."
}
```

#### Response `data` — `SubmitResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID tin nhắn đã lưu |
| `createdAt` | `string` (ISO-8601) | Thời điểm tạo |

#### Luồng xử lý

1. Rate limit theo IP
2. Kiểm tra form `enabled = true` cho `type`
3. Validate độ dài `message` theo `messageMaxLength`
4. Lưu DB: `status=new`, `folder=inbox`, `priority=medium`, `isRead=false`, `isStarred=false`
5. Gửi email notification (lỗi email **không** fail request)
6. Trả `201`

#### Lỗi

| HTTP | Code | Khi nào |
|------|------|---------|
| `422` | `VALIDATION_FAILED` | Validation body hoặc message quá dài |
| `403`/`422` | `OPERATION_NOT_ALLOWED` | Form chưa config hoặc `enabled=false` |
| `429` | `RATE_LIMIT` | Quá 5 request/giờ/IP |

> `successMessage` hiển thị trên FE lấy từ `GET /api/public/contact` → `form.successMessage`, **không** trả trong response submit.

---

## 9. Chi tiết từng API — Messages Inbox

> **Response mẫu:** [§15.8](#158-messages-inbox)

> Tất cả yêu cầu `Authorization: Bearer {token}` + role `ADMIN`.

### `GET /api/messages`

#### Query params

| Param | Type | Bắt buộc | Mô tả |
|-------|------|:--------:|-------|
| `folder` | `string` | ❌ | Lọc theo folder (xem bảng dưới) |
| `type` | `Integer` | ❌ | Lọc thêm theo section type |

**Giá trị `folder`:**

| `folder` | Hành vi |
|----------|---------|
| *(bỏ trống)* | Tất cả non-deleted |
| `inbox` | `folder = "inbox"` |
| `unread` | `isRead = false` AND `folder = "inbox"` |
| `starred` | `isStarred = true` |
| `archived` | `folder = "archived"` |
| `trash` | `folder = "trash"` |
| `spam` | `folder = "spam"` |

**Response:** `MessageResponse[]` — sort `createdAt` DESC.

### `GET /api/messages/{id}`

**Response:** `MessageResponse`

### `MessageResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID tin nhắn |
| `type` | `Integer` | Section type |
| `fullName` | `string` | Họ tên người gửi |
| `email` | `string` | Email người gửi |
| `phone` | `string` \| `null` | Số điện thoại |
| `subject` | `string` | Tiêu đề |
| `message` | `string` | Nội dung |
| `priority` | `string` | Mặc định `"medium"` |
| `status` | `string` | `"new"`, `"read"`, `"archived"`, `"deleted"`, `"spam"` |
| `isStarred` | `boolean` | Đánh dấu sao |
| `isRead` | `boolean` | Đã đọc |
| `folder` | `string` | `"inbox"`, `"archived"`, `"trash"`, `"spam"` |
| `attachments` | `object[]` | Luôn `[]` (placeholder) |
| `replies` | `object[]` | Luôn `[]` (placeholder) |
| `createdAt` | `string` (ISO-8601) | Thời điểm tạo |
| `updatedAt` | `string` (ISO-8601) | Thời điểm cập nhật |

### `PATCH /api/messages/{id}/read`

**Body — `ReadRequest`:**

| Field | Bắt buộc | Mô tả |
|-------|:--------:|-------|
| `isRead` | ✅ (`@NotNull`) | `true` → đọc; nếu `status=new` → chuyển `"read"`. `false` → chưa đọc |

**Response:** `MessageResponse`

### `PATCH /api/messages/{id}/star`

**Body — `StarRequest`:**

| Field | Bắt buộc | Mô tả |
|-------|:--------:|-------|
| `isStarred` | ✅ (`@NotNull`) | Đánh dấu sao |

**Response:** `MessageResponse`

### `PATCH /api/messages/{id}/archive`

Không có body. Set `folder="archived"`, `status="archived"`.

**Response:** `MessageResponse`

### `PATCH /api/messages/{id}/restore`

Không có body. Set `folder="inbox"`, `status="read"` nếu đã đọc, else `"new"`.

**Response:** `MessageResponse`

### `DELETE /api/messages/{id}`

Không có body. Chuyển vào trash: `folder="trash"`, `status="deleted"`.

**Response:** `MessageResponse`

---

## 10. Cấu hình Email

| Phần | Bảng / API | Theo type? |
|------|------------|------------|
| **Mail gửi (SMTP)** | `contact_mail_send_configs` — `/api/admin/contact/mail/send` | Không |
| **Mail nhận** | `contact_mail_receive_configs` — `/api/admin/contact/mail/receive?type=1` | Có |

**Fallback YAML** nếu chưa có bản ghi DB: `spring.mail.*` + `app.mail.*`.

**Lưu ý:**
- `enabled=false` → tin nhắn vẫn lưu DB, chỉ không gửi email
- Email có **Reply-To** = email visitor
- Subject: `{subjectPrefix} {subject}`

---

## 11. Seed data

`ContactDataSeeder` (`@Order(70)`): 1 section, 4 info, 4 social, map, cta, form settings, mail config.

---

## 12. Cách test

```bash
# Public aggregate
curl "http://localhost:8080/api/public/contact?type=1"

# Submit form
curl -X POST http://localhost:8080/api/contact \
  -H "Content-Type: application/json" \
  -d '{"type":1,"fullName":"Test User","email":"test@example.com","subject":"Hello","message":"This is a test message from portfolio."}'

# Admin inbox
curl "http://localhost:8080/api/messages?folder=inbox" \
  -H "Authorization: Bearer <token>"
```

---

## 13. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `CONTACT_PUBLIC` | `GET /api/public/contact?type=1` |
| `CONTACT_SECTION` | `GET/PUT /api/admin/contact/section` |
| `CONTACT_INFO` | CRUD `/api/admin/contact/info` |
| `CONTACT_SOCIAL` | CRUD `/api/admin/contact/social` |
| `CONTACT_MAP` | `GET/PUT /api/admin/contact/map` |
| `CONTACT_CTA` | `GET/PUT /api/admin/contact/cta` |
| `CONTACT_FORM` | `GET/PUT /api/admin/contact/form` |
| `CONTACT_SUBMIT` | `POST /api/contact` |
| `MESSAGES_INBOX` | `/api/messages/*` |

---

## 14. Mã lỗi chung

| Enum `error` | HTTP | Khi nào |
|--------------|------|---------|
| `BAD_REQUEST` | 400 | Thiếu/sai `type` |
| `NOT_FOUND` | 404 | Section/item/message không tồn tại |
| `VALIDATION_FAILED` | 422 | Body validation, message quá dài |
| `OPERATION_NOT_ALLOWED` | 403 | Form chưa config hoặc disabled |
| `RATE_LIMIT` | 429 | Form submit quá 5 lần/giờ/IP |
| `AUTH_UNAUTHORIZED` / `FORBIDDEN` | 401/403 | Messages admin |

---

## 15. Phụ lục — Tất cả response mẫu

### 15.1 `GET /api/public/contact`

#### `200`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "Get In Touch",
      "titleAccent": "LET'S BUILD",
      "titleText": "SOMETHING AMAZING",
      "subtitle": "Have a project in mind? Let's discuss how we can work together.",
      "infoTitle": "Contact Information",
      "formTitle": "Send a Message",
      "socialTitle": "Follow Me"
    },
    "contactInfo": [
      {
        "id": "i1a2b3c4-d5e6-7890-abcd-ef1234567890",
        "type": 1,
        "label": "Email",
        "value": "yenhs.dev@gmail.com",
        "link": "mailto:yenhs.dev@gmail.com",
        "iconSvg": "<svg>...</svg>",
        "sortOrder": 1
      }
    ],
    "socialLinks": [
      {
        "id": "s1a2b3c4-d5e6-7890-abcd-ef1234567890",
        "type": 1,
        "name": "GitHub",
        "url": "https://github.com/yenhs",
        "color": "#333333",
        "iconSvg": "<svg>...</svg>",
        "sortOrder": 1
      }
    ],
    "map": {
      "type": 1,
      "icon": "📍",
      "text": "Ho Chi Minh City, Vietnam",
      "googleMapUrl": "",
      "isActive": true
    },
    "cta": {
      "type": 1,
      "title": "Let's Build Something Together",
      "description": "Available for freelance and full-time opportunities",
      "primaryLabel": "Hire Me",
      "primaryLink": "#contact",
      "secondaryLabel": "Download CV",
      "secondaryLink": "#",
      "isActive": true
    },
    "form": {
      "type": 1,
      "enabled": true,
      "messageMaxLength": 500,
      "successMessage": "Your message has been sent successfully!"
    }
  },
  "timestamp": "2026-07-16T04:00:00Z"
}
```

#### `404`

```json
{
  "success": false,
  "message": "ContactSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:00:01Z"
}
```

---

### 15.2 Section / Info / Social

#### Info `GET` — `200` | `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa thông tin liên hệ", "timestamp": "2026-07-16T04:05:00Z" }
```

#### Social `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa liên kết mạng xã hội", "timestamp": "2026-07-16T04:05:01Z" }
```

---

### 15.5 Map / CTA / Form

Upsert PUT trả cùng shape GET. Form admin response gồm `enabled`, `messageMaxLength`, `successMessage`.

---

### 15.6 Mail Config

#### `GET /api/admin/contact/mail/send` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "enabled": true,
    "smtpHost": "smtp.gmail.com",
    "smtpPort": 587,
    "smtpUsername": "sender@gmail.com",
    "smtpPasswordConfigured": true,
    "fromEmail": "sender@gmail.com",
    "subjectPrefix": "[Portfolio Contact]",
    "defaultEncoding": "UTF-8",
    "smtpAuth": true,
    "startTlsEnable": true
  },
  "timestamp": "2026-07-16T04:10:00Z"
}
```

#### `GET /api/admin/contact/mail/receive?type=1` — `200`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "notificationEmail": "yenhs203@gmail.com"
  },
  "timestamp": "2026-07-16T04:10:01Z"
}
```

---

### 15.7 `POST /api/contact`

#### `201` — Thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "m1a2b3c4-d5e6-7890-abcd-ef1234567890",
    "createdAt": "2026-07-16T04:15:00Z"
  },
  "timestamp": "2026-07-16T04:15:00Z"
}
```

#### `403` — Form disabled

```json
{
  "success": false,
  "message": "Contact form is currently disabled",
  "error": "OPERATION_NOT_ALLOWED",
  "timestamp": "2026-07-16T04:15:01Z"
}
```

#### `422` — Message quá dài

```json
{
  "success": false,
  "message": "Message exceeds maximum length of 500",
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-16T04:15:02Z"
}
```

#### `429` — Rate limit

```json
{
  "success": false,
  "message": "Too many contact requests. Please try again later.",
  "error": "RATE_LIMIT",
  "timestamp": "2026-07-16T04:15:03Z"
}
```

---

### 15.8 Messages Inbox

#### `GET /api/messages?folder=inbox` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "m1a2b3c4-d5e6-7890-abcd-ef1234567890",
      "type": 1,
      "fullName": "John Doe",
      "email": "john@example.com",
      "phone": "+84 123 456 789",
      "subject": "Project Inquiry",
      "message": "Tell me about your project...",
      "priority": "medium",
      "status": "new",
      "isStarred": false,
      "isRead": false,
      "folder": "inbox",
      "attachments": [],
      "replies": [],
      "createdAt": "2026-07-16T03:00:00Z",
      "updatedAt": "2026-07-16T03:00:00Z"
    }
  ],
  "timestamp": "2026-07-16T04:20:00Z"
}
```

#### `GET /api/messages/{id}` — `200`

Trả 1 `MessageResponse` object.

#### `PATCH /api/messages/{id}/read` — `200`

**Request:** `{ "isRead": true }` — Response: `MessageResponse` đã cập nhật.

#### `PATCH /api/messages/{id}/archive` — `200`

Không body. Response: `folder: "archived"`, `status: "archived"`.

#### `DELETE /api/messages/{id}` — `200`

Response: `folder: "trash"`, `status: "deleted"`.

#### Lỗi `404`

```json
{
  "success": false,
  "message": "ContactMessage with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:20:01Z"
}
```

---

### Mục đích từng field

| Field | Mục đích |
|-------|----------|
| `data.section.infoTitle` / `formTitle` / `socialTitle` | Tiêu đề các khối UI |
| `data.contactInfo[].iconSvg` | Render icon inline SVG |
| `data.form.enabled` | Ẩn/hiện form submit |
| `data.form.successMessage` | Toast sau submit thành công (FE) |
| `data[].isRead` / `isStarred` / `folder` | Inbox UI state |
| `data.smtpPasswordConfigured` | Admin biết đã lưu password |

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error)*
