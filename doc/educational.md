# EDUCATIONAL — Tài liệu Backend API

Tài liệu module **Educational Section** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/educational.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.educational` |
| Anchor Home | `#career` |
| Section type mặc định | **`1`** |
| Base admin | `/api/admin/educational/*` |
| Base public | `/api/public/educational?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |
| Tổng endpoints | **22** (1 public + 21 admin) |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Quy ước chung](#2-quy-ước-chung)
3. [Shared DTO types](#3-shared-dto-types)
4. [Chi tiết từng API — Public](#4-chi-tiết-từng-api--public)
5. [Chi tiết từng API — Admin Section](#5-chi-tiết-từng-api--admin-section)
6. [Chi tiết từng API — Admin Highlights](#6-chi-tiết-từng-api--admin-highlights)
7. [Chi tiết từng API — Admin Timeline](#7-chi-tiết-từng-api--admin-timeline)
8. [Chi tiết từng API — Admin Certificates](#8-chi-tiết-từng-api--admin-certificates)
9. [Chi tiết từng API — Admin Future Goals](#9-chi-tiết-từng-api--admin-future-goals)
10. [Seed data](#10-seed-data)
11. [Cách test](#11-cách-test)
12. [Tích hợp Frontend](#12-tích-hợp-frontend)
13. [Mã lỗi chung](#13-mã-lỗi-chung)
14. [Phụ lục — Tất cả response mẫu](#14-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

```
EDUCATIONAL SECTION (type = 1)
├── 0. Cấu hình Section       → sectionTag, title, divider texts (singleton)
├── 1. Highlights             → 4 stat cards (collection)
├── 2. Timeline               → quá trình học tập (collection)
├── 3. Certificates           → chứng chỉ (collection)
└── 4. Future goals           → mục tiêu tương lai (collection)
```

---

## 2. Quy ước chung

| Rule | Mô tả |
|------|-------|
| `type` | Query/body: bắt buộc, integer ≥ 1 |
| `isActive` | Form Add/Edit không gửi — dùng `PATCH .../status` |
| Public | Chỉ trả items `isActive=true`, sort `sortOrder` ASC |
| Create | `isActive` mặc định `true` |
| Delete | Soft delete |

### Response envelope

Mọi endpoint trả về `ApiResponse<T>` — xem chi tiết tại [`doc/auth.md` §2](auth.md#2-response-envelope-chung).

| Field | Mô tả |
|-------|-------|
| `success` | `true` / `false` |
| `message` | Thông báo (vd `"Success"`, `"Đã xóa highlight"`) |
| `data` | Payload — bỏ qua khi `null` |
| `timestamp` | ISO-8601 |
| `error` | Tên enum khi lỗi, vd `"NOT_FOUND"`, `"BAD_REQUEST"` |

> **Response mẫu đầy đủ (success + error):** [Phụ lục §14](#14-phụ-lục--tất-cả-response-mẫu).

---

## 3. Shared DTO types

### `SectionConfigResponse` / `SectionConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `sectionTag` | `string` | ✅ | `@NotBlank` | Tag, vd `"My Path"` |
| `titleAccent` | `string` | ✅ | `@NotBlank` | Accent, vd `"EDUCATIONAL"` |
| `titleText` | `string` | ✅ | `@NotBlank` | Text, vd `"BACKGROUND"` |
| `subtitle` | `string` | ✅ | `@NotBlank` | Mô tả section |
| `certificatesDividerText` | `string` | ✅ | `@NotBlank` | Divider trước certificates |
| `certificatesSubTitle` | `string` | ✅ | `@NotBlank` | Subtitle certificates |
| `futureGoalsDividerText` | `string` | ✅ | `@NotBlank` | Divider trước future goals |
| `futureGoalsSubTitle` | `string` | ✅ | `@NotBlank` | Subtitle future goals |

### `HighlightResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID highlight |
| `type` | `int` | Mã section |
| `icon` | `string` | Emoji/icon, vd `"🔗"` |
| `valueNumber` | `int` | Số liệu, vd `100` |
| `valueSuffix` | `string` \| `null` | Hậu tố, vd `"+"` |
| `label` | `string` | Nhãn, vd `"REST APIs Built"` |
| `sortOrder` | `int` | Thứ tự |
| `isActive` | `boolean` | Trạng thái |

### `HighlightCreateRequest` / `HighlightUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `icon` | ✅ | `@NotBlank` | Icon |
| `valueNumber` | ✅ | `@NotNull` | Số liệu |
| `valueSuffix` | ❌ | — | Hậu tố |
| `label` | ✅ | `@NotBlank` | Nhãn |
| `sortOrder` | ✅ | `@NotNull` | Thứ tự |

### `TimelineResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID timeline item |
| `type` | `int` | Mã section |
| `icon` | `string` | Icon, vd `"🎓"` |
| `institutionName` | `string` | Tên trường/cơ quan |
| `courseName` | `string` | Tên khóa học/vị trí |
| `year` | `string` | Năm, vd `"2021"` |
| `description` | `string` | Mô tả |
| `technologies` | `string[]` | Mảng công nghệ, vd `["Java","Spring Boot"]` |
| `sortOrder` | `int` | Thứ tự |
| `isActive` | `boolean` | Trạng thái |

### `TimelineCreateRequest` / `TimelineUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `icon` | ✅ | `@NotBlank` | Icon |
| `institutionName` | ✅ | `@NotBlank` | Tên trường |
| `courseName` | ✅ | `@NotBlank` | Tên khóa |
| `year` | ✅ | `@NotBlank` | Năm |
| `description` | ✅ | `@NotBlank` | Mô tả |
| `technologies` | ✅ | `@NotEmpty` `List<string>` | Công nghệ học |
| `sortOrder` | ✅ | `@NotNull` | Thứ tự |

### `CertificateResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID chứng chỉ |
| `type` | `int` | Mã section |
| `icon` | `string` | Icon, vd `"🏆"` |
| `name` | `string` | Tên chứng chỉ |
| `provider` | `string` | Nhà cung cấp, vd `"Oracle"` |
| `year` | `string` | Năm |
| `badge` | `string` | Level/badge, vd `"Associate"` |
| `sortOrder` | `int` | Thứ tự |
| `isActive` | `boolean` | Trạng thái |

### `CertificateCreateRequest` / `CertificateUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `icon` | ✅ | `@NotBlank` | Icon |
| `name` | ✅ | `@NotBlank` | Tên |
| `provider` | ✅ | `@NotBlank` | Nhà cung cấp |
| `year` | ✅ | `@NotBlank` | Năm |
| `badge` | ✅ | `@NotBlank` | Badge |
| `sortOrder` | ✅ | `@NotNull` | Thứ tự |

### `FutureGoalResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `id` | `string` (UUID) | ID mục tiêu |
| `type` | `int` | Mã section |
| `icon` | `string` | Icon, vd `"☁️"` |
| `title` | `string` | Tiêu đề mục tiêu |
| `description` | `string` | Mô tả ngắn |
| `sortOrder` | `int` | Thứ tự |
| `isActive` | `boolean` | Trạng thái |

### `FutureGoalCreateRequest` / `FutureGoalUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `icon` | ✅ | `@NotBlank` | Icon |
| `title` | ✅ | `@NotBlank` | Tiêu đề |
| `description` | ✅ | `@NotBlank` | Mô tả |
| `sortOrder` | ✅ | `@NotNull` | Thứ tự |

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
| `highlights` | `HighlightResponse[]` | Chỉ active |
| `timeline` | `TimelineResponse[]` | Chỉ active |
| `certificates` | `CertificateResponse[]` | Chỉ active |
| `futureGoals` | `FutureGoalResponse[]` | Chỉ active |

---

## 4. Chi tiết từng API — Public

> **Response mẫu đầy đủ:** [Phụ lục §14.1](#141-get-apipubliceducational)

### `GET /api/public/educational`

| | |
|---|---|
| **Auth** | Không cần |
| **Query** | `type` (bắt buộc, integer ≥ 1) |
| **Response** | `PublicAggregateResponse` |
| **HTTP success** | `200` |

Chỉ trả items `isActive=true`, sort `sortOrder` ASC. Gọi `getSection(type)` nên **404** nếu chưa có section config cho `type`.

#### Lỗi thường gặp

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu query `type` |
| `400` | `BAD_REQUEST` | `type` < 1 |
| `404` | `NOT_FOUND` | Không có `EducationalSectionConfig` cho `type` |

---

## 5. Chi tiết từng API — Admin Section

> Tất cả admin endpoints yêu cầu `Authorization: Bearer {token}` + role `ADMIN`.

> **Response mẫu:** [§14.2](#142-getapadmineducationalsection) · [§14.3](#143-putapadmineducationalsection)

### `GET /api/admin/educational/section`

| Query | `type` (bắt buộc) |
| Response | `SectionConfigResponse` |
| HTTP success | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` |
| `401` | `AUTH_UNAUTHORIZED` | Thiếu/invalid JWT |
| `403` | `FORBIDDEN` | Không có role ADMIN |
| `404` | `NOT_FOUND` | `"EducationalSectionConfig with type [X] not found"` |

### `PUT /api/admin/educational/section`

| Body | `SectionConfigRequest` |
| Response | `SectionConfigResponse` (upsert — tạo mới nếu chưa có) |
| HTTP success | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` trong body |
| `422` | `VALIDATION_FAILED` | Thiếu field bắt buộc (`sectionTag`, `titleAccent`...) |
| `401` | `AUTH_UNAUTHORIZED` | Thiếu/invalid JWT |
| `403` | `FORBIDDEN` | Không có role ADMIN |

---

## 6. Chi tiết từng API — Admin Highlights

Base: `/api/admin/educational/highlights`

> **Response mẫu:** [§14.4](#144-highlights)

| Method | Path | Body | Response | HTTP |
|--------|------|------|----------|------|
| `GET` | `?type=` | — | `HighlightResponse[]` | `200` |
| `POST` | `/` | `HighlightCreateRequest` | `HighlightResponse` | `201` |
| `PUT` | `/{id}` | `HighlightUpdateRequest` | `HighlightResponse` | `200` |
| `DELETE` | `/{id}?type=` | — | message only | `200` |
| `PATCH` | `/{id}/status` | `StatusRequest` | `HighlightResponse` | `200` |

| HTTP | Enum | Khi nào (áp dụng GET/PUT/DELETE/PATCH) |
|------|------|----------------------------------------|
| `400` | `BAD_REQUEST` | Thiếu query `type` hoặc `type` < 1 |
| `404` | `NOT_FOUND` | `"EducationalHighlight with id [uuid] not found"` |
| `422` | `VALIDATION_FAILED` | Body thiếu/sai field (POST/PUT/PATCH) |
| `401` | `AUTH_UNAUTHORIZED` | Thiếu/invalid JWT |
| `403` | `FORBIDDEN` | Không có role ADMIN |

---

## 7. Chi tiết từng API — Admin Timeline

Base: `/api/admin/educational/timeline`

> **Response mẫu:** [§14.5](#145-timeline)

| Method | Path | Body | Response | HTTP |
|--------|------|------|----------|------|
| `GET` | `?type=` | — | `TimelineResponse[]` | `200` |
| `POST` | `/` | `TimelineCreateRequest` | `TimelineResponse` | `201` |
| `PUT` | `/{id}` | `TimelineUpdateRequest` | `TimelineResponse` | `200` |
| `DELETE` | `/{id}?type=` | — | message only | `200` |
| `PATCH` | `/{id}/status` | `StatusRequest` | `TimelineResponse` | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `404` | `NOT_FOUND` | `"EducationalTimelineItem with id [uuid] not found"` |
| *(còn lại)* | | Giống [§6 Highlights](#6-chi-tiết-từng-api--admin-highlights) |

---

## 8. Chi tiết từng API — Admin Certificates

Base: `/api/admin/educational/certificates`

> **Response mẫu:** [§14.6](#146-certificates)

| Method | Path | Body | Response | HTTP |
|--------|------|------|----------|------|
| `GET` | `?type=` | — | `CertificateResponse[]` | `200` |
| `POST` | `/` | `CertificateCreateRequest` | `CertificateResponse` | `201` |
| `PUT` | `/{id}` | `CertificateUpdateRequest` | `CertificateResponse` | `200` |
| `DELETE` | `/{id}?type=` | — | message only | `200` |
| `PATCH` | `/{id}/status` | `StatusRequest` | `CertificateResponse` | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `404` | `NOT_FOUND` | `"EducationalCertificate with id [uuid] not found"` |
| *(còn lại)* | | Giống [§6 Highlights](#6-chi-tiết-từng-api--admin-highlights) |

---

## 9. Chi tiết từng API — Admin Future Goals

Base: `/api/admin/educational/future-goals`

> **Response mẫu:** [§14.7](#147-future-goals)

| Method | Path | Body | Response | HTTP |
|--------|------|------|----------|------|
| `GET` | `?type=` | — | `FutureGoalResponse[]` | `200` |
| `POST` | `/` | `FutureGoalCreateRequest` | `FutureGoalResponse` | `201` |
| `PUT` | `/{id}` | `FutureGoalUpdateRequest` | `FutureGoalResponse` | `200` |
| `DELETE` | `/{id}?type=` | — | message only | `200` |
| `PATCH` | `/{id}/status` | `StatusRequest` | `FutureGoalResponse` | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `404` | `NOT_FOUND` | `"EducationalFutureGoal with id [uuid] not found"` |
| *(còn lại)* | | Giống [§6 Highlights](#6-chi-tiết-từng-api--admin-highlights) |

---

## 10. Seed data

`EducationalDataSeeder` (`@Order(30)`): 1 section, 4 highlights, 5 timeline, 6 certificates, 5 future goals.

---

## 11. Cách test

```bash
curl "http://localhost:8080/api/public/educational?type=1"

curl "http://localhost:8080/api/admin/educational/highlights?type=1" \
  -H "Authorization: Bearer <token>"
```

---

## 12. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `EDUCATIONAL_PUBLIC` | `GET /api/public/educational?type=1` |
| `EDUCATIONAL_SECTION` | `GET/PUT /api/admin/educational/section` |
| `EDUCATIONAL_HIGHLIGHTS` | CRUD `/api/admin/educational/highlights` |
| `EDUCATIONAL_TIMELINE` | CRUD `/api/admin/educational/timeline` |
| `EDUCATIONAL_CERTIFICATES` | CRUD `/api/admin/educational/certificates` |
| `EDUCATIONAL_FUTURE_GOALS` | CRUD `/api/admin/educational/future-goals` |

---

## 13. Mã lỗi chung

| Enum `error` | HTTP | Khi nào (Educational) |
|--------------|------|------------------------|
| `BAD_REQUEST` | 400 | Thiếu query `type`, `type` < 1, JSON malformed |
| `AUTH_UNAUTHORIZED` | 401 | Admin endpoint không có JWT hợp lệ |
| `FORBIDDEN` | 403 | JWT hợp lệ nhưng không có role `ADMIN` |
| `NOT_FOUND` | 404 | Section/item không tồn tại hoặc đã soft-delete |
| `VALIDATION_FAILED` | 422 | `@Valid` body thất bại (POST/PUT/PATCH) |

---

## 14. Phụ lục — Tất cả response mẫu

> Tổng hợp response của **22 endpoint** (1 public + 21 admin). Dữ liệu mẫu dựa trên `EducationalDataSeeder` (`type=1`).

### 14.1 `GET /api/public/educational`

#### `200` — Thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "My Path",
      "titleAccent": "EDUCATIONAL",
      "titleText": "BACKGROUND",
      "subtitle": "Learning, Working and Growing - From education to professional achievements.",
      "certificatesDividerText": "Certifications & Achievements",
      "certificatesSubTitle": "Professional Certificates",
      "futureGoalsDividerText": "Future Goals",
      "futureGoalsSubTitle": "Future Goals"
    },
    "highlights": [
      {
        "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
        "type": 1,
        "icon": "🔗",
        "valueNumber": 100,
        "valueSuffix": "+",
        "label": "REST APIs Built",
        "sortOrder": 1,
        "isActive": true
      },
      {
        "id": "b2c3d4e5-f6a7-8901-bcde-f12345678901",
        "type": 1,
        "icon": "📦",
        "valueNumber": 10,
        "valueSuffix": "+",
        "label": "Projects Completed",
        "sortOrder": 2,
        "isActive": true
      }
    ],
    "timeline": [
      {
        "id": "c3d4e5f6-a7b8-9012-cdef-123456789012",
        "type": 1,
        "icon": "🎓",
        "institutionName": "Started Computer Science",
        "courseName": "University Education",
        "year": "2021",
        "description": "Began studying Information Technology at university. Learned programming fundamentals, data structures, and algorithms.",
        "technologies": ["C", "C++", "Java", "SQL"],
        "sortOrder": 1,
        "isActive": true
      }
    ],
    "certificates": [
      {
        "id": "d4e5f6a7-b8c9-0123-def0-234567890123",
        "type": 1,
        "icon": "🏆",
        "name": "Oracle Database",
        "provider": "Oracle Corporation",
        "year": "2024",
        "badge": "Associate",
        "sortOrder": 1,
        "isActive": true
      }
    ],
    "futureGoals": [
      {
        "id": "e5f6a7b8-c9d0-1234-ef01-345678901234",
        "type": 1,
        "icon": "☁️",
        "title": "Cloud Architecture",
        "description": "AWS, Azure, GCP expertise",
        "sortOrder": 1,
        "isActive": true
      }
    ]
  },
  "timestamp": "2026-07-16T04:00:00Z"
}
```

> Public chỉ trả items `isActive=true`. Mảng có thể rỗng `[]` nếu chưa có item active.

#### `400` — Thiếu query `type`

```json
{
  "success": false,
  "message": "Required parameter 'type' is missing",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:00:01Z"
}
```

#### `400` — `type` không hợp lệ

```json
{
  "success": false,
  "message": "Field type must be a positive integer",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:00:02Z"
}
```

#### `404` — Section chưa tồn tại

```json
{
  "success": false,
  "message": "EducationalSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:00:03Z"
}
```

---

### 14.2 `GET /api/admin/educational/section`

#### `200` — Thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "sectionTag": "My Path",
    "titleAccent": "EDUCATIONAL",
    "titleText": "BACKGROUND",
    "subtitle": "Learning, Working and Growing - From education to professional achievements.",
    "certificatesDividerText": "Certifications & Achievements",
    "certificatesSubTitle": "Professional Certificates",
    "futureGoalsDividerText": "Future Goals",
    "futureGoalsSubTitle": "Future Goals"
  },
  "timestamp": "2026-07-16T04:05:00Z"
}
```

#### `404` — Section không tồn tại

```json
{
  "success": false,
  "message": "EducationalSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:05:01Z"
}
```

#### `401` — Thiếu JWT

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-16T04:05:02Z"
}
```

---

### 14.3 `PUT /api/admin/educational/section`

#### Request mẫu

```json
{
  "type": 1,
  "sectionTag": "My Path",
  "titleAccent": "EDUCATIONAL",
  "titleText": "BACKGROUND",
  "subtitle": "Learning, Working and Growing - From education to professional achievements.",
  "certificatesDividerText": "Certifications & Achievements",
  "certificatesSubTitle": "Professional Certificates",
  "futureGoalsDividerText": "Future Goals",
  "futureGoalsSubTitle": "Future Goals"
}
```

#### `200` — Upsert thành công

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "sectionTag": "My Path",
    "titleAccent": "EDUCATIONAL",
    "titleText": "BACKGROUND",
    "subtitle": "Learning, Working and Growing - From education to professional achievements.",
    "certificatesDividerText": "Certifications & Achievements",
    "certificatesSubTitle": "Professional Certificates",
    "futureGoalsDividerText": "Future Goals",
    "futureGoalsSubTitle": "Future Goals"
  },
  "timestamp": "2026-07-16T04:06:00Z"
}
```

#### `422` — Validation thất bại

```json
{
  "success": false,
  "message": "Validation failed for 2 field(s)",
  "data": {
    "sectionTag": "must not be blank",
    "titleAccent": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-16T04:06:01Z"
}
```

---

### 14.4 Highlights

#### `GET /api/admin/educational/highlights?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "type": 1,
      "icon": "🔗",
      "valueNumber": 100,
      "valueSuffix": "+",
      "label": "REST APIs Built",
      "sortOrder": 1,
      "isActive": true
    },
    {
      "id": "b2c3d4e5-f6a7-8901-bcde-f12345678901",
      "type": 1,
      "icon": "📦",
      "valueNumber": 10,
      "valueSuffix": "+",
      "label": "Projects Completed",
      "sortOrder": 2,
      "isActive": false
    }
  ],
  "timestamp": "2026-07-16T04:10:00Z"
}
```

> Admin GET gồm cả item `isActive=false` (khác public).

#### `POST /api/admin/educational/highlights` — `201`

**Request:**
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

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "type": 1,
    "icon": "🔗",
    "valueNumber": 100,
    "valueSuffix": "+",
    "label": "REST APIs Built",
    "sortOrder": 1,
    "isActive": true
  },
  "timestamp": "2026-07-16T04:10:01Z"
}
```

> `isActive` mặc định `true` khi create — không gửi trong request.

#### `PUT /api/admin/educational/highlights/{id}` — `200`

**Request:** cùng shape `HighlightUpdateRequest` (giống create).

**Response:** `HighlightResponse` object đã cập nhật (cùng shape POST).

#### `DELETE /api/admin/educational/highlights/{id}?type=1` — `200`

```json
{
  "success": true,
  "message": "Đã xóa highlight",
  "timestamp": "2026-07-16T04:10:02Z"
}
```

#### `PATCH /api/admin/educational/highlights/{id}/status` — `200`

**Request:**
```json
{
  "type": 1,
  "isActive": false
}
```

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "type": 1,
    "icon": "🔗",
    "valueNumber": 100,
    "valueSuffix": "+",
    "label": "REST APIs Built",
    "sortOrder": 1,
    "isActive": false
  },
  "timestamp": "2026-07-16T04:10:03Z"
}
```

#### Lỗi chung (Highlights)

**`404` — ID không tồn tại**
```json
{
  "success": false,
  "message": "EducationalHighlight with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:10:04Z"
}
```

**`422` — Validation (POST/PUT)**
```json
{
  "success": false,
  "message": "Validation failed for 1 field(s)",
  "data": {
    "label": "must not be blank"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-16T04:10:05Z"
}
```

---

### 14.5 Timeline

#### `GET /api/admin/educational/timeline?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "c3d4e5f6-a7b8-9012-cdef-123456789012",
      "type": 1,
      "icon": "🎓",
      "institutionName": "Started Computer Science",
      "courseName": "University Education",
      "year": "2021",
      "description": "Began studying Information Technology at university. Learned programming fundamentals, data structures, and algorithms.",
      "technologies": ["C", "C++", "Java", "SQL"],
      "sortOrder": 1,
      "isActive": true
    },
    {
      "id": "f6a7b8c9-d0e1-2345-f012-456789012345",
      "type": 1,
      "icon": "💻",
      "institutionName": "Software Engineer",
      "courseName": "DTMED Company",
      "year": "2025",
      "description": "Joined DTMED as Software Engineer. Working on hospital information systems, building scalable solutions.",
      "technologies": ["Angular", "Spring Boot", "PostgreSQL", "Docker", "Redis"],
      "sortOrder": 5,
      "isActive": true
    }
  ],
  "timestamp": "2026-07-16T04:15:00Z"
}
```

#### `POST /api/admin/educational/timeline` — `201`

**Request:**
```json
{
  "type": 1,
  "icon": "🎓",
  "institutionName": "Started Computer Science",
  "courseName": "University Education",
  "year": "2021",
  "description": "Began studying Information Technology at university.",
  "technologies": ["C", "C++", "Java", "SQL"],
  "sortOrder": 1
}
```

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "c3d4e5f6-a7b8-9012-cdef-123456789012",
    "type": 1,
    "icon": "🎓",
    "institutionName": "Started Computer Science",
    "courseName": "University Education",
    "year": "2021",
    "description": "Began studying Information Technology at university.",
    "technologies": ["C", "C++", "Java", "SQL"],
    "sortOrder": 1,
    "isActive": true
  },
  "timestamp": "2026-07-16T04:15:01Z"
}
```

#### `PUT /api/admin/educational/timeline/{id}` — `200`

Response: `TimelineResponse` object đã cập nhật (cùng shape POST).

#### `DELETE /api/admin/educational/timeline/{id}?type=1` — `200`

```json
{
  "success": true,
  "message": "Đã xóa mục timeline",
  "timestamp": "2026-07-16T04:15:02Z"
}
```

#### `PATCH /api/admin/educational/timeline/{id}/status` — `200`

**Request:**
```json
{ "type": 1, "isActive": false }
```

**Response:** `TimelineResponse` với `isActive` đã cập nhật.

#### Lỗi — Timeline

```json
{
  "success": false,
  "message": "EducationalTimelineItem with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:15:03Z"
}
```

**`422` — `technologies` rỗng**
```json
{
  "success": false,
  "message": "Validation failed for 1 field(s)",
  "data": {
    "technologies": "must not be empty"
  },
  "error": "VALIDATION_FAILED",
  "timestamp": "2026-07-16T04:15:04Z"
}
```

---

### 14.6 Certificates

#### `GET /api/admin/educational/certificates?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "d4e5f6a7-b8c9-0123-def0-234567890123",
      "type": 1,
      "icon": "🏆",
      "name": "Oracle Database",
      "provider": "Oracle Corporation",
      "year": "2024",
      "badge": "Associate",
      "sortOrder": 1,
      "isActive": true
    },
    {
      "id": "a7b8c9d0-e1f2-3456-0123-567890123456",
      "type": 1,
      "icon": "☕",
      "name": "Java Programming",
      "provider": "Oracle",
      "year": "2023",
      "badge": "OCP",
      "sortOrder": 4,
      "isActive": true
    }
  ],
  "timestamp": "2026-07-16T04:20:00Z"
}
```

#### `POST /api/admin/educational/certificates` — `201`

**Request:**
```json
{
  "type": 1,
  "icon": "🏆",
  "name": "Oracle Database",
  "provider": "Oracle Corporation",
  "year": "2024",
  "badge": "Associate",
  "sortOrder": 1
}
```

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "d4e5f6a7-b8c9-0123-def0-234567890123",
    "type": 1,
    "icon": "🏆",
    "name": "Oracle Database",
    "provider": "Oracle Corporation",
    "year": "2024",
    "badge": "Associate",
    "sortOrder": 1,
    "isActive": true
  },
  "timestamp": "2026-07-16T04:20:01Z"
}
```

#### `PUT /api/admin/educational/certificates/{id}` — `200`

Response: `CertificateResponse` object đã cập nhật.

#### `DELETE /api/admin/educational/certificates/{id}?type=1` — `200`

```json
{
  "success": true,
  "message": "Đã xóa certificate",
  "timestamp": "2026-07-16T04:20:02Z"
}
```

#### `PATCH /api/admin/educational/certificates/{id}/status` — `200`

**Request:** `{ "type": 1, "isActive": false }`

**Response:** `CertificateResponse` với `isActive` đã cập nhật.

#### Lỗi — Certificates

```json
{
  "success": false,
  "message": "EducationalCertificate with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:20:03Z"
}
```

---

### 14.7 Future Goals

#### `GET /api/admin/educational/future-goals?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "e5f6a7b8-c9d0-1234-ef01-345678901234",
      "type": 1,
      "icon": "☁️",
      "title": "Cloud Architecture",
      "description": "AWS, Azure, GCP expertise",
      "sortOrder": 1,
      "isActive": true
    },
    {
      "id": "b8c9d0e1-f2a3-4567-1234-678901234567",
      "type": 1,
      "icon": "👑",
      "title": "Tech Leadership",
      "description": "Team lead and mentoring",
      "sortOrder": 5,
      "isActive": true
    }
  ],
  "timestamp": "2026-07-16T04:25:00Z"
}
```

#### `POST /api/admin/educational/future-goals` — `201`

**Request:**
```json
{
  "type": 1,
  "icon": "☁️",
  "title": "Cloud Architecture",
  "description": "AWS, Azure, GCP expertise",
  "sortOrder": 1
}
```

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "id": "e5f6a7b8-c9d0-1234-ef01-345678901234",
    "type": 1,
    "icon": "☁️",
    "title": "Cloud Architecture",
    "description": "AWS, Azure, GCP expertise",
    "sortOrder": 1,
    "isActive": true
  },
  "timestamp": "2026-07-16T04:25:01Z"
}
```

#### `PUT /api/admin/educational/future-goals/{id}` — `200`

Response: `FutureGoalResponse` object đã cập nhật.

#### `DELETE /api/admin/educational/future-goals/{id}?type=1` — `200`

```json
{
  "success": true,
  "message": "Đã xóa future goal",
  "timestamp": "2026-07-16T04:25:02Z"
}
```

#### `PATCH /api/admin/educational/future-goals/{id}/status` — `200`

**Request:** `{ "type": 1, "isActive": false }`

**Response:** `FutureGoalResponse` với `isActive` đã cập nhật.

#### Lỗi — Future Goals

```json
{
  "success": false,
  "message": "EducationalFutureGoal with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:25:03Z"
}
```

---

### 14.8 Lỗi chung Admin (áp dụng mọi endpoint admin)

#### `401` — Thiếu JWT

```json
{
  "success": false,
  "message": "Unauthorized",
  "error": "AUTH_UNAUTHORIZED",
  "timestamp": "2026-07-16T04:30:00Z"
}
```

#### `403` — Không có role ADMIN

```json
{
  "success": false,
  "message": "Access denied",
  "error": "FORBIDDEN",
  "timestamp": "2026-07-16T04:30:01Z"
}
```

#### `400` — Thiếu query `type`

```json
{
  "success": false,
  "message": "Required parameter 'type' is missing",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:30:02Z"
}
```

#### `400` — JSON malformed

```json
{
  "success": false,
  "message": "Malformed JSON request body",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:30:03Z"
}
```

---

### Mục đích từng field (Public aggregate)

| Field | Mục đích / Dùng để làm gì |
|-------|---------------------------|
| `data.section.sectionTag` | Tag nhỏ phía trên tiêu đề section (`#career`) |
| `data.section.titleAccent` / `titleText` | Tiêu đề section — phần accent + phần thường |
| `data.section.subtitle` | Mô tả ngắn dưới tiêu đề |
| `data.section.certificatesDividerText` | Tiêu đề divider trước block certificates |
| `data.section.certificatesSubTitle` | Subtitle block certificates |
| `data.section.futureGoalsDividerText` | Tiêu đề divider trước future goals |
| `data.section.futureGoalsSubTitle` | Subtitle block future goals |
| `data.highlights[]` | Stat cards count-up đầu section |
| `data.highlights[].valueNumber` / `valueSuffix` / `label` | Số + hậu tố + nhãn stat card |
| `data.timeline[]` | Timeline học tập / quá trình phát triển |
| `data.timeline[].institutionName` | Tên trường/cơ quan |
| `data.timeline[].courseName` | Tên khóa/ngành |
| `data.timeline[].technologies` | Badge công nghệ học được |
| `data.certificates[]` | Grid/list chứng chỉ |
| `data.certificates[].badge` | Level chứng chỉ (Associate, OCP...) |
| `data.futureGoals[]` | Card mục tiêu tương lai |
| `data.futureGoals[].title` / `description` | Tiêu đề + mô tả mục tiêu |
| `data[].id` (admin) | Khóa CRUD trên bảng admin |
| `data[].isActive` (admin) | Badge trạng thái; toggle qua PATCH `/status` |
| `data[].sortOrder` | Thứ tự hiển thị / sắp xếp bảng admin |

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error) cho tất cả Educational API*
