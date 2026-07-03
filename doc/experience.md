# EXPERIENCE — Tài liệu Backend API

Tài liệu module **Career Journey (Experience)** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/experience.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.experience` |
| Anchor Home | `#experience` |
| Section type | **`1`** (Experience) |
| Base admin | `/api/admin/experience/*` |
| Base public | `/api/public/experience?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

> **Phân biệt section:** Hero `/api/admin/hero`, Educational `/api/admin/educational`, Experience `/api/admin/experience`. Cả ba đều `type: 1`.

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

Section Career Journey gồm **2 nhóm dữ liệu**:

```
EXPERIENCE SECTION (type = 1, path /api/admin/experience)
├── 0. Cấu hình Section       → sectionTag, title, subtitle (singleton)
└── 1. Kinh nghiệm làm việc   → WorkExperience[] (collection, nested JSON)
```

**Public aggregate** (`GET /api/public/experience?type=1`) trả 1 response gộp section + experiences — FE Home `#experience` chỉ cần 1 request.

**Khác Educational (`#career`):** đây là timeline **công việc**, có card expand (technologies, responsibilities, projects, achievements).

---

## 2. Các bước triển khai

### Bước 1 — Thiết kế JPA Entity (Code-first)

| Entity | Bảng | Loại |
|--------|------|------|
| `ExperienceSectionConfig` | `experience_section_configs` | Singleton (unique `section_type`) |
| `ExperienceWorkItem` | `experience_work_items` | Collection |

Nested fields lưu JSONB: `technologies`, `responsibilities`, `projects`, `achievements`.

### Bước 2 — Repository + DTO + Mapper

- `ExperienceDto` — request/response khớp FE `career-journey.model.ts`
- `ExperienceMapper` — map Entity ↔ DTO, public response **không có** `isActive`

### Bước 3 — Service layer

- `ExperienceService` — CRUD + upsert singleton + public aggregate
- `ExperienceTypeValidator` — validate `type = 1`

### Bước 4 — Controllers

- `ExperienceAdminController` — `/api/admin/experience/**`
- `ExperiencePublicController` — `/api/public/experience`

### Bước 5 — Seed data

- `ExperienceDataSeeder` — `@Order(40)`, 4 work experiences từ mock FE

---

## 3. Cấu trúc file & vai trò

```
src/main/java/com/portfolio/module/experience/
├── ExperienceConstants.java
├── ExperienceTypeValidator.java
├── ExperienceService.java
├── ExperienceAdminController.java
├── ExperiencePublicController.java
├── ExperienceDataSeeder.java
├── domain/
│   ├── ExperienceSectionConfig.java
│   ├── ExperienceWorkItem.java       ← nested JSON types
│   └── *Repository.java
└── dto/
    ├── ExperienceDto.java
    └── ExperienceMapper.java
```

---

## 4. Database (Code-first)

### `experience_section_configs` (singleton)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT UNIQUE | Luôn `1` |
| `section_tag` | VARCHAR(100) | Tag section |
| `title_accent` | VARCHAR(100) | Accent tiêu đề |
| `title_text` | VARCHAR(100) | Text tiêu đề |
| `subtitle` | TEXT | Mô tả section |

### `experience_work_items` (collection)

| Column | Type | Mô tả |
|--------|------|-------|
| `section_type` | INT | `1` |
| `position` | VARCHAR(100) | Chức danh |
| `position_icon` | VARCHAR(20) | Icon chức danh |
| `company` | VARCHAR(100) | Công ty |
| `period` | VARCHAR(50) | Thời gian |
| `location` | VARCHAR(100) | Địa điểm |
| `description` | TEXT | Mô tả ngắn |
| `technologies` | JSONB | `[{ name, icon }]` |
| `responsibilities` | JSONB | `[{ text, icon }]` |
| `projects` | JSONB | `[{ name, icon }]` |
| `achievements` | JSONB | `[{ value, suffix, label, icon }]` |
| `sort_order` | INT | Thứ tự |
| `is_active` | BOOLEAN | Active/Inactive |

---

## 5. Quy tắc `type`

| HTTP Method | Cách truyền | Ví dụ |
|-------------|-------------|-------|
| GET | Query `?type=1` | `GET /api/public/experience?type=1` |
| POST / PUT / PATCH | Body `"type": 1` | `POST /api/admin/experience/experiences` |
| DELETE | Query `?type=1` | `DELETE /api/admin/experience/experiences/{id}?type=1` |

**Lưu ý FE:** Form Add/Edit gửi PUT **không có** `isActive` — đổi trạng thái qua `PATCH .../status`.

---

## 6. Phân quyền API

| Endpoint | Auth | Role |
|----------|------|------|
| `GET /api/public/experience?type=1` | ❌ Public | — |
| `/api/admin/experience/**` | ✅ JWT | ADMIN |

---

## 7. Danh sách endpoint

### Public

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/public/experience?type=1` | Aggregate public (chỉ active, không trả `isActive`) |

### Admin — Section config

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/experience/section?type=1` | Đọc config |
| PUT | `/api/admin/experience/section` | Cập nhật config |

### Admin — Work experiences

| Method | Endpoint | Mô tả |
|--------|----------|-------|
| GET | `/api/admin/experience/experiences?type=1` | Danh sách (admin thấy cả inactive) |
| POST | `/api/admin/experience/experiences` | Tạo mới |
| PUT | `/api/admin/experience/experiences/{id}` | Cập nhật |
| DELETE | `/api/admin/experience/experiences/{id}?type=1` | Soft delete |
| PATCH | `/api/admin/experience/experiences/{id}/status` | Bật/tắt `isActive` |

---

## 8. Chi tiết request/response

### Public aggregate — `GET /api/public/experience?type=1`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "My Story",
      "titleAccent": "CAREER",
      "titleText": "JOURNEY",
      "subtitle": "My Professional Experience..."
    },
    "experiences": [
      {
        "id": "uuid",
        "type": 1,
        "position": "Software Engineer",
        "positionIcon": "💻",
        "company": "DTMED",
        "period": "2025 - Present",
        "location": "Ho Chi Minh City",
        "description": "...",
        "technologies": [{ "name": "Angular", "icon": "A" }],
        "responsibilities": [{ "text": "Phát triển RESTful API...", "icon": "API" }],
        "projects": [{ "name": "Hospital Information System", "icon": "🏥" }],
        "achievements": [{ "value": 50, "suffix": "+", "label": "REST APIs", "icon": "🔗" }],
        "sortOrder": 1
      }
    ]
  }
}
```

> Public: **không trả field `isActive`**.

### POST experience — `POST /api/admin/experience/experiences`

```json
{
  "type": 1,
  "position": "Software Engineer",
  "positionIcon": "💻",
  "company": "DTMED",
  "period": "2025 - Present",
  "location": "Ho Chi Minh City",
  "description": "...",
  "technologies": [{ "name": "Angular", "icon": "A" }],
  "responsibilities": [{ "text": "Phát triển RESTful API...", "icon": "API" }],
  "projects": [{ "name": "Hospital Information System", "icon": "🏥" }],
  "achievements": [{ "value": 50, "suffix": "+", "label": "REST APIs", "icon": "🔗" }],
  "sortOrder": 1
}
```

### PATCH status — `PATCH /api/admin/experience/experiences/{id}/status`

```json
{
  "type": 1,
  "isActive": false
}
```

### Validation

| Field | Rule |
|-------|------|
| `position` | 2–100 ký tự |
| `company` | 2–100 ký tự |
| `period` | 2–50 ký tự |
| `location` | max 100 ký tự |
| `description` | max 1000 ký tự |
| `technologies` | max 30 items |
| `responsibilities` | max 20 items, text max 300 ký tự |
| `projects` | max 15 items |
| `achievements` | max 10 items, `value` ≥ 0 |
| `sortOrder` | integer ≥ 1 |

---

## 9. Seed data mặc định

`ExperienceDataSeeder` (`@Order(40)`) — nếu chưa có data:

- 1 section config
- 4 work experiences (DTMED, Tech Solutions, Digital Agency, Startup XYZ)

Dữ liệu khớp `MOCK_WORK_EXPERIENCES` trong `career-journey.model.ts`.

---

## 10. Cách test

### Public

```bash
curl "http://localhost:8080/api/public/experience?type=1"
```

### Admin

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@yenhs.dev","password":"Admin@123456"}' \
  | jq -r '.data.accessToken')

curl "http://localhost:8080/api/admin/experience/experiences?type=1" \
  -H "Authorization: Bearer $TOKEN"
```

Swagger: **Experience Admin** / **Experience Public**

---

## 11. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `EXPERIENCE_PUBLIC` | `GET /api/public/experience?type=1` |
| `EXPERIENCE_SECTION` | `GET/PUT /api/admin/experience/section` |
| `EXPERIENCE_EXPERIENCES` | CRUD `/api/admin/experience/experiences` |

FE files:
```
portfolio-fe/src/app/features/admin/models/career-journey.model.ts
portfolio-fe/src/app/features/admin/store/career-journey.store.ts
portfolio-fe/doc/experience.md
```

---

## Checklist Backend Experience

- [x] `GET /api/public/experience?type=1` — aggregate public
- [x] Singleton GET/PUT: section config
- [x] CRUD experiences + PATCH status
- [x] Nested JSON: technologies, responsibilities, projects, achievements
- [x] Public response không trả `isActive`
- [x] Response luôn có field `type`
- [x] Validate `type = 1`
- [x] Seed data mặc định
- [x] Phân quyền JWT ADMIN cho `/api/admin/experience/**`

---

*Cập nhật: 2026-07-03 — Phase Experience API hoàn thành*
