# EXPERIENCE — Tài liệu Backend API

Tài liệu module **Career Journey (Experience)** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/experience.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.experience` |
| Anchor Home | `#experience` |
| Section type mặc định | **`1`** |
| Base admin | `/api/admin/experience/*` |
| Base public | `/api/public/experience?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

> **Phân biệt:** Educational (`#career`) = học tập; Experience (`#experience`) = kinh nghiệm làm việc.

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Quy ước chung](#2-quy-ước-chung)
3. [Shared DTO types](#3-shared-dto-types)
4. [Chi tiết từng API — Public](#4-chi-tiết-từng-api--public)
5. [Chi tiết từng API — Admin Section](#5-chi-tiết-từng-api--admin-section)
6. [Chi tiết từng API — Admin Experiences](#6-chi-tiết-từng-api--admin-experiences)
7. [Seed data](#7-seed-data)
8. [Cách test](#8-cách-test)
9. [Tích hợp Frontend](#9-tích-hợp-frontend)
10. [Mã lỗi chung](#10-mã-lỗi-chung)
11. [Phụ lục — Tất cả response mẫu](#11-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

```
EXPERIENCE SECTION (type = 1)
├── 0. Cấu hình Section       → sectionTag, title, subtitle (singleton)
└── 1. Kinh nghiệm làm việc   → WorkExperience[] (collection, nested JSON)
```

Nested JSON fields: `technologies`, `responsibilities`, `projects`, `achievements` (lưu JSONB).

---

## 2. Quy ước chung

| Rule | Mô tả |
|------|-------|
| `type` | Query/body: bắt buộc, integer ≥ 1 |
| `isActive` | Form Add/Edit không gửi — dùng `PATCH .../status` |
| Public | Chỉ trả experiences active; **không trả** `isActive` |
| Create | `isActive` mặc định `true` |
| Delete | Soft delete, khớp `id` + `type` |

### Response envelope

Mọi endpoint trả về `ApiResponse<T>` — xem [`doc/auth.md` §2](auth.md#2-response-envelope-chung).

> **Response mẫu đầy đủ:** [Phụ lục §11](#11-phụ-lục--tất-cả-response-mẫu).

---

## 3. Shared DTO types

### `SectionConfigResponse` / `SectionConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `sectionTag` | `string` | ✅ | `@NotBlank` | Tag, vd `"My Story"` |
| `titleAccent` | `string` | ✅ | `@NotBlank` | Accent, vd `"CAREER"` |
| `titleText` | `string` | ✅ | `@NotBlank` | Text, vd `"JOURNEY"` |
| `subtitle` | `string` | ✅ | `@NotBlank` | Mô tả section |

### Nested DTOs

**`WorkTechnologyDto`**

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `name` | ✅ | `@NotBlank` | Tên công nghệ, vd `"Angular"` |
| `icon` | ❌ | — | Icon/text ngắn, vd `"A"` |

**`WorkResponsibilityDto`**

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `text` | ✅ | `@NotBlank`, `@Size(max=300)` | Nội dung trách nhiệm |
| `icon` | ❌ | — | Icon, vd `"API"` |

**`WorkProjectDto`**

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `name` | ✅ | `@NotBlank` | Tên dự án nội bộ |
| `icon` | ❌ | — | Icon, vd `"🏥"` |

**`WorkAchievementDto`**

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `value` | ✅ | `@NotNull`, `@Min(0)` | Số liệu, vd `50` |
| `suffix` | ❌ | — | Hậu tố, vd `"+"` |
| `label` | ✅ | `@NotBlank` | Nhãn, vd `"REST APIs"` |
| `icon` | ❌ | — | Icon |

### `WorkExperiencePublicResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID kinh nghiệm |
| `type` | `int` | Mã section |
| `position` | `string` | Chức danh, vd `"Software Engineer"` |
| `positionIcon` | `string` | Icon chức danh, vd `"💻"` |
| `company` | `string` | Tên công ty |
| `period` | `string` | Thời gian, vd `"2025 - Present"` |
| `location` | `string` | Địa điểm |
| `description` | `string` | Mô tả ngắn |
| `technologies` | `WorkTechnologyDto[]` | Công nghệ sử dụng (max 30) |
| `responsibilities` | `WorkResponsibilityDto[]` | Trách nhiệm (max 20) |
| `projects` | `WorkProjectDto[]` | Dự án liên quan (max 15) |
| `achievements` | `WorkAchievementDto[]` | Thành tựu (max 10) |
| `sortOrder` | `int` | Thứ tự hiển thị |

### `WorkExperienceResponse` (admin)

= `WorkExperiencePublicResponse` + `isActive` (`boolean`)

### `WorkExperienceCreateRequest` / `WorkExperienceUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `position` | ✅ | `@NotBlank`, `@Size(2..100)` | Chức danh |
| `positionIcon` | ✅ | `@NotBlank` | Icon |
| `company` | ✅ | `@NotBlank`, `@Size(2..100)` | Công ty |
| `period` | ✅ | `@NotBlank`, `@Size(2..50)` | Thời gian |
| `location` | ✅ | `@NotBlank`, `@Size(max=100)` | Địa điểm |
| `description` | ✅ | `@NotBlank`, `@Size(max=1000)` | Mô tả |
| `technologies` | ✅ | `@NotNull`, `@Size(max=30)`, each `@Valid` | Công nghệ |
| `responsibilities` | ✅ | `@NotNull`, `@Size(max=20)`, each `@Valid` | Trách nhiệm |
| `projects` | ✅ | `@NotNull`, `@Size(max=15)`, each `@Valid` | Dự án |
| `achievements` | ✅ | `@NotNull`, `@Size(max=10)`, each `@Valid` | Thành tựu |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `StatusRequest`

| Field | Bắt buộc | Mô tả |
|-------|:--------:|-------|
| `type` | ✅ | Mã section |
| `isActive` | ✅ | Trạng thái mới |

### `PublicAggregateResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `type` | `int` | Mã section |
| `section` | `SectionConfigResponse` | Cấu hình |
| `experiences` | `WorkExperiencePublicResponse[]` | Chỉ active, sort `sortOrder` ASC |

---

## 4. Chi tiết từng API — Public

> **Response mẫu:** [§11.1](#111-get-apipublicexperience)

### `GET /api/public/experience`

| | |
|---|---|
| **Auth** | Không cần |
| **Query** | `type` (bắt buộc, ≥ 1) |
| **Response** | `PublicAggregateResponse` |
| **HTTP success** | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` |
| `404` | `NOT_FOUND` | Không có section cho `type` |

---

## 5. Chi tiết từng API — Admin Section

> Admin yêu cầu `Authorization: Bearer {token}` + role `ADMIN`.

> **Response mẫu:** [§11.2](#112-section-admin)

### `GET /api/admin/experience/section`

| Query | `type` (bắt buộc) |
| Response | `SectionConfigResponse` |
| Lỗi `404` | `"ExperienceSectionConfig with type [X] not found"` |

### `PUT /api/admin/experience/section`

| Body | `SectionConfigRequest` |
| Response | `SectionConfigResponse` (upsert) |
| Lỗi `422` | Validation body |

---

## 6. Chi tiết từng API — Admin Experiences

Base: `/api/admin/experience/experiences`

> **Response mẫu:** [§11.3](#113-experiences-crud)

| Method | Path | Body | Response | HTTP |
|--------|------|------|----------|------|
| `GET` | `?type=` | — | `WorkExperienceResponse[]` | `200` |
| `POST` | `/` | `WorkExperienceCreateRequest` | `WorkExperienceResponse` | `201` |
| `PUT` | `/{id}` | `WorkExperienceUpdateRequest` | `WorkExperienceResponse` | `200` |
| `DELETE` | `/{id}?type=` | — | message only | `200` |
| `PATCH` | `/{id}/status` | `StatusRequest` | `WorkExperienceResponse` | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `404` | `NOT_FOUND` | `"ExperienceWorkItem with id [uuid] not found"` |
| `422` | `VALIDATION_FAILED` | Nested JSON invalid (technologies, responsibilities...) |
| `401` / `403` | | JWT / role ADMIN |

---

## 7. Seed data

`ExperienceDataSeeder` (`@Order(40)`): 1 section, 4 work experiences.

---

## 8. Cách test

```bash
curl "http://localhost:8080/api/public/experience?type=1"

curl "http://localhost:8080/api/admin/experience/experiences?type=1" \
  -H "Authorization: Bearer <token>"
```

---

## 9. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `EXPERIENCE_PUBLIC` | `GET /api/public/experience?type=1` |
| `EXPERIENCE_SECTION` | `GET/PUT /api/admin/experience/section` |
| `EXPERIENCE_EXPERIENCES` | CRUD `/api/admin/experience/experiences` |

---

## 10. Mã lỗi chung

| Enum `error` | HTTP | Khi nào |
|--------------|------|---------|
| `BAD_REQUEST` | 400 | Thiếu/sai `type`, JSON malformed |
| `AUTH_UNAUTHORIZED` | 401 | Admin thiếu JWT |
| `FORBIDDEN` | 403 | Không có role ADMIN |
| `NOT_FOUND` | 404 | Section/experience không tồn tại |
| `VALIDATION_FAILED` | 422 | Body/nested DTO validation thất bại |

---

## 11. Phụ lục — Tất cả response mẫu

### 11.1 `GET /api/public/experience`

#### `200` — Thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "My Story",
      "titleAccent": "CAREER",
      "titleText": "JOURNEY",
      "subtitle": "My Professional Experience - Building impactful solutions and growing as a Software Engineer."
    },
    "experiences": [
      {
        "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
        "type": 1,
        "position": "Software Engineer",
        "positionIcon": "💻",
        "company": "DTMED",
        "period": "2025 - Present",
        "location": "Ho Chi Minh City",
        "description": "Phát triển và bảo trì hệ thống thông tin bệnh viện, xây dựng RESTful APIs và giao diện người dùng hiện đại.",
        "technologies": [
          { "name": "Angular", "icon": "A" },
          { "name": "Spring Boot", "icon": "SB" },
          { "name": "PostgreSQL", "icon": "PG" }
        ],
        "responsibilities": [
          { "text": "Phát triển RESTful API với Spring Boot", "icon": "API" }
        ],
        "projects": [
          { "name": "Hospital Information System", "icon": "🏥" }
        ],
        "achievements": [
          { "value": 50, "suffix": "+", "label": "REST APIs", "icon": "🔗" }
        ],
        "sortOrder": 1
      }
    ]
  },
  "timestamp": "2026-07-16T04:00:00Z"
}
```

> Public **không** trả `isActive`.

#### `400` — Thiếu query `type`

```json
{
  "success": false,
  "message": "Required parameter 'type' is missing",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:00:01Z"
}
```

#### `404` — Section không tồn tại

```json
{
  "success": false,
  "message": "ExperienceSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:00:02Z"
}
```

---

### 11.2 Section Admin

#### `GET /api/admin/experience/section?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "sectionTag": "My Story",
    "titleAccent": "CAREER",
    "titleText": "JOURNEY",
    "subtitle": "My Professional Experience - Building impactful solutions and growing as a Software Engineer."
  },
  "timestamp": "2026-07-16T04:05:00Z"
}
```

#### `PUT /api/admin/experience/section` — `200`

Request/response cùng shape `SectionConfigRequest` / `SectionConfigResponse`.

#### `422` — Validation

```json
{
  "success": false,
  "message": "Validation failed for 1 field(s)",
  "data": { "sectionTag": "must not be blank" },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-16T04:05:01Z"
}
```

---

### 11.3 Experiences CRUD

#### `GET /api/admin/experience/experiences?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "type": 1,
      "position": "Software Engineer",
      "positionIcon": "💻",
      "company": "DTMED",
      "period": "2025 - Present",
      "location": "Ho Chi Minh City",
      "description": "Phát triển và bảo trì hệ thống thông tin bệnh viện...",
      "technologies": [{ "name": "Angular", "icon": "A" }],
      "responsibilities": [{ "text": "Phát triển RESTful API với Spring Boot", "icon": "API" }],
      "projects": [{ "name": "Hospital Information System", "icon": "🏥" }],
      "achievements": [{ "value": 50, "suffix": "+", "label": "REST APIs", "icon": "🔗" }],
      "sortOrder": 1,
      "isActive": true
    }
  ],
  "timestamp": "2026-07-16T04:10:00Z"
}
```

#### `POST /api/admin/experience/experiences` — `201`

**Request:** `WorkExperienceCreateRequest` (full nested arrays).

**Response:** `WorkExperienceResponse` với `isActive: true`.

#### `PUT /api/admin/experience/experiences/{id}` — `200`

Response: object đã cập nhật.

#### `DELETE /api/admin/experience/experiences/{id}?type=1` — `200`

```json
{
  "success": true,
  "message": "Đã xóa kinh nghiệm làm việc",
  "timestamp": "2026-07-16T04:10:01Z"
}
```

#### `PATCH /api/admin/experience/experiences/{id}/status` — `200`

**Request:** `{ "type": 1, "isActive": false }`

**Response:** `WorkExperienceResponse` với `isActive` đã cập nhật.

#### Lỗi

```json
{
  "success": false,
  "message": "ExperienceWorkItem with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:10:02Z"
}
```

---

### 11.4 Lỗi chung Admin

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-16T04:30:00Z"
}
```

---

### Mục đích từng field

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data.section.*` | Tiêu đề section Career Journey trên Home |
| `data.experiences[].position` | Chức danh trên timeline card |
| `data.experiences[].technologies[]` | Badge/stack trong panel expand |
| `data.experiences[].responsibilities[]` | List trách nhiệm khi expand |
| `data.experiences[].projects[]` | Dự án liên quan |
| `data.experiences[].achievements[]` | Số liệu count-up |
| `data[].isActive` (admin) | Toggle publish; PATCH `/status` |

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error)*
