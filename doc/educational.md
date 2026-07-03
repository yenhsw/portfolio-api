# EDUCATIONAL — Tài liệu Backend API

Tài liệu module **Educational Section** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/educational.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.educational` |
| Anchor Home | `#career` |
| Section type | **`1`** (Educational) |
| Base admin | `/api/admin/educational/*` |
| Base public | `/api/public/educational?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

> **Phân biệt section:** Hero dùng `/api/admin/hero`, Educational dùng `/api/admin/educational`. Cả hai đều `type: 1`.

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

Section Educational gồm **5 nhóm dữ liệu**:

```
EDUCATIONAL SECTION (type = 1, path /api/admin/educational)
├── 0. Cấu hình Section       → sectionTag, title, subtitle, divider texts (singleton)
├── 1. Highlights             → 4 stat cards (collection)
├── 2. Timeline               → quá trình học tập + technologies (collection)
├── 3. Certificates           → chứng chỉ (collection)
└── 4. Future goals           → mục tiêu tương lai (collection)
```

**Public aggregate** (`GET /api/public/educational?type=1`) trả 1 response gộp tất cả — FE Home `#career` chỉ cần 1 request.

---

## 2. Các bước triển khai

### Bước 1 — Thiết kế JPA Entity (Code-first)

Tạo 5 entity → Hibernate tự tạo bảng (`ddl-auto: update`):

| Entity | Bảng | Loại |
|--------|------|------|
| `EducationalSectionConfig` | `educational_section_configs` | Singleton (unique `section_type`) |
| `EducationalHighlight` | `educational_highlights` | Collection |
| `EducationalTimelineItem` | `educational_timeline` | Collection |
| `EducationalCertificate` | `educational_certificates` | Collection |
| `EducationalFutureGoal` | `educational_future_goals` | Collection |

### Bước 2 — Repository + DTO + Mapper

- Repository cho từng entity, filter theo `section_type`
- `EducationalDto` — request/response records khớp FE model
- `EducationalMapper` — map Entity ↔ DTO, field JSON `type` map từ `sectionType`

### Bước 3 — Service layer

- `EducationalService` — CRUD + upsert singleton + public aggregate
- `EducationalTypeValidator` — validate `type = 1` trên mọi request

### Bước 4 — Controllers

- `EducationalAdminController` — `/api/admin/educational/**` (JWT ADMIN)
- `EducationalPublicController` — `/api/public/educational` (public)

### Bước 5 — Seed data

- `EducationalDataSeeder` — tự insert dữ liệu mock (giống FE) lần đầu chạy app

### Bước 6 — Index DB

- Bổ sung index trong `src/main/resources/db/schema-dev.sql`

---

## 3. Cấu trúc file & vai trò

```
src/main/java/com/portfolio/module/educational/
├── EducationalConstants.java           ← Hằng SECTION_TYPE = 1
├── EducationalTypeValidator.java       ← Validate type query/body
├── EducationalService.java             ← Logic nghiệp vụ
├── EducationalAdminController.java     ← REST admin (JWT)
├── EducationalPublicController.java    ← REST public (Home #career)
├── EducationalDataSeeder.java          ← Seed dữ liệu mặc định
├── domain/
│   ├── EducationalSectionConfig.java
│   ├── EducationalHighlight.java
│   ├── EducationalTimelineItem.java    ← technologies: JSONB
│   ├── EducationalCertificate.java
│   ├── EducationalFutureGoal.java
│   └── *Repository.java                ← 5 repository interfaces
└── dto/
    ├── EducationalDto.java             ← Request/Response records
    └── EducationalMapper.java          ← Entity ↔ DTO

src/main/resources/db/schema-dev.sql    ← Index educational_*
doc/educational.md                      ← Tài liệu này
```

| File | Vai trò |
|------|---------|
| `EducationalAdminController` | Expose CRUD admin cho FE `/admin/educational` |
| `EducationalPublicController` | 1 endpoint aggregate cho `CareerTimelineComponent` |
| `EducationalService` | Upsert singleton, CRUD collection, lọc public |
| `EducationalTypeValidator` | Từ chối request nếu `type ≠ 1` |
| `EducationalDataSeeder` | Tạo data mẫu khi DB trống |
| `EducationalMapper` | `id` UUID → string cho FE |

---

## 4. Database (Code-first)

### `educational_section_configs` (singleton)

| Column | Type | Mô tả |
|--------|------|-------|
| `id` | UUID PK | |
| `section_type` | INT UNIQUE | Luôn `1` cho Educational |
| `section_tag` | VARCHAR | Tag section, vd "My Path" |
| `title_accent` | VARCHAR | Phần accent tiêu đề, vd "EDUCATIONAL" |
| `title_text` | VARCHAR | Phần text tiêu đề, vd "BACKGROUND" |
| `subtitle` | TEXT | Mô tả section |
| `certificates_divider_text` | VARCHAR | Divider trước certificates |
| `certificates_sub_title` | VARCHAR | Subtitle certificates |
| `future_goals_divider_text` | VARCHAR | Divider trước future goals |
| `future_goals_sub_title` | VARCHAR | Subtitle future goals |
| + audit columns | | `created_at`, `updated_at`, `deleted`... |

### `educational_highlights` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `icon` | VARCHAR(50) | Emoji/icon |
| `value_number` | INT | Số liệu thống kê |
| `value_suffix` | VARCHAR | Hậu tố, vd "+" |
| `label` | VARCHAR | Nhãn hiển thị |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

### `educational_timeline` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `icon` | VARCHAR(50) | Emoji/icon |
| `institution_name` | VARCHAR(200) | Tên trường/công ty |
| `course_name` | VARCHAR(200) | Tên khóa học/vị trí |
| `year` | VARCHAR(20) | Năm |
| `description` | TEXT | Mô tả |
| `technologies` | JSONB | Mảng string, vd `["Java","Spring Boot"]` |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

### `educational_certificates` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `icon` | VARCHAR(50) | Emoji/icon |
| `name` | VARCHAR | Tên chứng chỉ |
| `provider` | VARCHAR | Nhà cung cấp |
| `year` | VARCHAR(20) | Năm |
| `badge` | VARCHAR | Badge/level |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

### `educational_future_goals` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `icon` | VARCHAR(50) | Emoji/icon |
| `title` | VARCHAR | Tiêu đề mục tiêu |
| `description` | VARCHAR | Mô tả ngắn |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

---

## 5. Quy tắc `type`

| HTTP Method | Cách truyền | Ví dụ |
|-------------|-------------|-------|
| GET | Query `?type=1` | `GET /api/public/educational?type=1` |
| POST / PUT / PATCH | Body `"type": 1` | `POST /api/admin/educational/highlights` |
| Response | Field `type` | `{ "type": 1, ... }` |
| DELETE | Query `?type=1` | `DELETE /api/admin/educational/highlights/{id}?type=1` |

Backend **từ chối** nếu `type ≠ 1` → HTTP 400.

**Lưu ý FE:** Form Add/Edit gửi PUT **không có** `isActive` — đổi trạng thái riêng qua `PATCH .../status`.

---

## 6. Phân quyền API

Cấu hình trong `SecurityConfig.java`:

| Endpoint | Auth | Role |
|----------|------|------|
| `GET /api/public/educational?type=1` | ❌ Public | — |
| `GET /api/admin/educational/**` | ✅ JWT | ADMIN |
| `PUT /api/admin/educational/**` | ✅ JWT | ADMIN |
| `POST /api/admin/educational/**` | ✅ JWT | ADMIN |
| `PATCH /api/admin/educational/**` | ✅ JWT | ADMIN |
| `DELETE /api/admin/educational/**` | ✅ JWT | ADMIN |

Thiếu token → **401**. Token hợp lệ nhưng không phải ADMIN → **403**.

---

## 7. Danh sách endpoint

### Public

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/public/educational?type=1` | Aggregate public (chỉ item `isActive=true`) |

### Admin — Section config (singleton)

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/educational/section?type=1` | Đọc config section |
| PUT | `/api/admin/educational/section` | Cập nhật config section |

### Admin — Highlights

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/educational/highlights?type=1` | Danh sách (admin thấy cả inactive) |
| POST | `/api/admin/educational/highlights` | Tạo mới |
| PUT | `/api/admin/educational/highlights/{id}` | Cập nhật |
| DELETE | `/api/admin/educational/highlights/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/educational/highlights/{id}/status` | Bật/tắt `isActive` |

### Admin — Timeline

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/educational/timeline?type=1` | Danh sách |
| POST | `/api/admin/educational/timeline` | Tạo mới |
| PUT | `/api/admin/educational/timeline/{id}` | Cập nhật |
| DELETE | `/api/admin/educational/timeline/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/educational/timeline/{id}/status` | Bật/tắt `isActive` |

### Admin — Certificates

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/educational/certificates?type=1` | Danh sách |
| POST | `/api/admin/educational/certificates` | Tạo mới |
| PUT | `/api/admin/educational/certificates/{id}` | Cập nhật |
| DELETE | `/api/admin/educational/certificates/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/educational/certificates/{id}/status` | Bật/tắt `isActive` |

### Admin — Future goals

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/educational/future-goals?type=1` | Danh sách |
| POST | `/api/admin/educational/future-goals` | Tạo mới |
| PUT | `/api/admin/educational/future-goals/{id}` | Cập nhật |
| DELETE | `/api/admin/educational/future-goals/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/educational/future-goals/{id}/status` | Bật/tắt `isActive` |

---

## 8. Chi tiết request/response

### Public aggregate — `GET /api/public/educational?type=1`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "My Path",
      "titleAccent": "EDUCATIONAL",
      "titleText": "BACKGROUND",
      "subtitle": "Learning, Working and Growing...",
      "certificatesDividerText": "Certifications & Achievements",
      "certificatesSubTitle": "Professional Certificates",
      "futureGoalsDividerText": "Future Goals",
      "futureGoalsSubTitle": "Future Goals"
    },
    "highlights": [
      { "id": "uuid", "type": 1, "icon": "🔗", "valueNumber": 100, "valueSuffix": "+", "label": "REST APIs Built", "sortOrder": 1, "isActive": true }
    ],
    "timeline": [
      { "id": "uuid", "type": 1, "icon": "🎓", "institutionName": "...", "courseName": "...", "year": "2021", "description": "...", "technologies": ["Java"], "sortOrder": 1, "isActive": true }
    ],
    "certificates": [
      { "id": "uuid", "type": 1, "icon": "🏆", "name": "Oracle Database", "provider": "Oracle", "year": "2024", "badge": "Associate", "sortOrder": 1, "isActive": true }
    ],
    "futureGoals": [
      { "id": "uuid", "type": 1, "icon": "☁️", "title": "Cloud Architecture", "description": "...", "sortOrder": 1, "isActive": true }
    ]
  }
}
```

> Public: collections **chỉ trả item `isActive = true`**, sort theo `sortOrder`.

### PUT section — `PUT /api/admin/educational/section`

```json
{
  "type": 1,
  "sectionTag": "My Path",
  "titleAccent": "EDUCATIONAL",
  "titleText": "BACKGROUND",
  "subtitle": "Learning, Working and Growing...",
  "certificatesDividerText": "Certifications & Achievements",
  "certificatesSubTitle": "Professional Certificates",
  "futureGoalsDividerText": "Future Goals",
  "futureGoalsSubTitle": "Future Goals"
}
```

### POST highlight — `POST /api/admin/educational/highlights`

```json
{
  "type": 1,
  "icon": "🔗",
  "valueNumber": 100,
  "valueSuffix": "+",
  "label": "REST APIs Built",
  "sortOrder": 1
}
```

Mặc định `isActive = true` khi tạo mới.

### POST timeline — `POST /api/admin/educational/timeline`

```json
{
  "type": 1,
  "icon": "🎓",
  "institutionName": "Started Computer Science",
  "courseName": "University Education",
  "year": "2021",
  "description": "...",
  "technologies": ["C", "C++", "Java", "SQL"],
  "sortOrder": 1
}
```

### PATCH status — `PATCH /api/admin/educational/highlights/{id}/status`

```json
{
  "type": 1,
  "isActive": false
}
```

---

## 9. Seed data mặc định

`EducationalDataSeeder` chạy khi app khởi động (`@Order(30)`) — nếu chưa có data Educational:

- 1 section config
- 4 highlights
- 5 timeline items
- 6 certificates
- 5 future goals

Dữ liệu khớp mock FE trong `educational.model.ts`.

---

## 10. Cách test

### Public (không token)

```bash
curl "http://localhost:8080/api/public/educational?type=1"
```

### Admin (cần token)

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@yenhs.dev","password":"Admin@123456"}' \
  | jq -r '.data.accessToken')

# 2. GET section
curl "http://localhost:8080/api/admin/educational/section?type=1" \
  -H "Authorization: Bearer $TOKEN"

# 3. GET highlights
curl "http://localhost:8080/api/admin/educational/highlights?type=1" \
  -H "Authorization: Bearer $TOKEN"
```

Swagger: `http://localhost:8080/swagger-ui.html` → **Educational Admin** / **Educational Public**

---

## 11. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `EDUCATIONAL_PUBLIC` | `GET /api/public/educational?type=1` |
| `EDUCATIONAL_SECTION` | `GET/PUT /api/admin/educational/section` |
| `EDUCATIONAL_HIGHLIGHTS` | CRUD `/api/admin/educational/highlights` |
| `EDUCATIONAL_TIMELINE` | CRUD `/api/admin/educational/timeline` |
| `EDUCATIONAL_CERTIFICATES` | CRUD `/api/admin/educational/certificates` |
| `EDUCATIONAL_FUTURE_GOALS` | CRUD `/api/admin/educational/future-goals` |

FE files:
```
portfolio-fe/src/app/features/admin/models/educational.model.ts
portfolio-fe/src/app/features/admin/store/educational.store.ts
portfolio-fe/doc/educational.md
```

**Wire FE:** Thay `localStorage` mock trong `EducationalStore` bằng `HttpClient` gọi các endpoint trên.

---

## Checklist Backend Educational

- [x] `GET /api/public/educational?type=1` — aggregate public
- [x] Singleton GET/PUT: section config
- [x] CRUD highlights + PATCH status
- [x] CRUD timeline + PATCH status
- [x] CRUD certificates + PATCH status
- [x] CRUD future-goals + PATCH status
- [x] Response luôn có field `type`
- [x] Validate `type = 1`
- [x] Seed data mặc định
- [x] Phân quyền JWT ADMIN cho `/api/admin/educational/**`

---

*Cập nhật: 2026-07-03 — Phase Educational API hoàn thành*
