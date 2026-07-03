# CONTACT — Tài liệu Backend API

Tài liệu module **Contact Section** + **Form Submit** + **Messages Inbox** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/contact.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module section | `com.portfolio.module.contact` |
| Module messages | `com.portfolio.module.message` |
| Anchor Home | `#contact` |
| Section type | **`1`** |
| Admin section | `/api/admin/contact/*` |
| Public section | `/api/public/contact?type=1` |
| Form submit | `POST /api/contact` (public) |
| Admin inbox | `/api/messages/*` (JWT ADMIN) |

---

## Tổng quan

```
CONTACT SECTION (type = 1)
├── 0. Cấu hình Section       → singleton
├── 1. Thông tin liên hệ      → collection (icon SVG)
├── 2. Social links           → collection
├── 3. Map                    → singleton
├── 4. CTA                    → singleton
├── 5. Form settings          → singleton (enabled, maxLength, successMessage)
├── 6. Mail send config       → singleton (SMTP gửi — không theo type)
└── 7. Mail receive config    → theo type (email nhận thông báo)

FORM SUBMIT → contact_messages table → email notification → Admin /admin/messages
```

---

## Endpoints

### Public

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/public/contact?type=1` | Aggregate section (chỉ info/social active) |
| POST | `/api/contact` | Gửi tin nhắn từ form Home |

### Admin — Contact section

| Entity | Base path |
|--------|-----------|
| Section | `GET/PUT /api/admin/contact/section` |
| Info | CRUD `/api/admin/contact/info` + PATCH status |
| Social | CRUD `/api/admin/contact/social` + PATCH status |
| Map | `GET/PUT /api/admin/contact/map` |
| CTA | `GET/PUT /api/admin/contact/cta` |
| Form | `GET/PUT /api/admin/contact/form` |
| Mail gửi | `GET/PUT /api/admin/contact/mail/send` |
| Mail nhận | `GET/PUT /api/admin/contact/mail/receive?type=1` |

### Admin — Messages inbox

| Method | Endpoint |
|--------|----------|
| GET | `/api/messages?folder=inbox` |
| GET | `/api/messages/{id}` |
| PATCH | `/api/messages/{id}/read` `{ "isRead": true }` |
| PATCH | `/api/messages/{id}/star` `{ "isStarred": true }` |
| PATCH | `/api/messages/{id}/archive` |
| PATCH | `/api/messages/{id}/restore` |
| DELETE | `/api/messages/{id}` (soft delete → trash) |

---

## POST /api/contact

**Request:**

```json
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "phone": "+84 123 456 789",
  "subject": "Project Inquiry",
  "message": "Tell me about your project..."
}
```

**Response 201:**

```json
{
  "success": true,
  "message": "Message sent successfully",
  "data": { "id": "uuid", "createdAt": "2026-07-03T10:00:00Z" }
}
```

**Luồng xử lý:**
1. Rate limit: **5 requests / IP / hour**
2. Kiểm tra form `enabled = true`
3. Validate độ dài message theo `messageMaxLength` (admin config)
4. Lưu DB (`status=new`, `folder=inbox`)
5. Gửi email: SMTP từ config gửi (global) → email nhận theo `type` trong `contact_mail_receive_configs`
6. Trả 201 (vẫn thành công nếu gửi mail lỗi — message đã lưu DB)

---

## Admin — Cấu hình Email

### Mail gửi — `GET/PUT /api/admin/contact/mail/send` (không có type)

Cấu hình SMTP **gửi** mail — dùng chung cho toàn hệ thống.

**GET response:**
```json
{
  "success": true,
  "data": {
    "enabled": true,
    "smtpHost": "smtp.gmail.com",
    "smtpPort": 587,
    "smtpUsername": "hoangsyyen123@gmail.com",
    "smtpPasswordConfigured": true,
    "fromEmail": "hoangsyyen123@gmail.com",
    "subjectPrefix": "[Portfolio Contact]",
    "defaultEncoding": "UTF-8",
    "smtpAuth": true,
    "startTlsEnable": true
  }
}
```

**PUT body:**
```json
{
  "enabled": true,
  "smtpHost": "smtp.gmail.com",
  "smtpPort": 587,
  "smtpUsername": "hoangsyyen123@gmail.com",
  "smtpPassword": "your-app-password",
  "fromEmail": "hoangsyyen123@gmail.com",
  "subjectPrefix": "[Portfolio Contact]",
  "defaultEncoding": "UTF-8",
  "smtpAuth": true,
  "startTlsEnable": true
}
```

> `smtpPassword` bắt buộc khi tạo mới; khi cập nhật có thể bỏ trống để giữ mật khẩu cũ.

### Mail nhận — `GET/PUT /api/admin/contact/mail/receive?type=1`

Email **nhận** thông báo contact — theo `type`.

**GET** `/api/admin/contact/mail/receive?type=1`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "notificationEmail": "yenhs203@gmail.com"
  }
}
```

**PUT body:**
```json
{
  "type": 1,
  "notificationEmail": "yenhs203@gmail.com"
}
```

---

## Cấu hình Email (quan trọng)

| Phần | Bảng / API | Theo type? |
|------|------------|------------|
| **Mail gửi (SMTP)** | `contact_mail_send_configs` — `/api/admin/contact/mail/send` | Không |
| **Mail nhận** | `contact_mail_receive_configs` — `/api/admin/contact/mail/receive?type=1` | Có (type=1) |

Khi visitor gửi form type=1 → đọc SMTP global + email nhận của type=1 → gửi mail động.

### Fallback YAML

Nếu chưa có bản ghi trong `contact_mail_configs`, hệ thống fallback sang `spring.mail.*` + `app.mail.*` trong `application.yml`.

### Dev profile (`application-dev.yml`)

Vẫn có thể cấu hình SMTP trong YAML cho môi trường dev; seeder tự tạo bản ghi mail config type=1 khi khởi tạo data.

### Gmail App Password

1. Bật **2-Step Verification** trên Google Account
2. Tạo **App Password**: https://myaccount.google.com/apppasswords

### Lưu ý

- Nếu `enabled=false` trong DB: tin nhắn **vẫn lưu DB**, chỉ không gửi email
- Email có **Reply-To** = email visitor → reply trực tiếp từ Gmail
- Subject: `{subjectPrefix} {subject}`

### Cấu hình mặc định (`application.yml`) — fallback

```yaml
spring:
  mail:
    host: ${MAIL_HOST:smtp.gmail.com}
    port: ${MAIL_PORT:587}
    username: ${MAIL_USERNAME:}
    password: ${MAIL_PASSWORD:}

app:
  mail:
    enabled: ${MAIL_ENABLED:false}
    from: ${MAIL_FROM:}
    to: ${MAIL_TO:}   # fallback nếu notificationEmail trong DB trống
    subject-prefix: "[Portfolio Contact]"
  contact:
    rate-limit: 5
    rate-window-seconds: 3600
```

---

## Database

| Bảng | Mô tả |
|------|-------|
| `contact_section_configs` | Singleton |
| `contact_info_items` | Email, Phone, Location... |
| `contact_social_items` | GitHub, LinkedIn... |
| `contact_map_configs` | Singleton |
| `contact_cta_configs` | Singleton |
| `contact_form_settings` | Singleton |
| `contact_mail_send_configs` | SMTP gửi (singleton, không theo type) |
| `contact_mail_receive_configs` | Email nhận thông báo (theo type) |
| `contact_messages` | Tin nhắn từ form |

---

## Seed data

`ContactDataSeeder` (`@Order(70)`) — 1 section, 4 info, 4 social, map, cta, form settings.

---

## Cách test

```bash
# Public aggregate
curl "http://localhost:8080/api/public/contact?type=1"

# Submit form
curl -X POST http://localhost:8080/api/contact \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Test User","email":"test@example.com","subject":"Hello","message":"This is a test message from portfolio."}'

# Admin inbox (cần JWT)
curl "http://localhost:8080/api/messages?folder=inbox" \
  -H "Authorization: Bearer <token>"
```

---

## Checklist

- [x] `GET /api/public/contact?type=1`
- [x] Admin CRUD section/info/social/map/cta/form + mail send/receive
- [x] `POST /api/contact` + rate limit
- [x] Lưu message + gửi email notification
- [x] Admin inbox `/api/messages`
- [x] Seed data mặc định

---

*Cập nhật: 2026-07-03 — Phase Contact API + Email notification*
