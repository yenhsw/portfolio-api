# PROJECTS — Tài liệu Backend API

Tài liệu module **Featured Projects** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/projects.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.projects` |
| Anchor Home | `#projects` |
| Section type mặc định | **`1`** |
| Base admin | `/api/admin/projects/*` |
| Base public | `/api/public/projects?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Quy ước chung](#2-quy-ước-chung)
3. [Shared DTO types](#3-shared-dto-types)
4. [Chi tiết từng API — Public](#4-chi-tiết-từng-api--public)
5. [Chi tiết từng API — Admin Section](#5-chi-tiết-từng-api--admin-section)
6. [Chi tiết từng API — Admin Filters](#6-chi-tiết-từng-api--admin-filters)
7. [Chi tiết từng API — Admin Projects](#7-chi-tiết-từng-api--admin-projects)
8. [Seed data](#8-seed-data)
9. [Cách test](#9-cách-test)
10. [Tích hợp Frontend](#10-tích-hợp-frontend)
11. [Mã lỗi chung](#11-mã-lỗi-chung)
12. [Phụ lục — Tất cả response mẫu](#12-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

```
PROJECTS SECTION (type = 1)
├── 0. Cấu hình Section       → singleton
├── 1. Bộ lọc                 → ProjectFilterItem[] (key `all` không xóa được)
└── 2. Dự án                  → FeaturedProject[] (nested JSON)
```

**Public aggregate** — section + filters + projects (chỉ `isActive = true`).

**Public không trả:** `isActive`, `longDescription`, `image`, `achievements`.

---

## 2. Quy ước chung

### Quy tắc `type`

Query/body `type`: bắt buộc, integer ≥ 1.

### Quy tắc đặc biệt

| Rule | Mô tả |
|------|-------|
| Filter `key = "all"` | Không được xóa, không đổi key khi update |
| Filter `key` | Lowercase, unique per `type`, regex `^[a-z0-9.-]+$` |
| Project `status` | `completed`, `in-progress`, `private`, `open-source` |
| Tech `category` | `frontend`, `backend`, `database`, `devops` |

### Response envelope

Mọi endpoint trả về `ApiResponse<T>` — xem [`doc/auth.md` §2](auth.md#2-response-envelope-chung).

> **Response mẫu đầy đủ:** [Phụ lục §12](#12-phụ-lục--tất-cả-response-mẫu).

---

## 3. Shared DTO types

### `SectionConfigResponse` / `SectionConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `sectionTag` | `string` | ✅ | `@NotBlank`, `@Size(1..100)` | Tag section, vd `"My Work"` |
| `titleAccent` | `string` | ✅ | `@NotBlank`, `@Size(1..100)` | Accent, vd `"FEATURED"` |
| `titleText` | `string` | ✅ | `@NotBlank`, `@Size(1..100)` | Text, vd `"PROJECTS"` |
| `subtitle` | `string` | ✅ | `@NotBlank`, `@Size(max=500)` | Mô tả phụ |

### `FilterResponse` / `FilterPublicResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID filter |
| `type` | `int` | ✅ | Mã section |
| `key` | `string` | ✅ | Key filter, vd `"all"`, `"frontend"` |
| `label` | `string` | ✅ | Nhãn hiển thị, vd `"All"` |
| `sortOrder` | `int` | ✅ | Thứ tự |
| `isActive` | `boolean` | ❌ | Trạng thái (admin) |

### `FilterCreateRequest` / `FilterUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `key` | ✅ | `@NotBlank`, `@Size(1..50)`, regex `^[a-z0-9.-]+$` | Lưu lowercase |
| `label` | ✅ | `@NotBlank`, `@Size(1..50)` | Nhãn |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `ProjectTechnologyDto`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `name` | ✅ | `@NotBlank` | Tên công nghệ, vd `"Angular"` |
| `category` | ✅ | regex `^(frontend\|backend\|database\|devops)$` | Nhóm công nghệ |

### `ProjectStatisticDto`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `label` | ✅ | `@NotBlank` | Nhãn thống kê |
| `value` | ✅ | `@NotBlank`, `@Size(max=20)` | Giá trị, vd `"50+"` |
| `icon` | ❌ | — | Icon |

### `ProjectResponse` / `ProjectPublicResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID dự án |
| `type` | `int` | ✅ | Mã section |
| `name` | `string` | ✅ | Tên dự án |
| `role` | `string` | ✅ | Vai trò trong dự án |
| `description` | `string` | ✅ | Mô tả ngắn (10–500 ký tự) |
| `longDescription` | `string` | ❌ | Mô tả chi tiết (admin only) |
| `technologies` | `ProjectTechnologyDto[]` | ✅ | Danh sách công nghệ (max 20) |
| `status` | `string` | ✅ | `completed` / `in-progress` / `private` / `open-source` |
| `isFeatured` | `boolean` | ✅ | Nổi bật |
| `isActive` | `boolean` | ❌ | Trạng thái (admin) |
| `image` | `string` | ❌ | URL ảnh (admin only) |
| `demoUrl` | `string` \| `null` | ✅ | URL demo |
| `githubUrl` | `string` \| `null` | ✅ | URL GitHub |
| `statistics` | `ProjectStatisticDto[]` | ✅ | Thống kê dự án |
| `startDate` | `string` | ✅ | Ngày bắt đầu (free text) |
| `endDate` | `string` | ✅ | Ngày kết thúc |
| `responsibilities` | `string[]` | ✅ | Trách nhiệm |
| `features` | `string[]` | ✅ | Tính năng |
| `achievements` | `string[]` | ❌ | Thành tựu (admin only) |
| `teamSize` | `int` | ✅ | Số thành viên (1–100) |
| `duration` | `string` | ✅ | Thời lượng, vd `"6 months"` |
| `sortOrder` | `int` | ✅ | Thứ tự hiển thị |

### `ProjectCreateRequest` / `ProjectUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `name` | ✅ | `@NotBlank`, `@Size(3..120)` | Tên dự án |
| `role` | ✅ | `@NotBlank` | Vai trò |
| `description` | ✅ | `@NotBlank`, `@Size(10..500)` | Mô tả ngắn |
| `longDescription` | ❌ | — | Mô tả dài |
| `technologies` | ✅ | `@NotNull`, `@Size(max=20)`, each `@Valid` | Công nghệ |
| `status` | ✅ | `@NotBlank`, enum values | Trạng thái |
| `isFeatured` | ✅ | `@NotNull` | Nổi bật |
| `image` | ❌ | — | URL ảnh |
| `demoUrl` | ❌ | blank → `null` | URL demo |
| `githubUrl` | ❌ | blank → `null` | URL GitHub |
| `statistics` | ✅ | `@NotNull`, each `@Valid` | Thống kê |
| `startDate` | ✅ | `@NotBlank` | Ngày bắt đầu |
| `endDate` | ✅ | `@NotBlank` | Ngày kết thúc |
| `responsibilities` | ✅ | `@NotNull` | Mảng string |
| `features` | ✅ | `@NotNull` | Mảng string |
| `achievements` | ✅ | `@NotNull` | Mảng string |
| `teamSize` | ✅ | `@NotNull`, `@Min(1)`, `@Max(100)` | Số người |
| `duration` | ✅ | `@NotBlank` | Thời lượng |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `StatusRequest` / `FeaturedRequest`

**StatusRequest:**

| Field | Bắt buộc | Mô tả |
|-------|:--------:|-------|
| `type` | ✅ | Mã section |
| `isActive` | ✅ | Trạng thái |

**FeaturedRequest:**

| Field | Bắt buộc | Mô tả |
|-------|:--------:|-------|
| `type` | ✅ | Mã section |
| `isFeatured` | ✅ | Đánh dấu nổi bật |

### `PublicAggregateResponse`

| Field | Type | Mô tả |
|-------|------|-------|
| `type` | `int` | Mã section |
| `section` | `SectionConfigResponse` | Cấu hình |
| `filters` | `FilterPublicResponse[]` | Chỉ active |
| `projects` | `ProjectPublicResponse[]` | Chỉ active |

---

## 4. Chi tiết từng API — Public

> **Response mẫu:** [§12.1](#121-get-apipublicprojects)

### `GET /api/public/projects`

| | |
|---|---|
| **Auth** | Không cần |
| **Query** | `type` (bắt buộc) |
| **Response** | `PublicAggregateResponse` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` |
| `404` | `NOT_FOUND` | Section không tồn tại |

---

## 5. Chi tiết từng API — Admin Section

> Admin: JWT + role `ADMIN`. **Response mẫu:** [§12.2](#122-section-admin)

### `GET /api/admin/projects/section` | `PUT /api/admin/projects/section`

Giống pattern section các module khác — upsert PUT.

---

## 6. Chi tiết từng API — Admin Filters

Base: `/api/admin/projects/filters` — **Response mẫu:** [§12.3](#123-filters)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=` | `FilterResponse[]` | `200` |
| `POST` | `/` | `FilterResponse` | `201` |
| `PUT` | `/{id}` | `FilterResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `FilterResponse` | `200` |

| HTTP | Message | Khi nào |
|------|---------|---------|
| `400` | `Cannot change key of filter 'all'` | PUT đổi key filter `all` |
| `400` | `Cannot delete filter 'all'` | DELETE filter `all` |
| `400` | `Filter key already exists: {key}` | POST/PUT trùng key |
| `404` | `ProjectsFilter with id [uuid] not found` | ID không tồn tại |

---

## 7. Chi tiết từng API — Admin Projects

Base: `/api/admin/projects/projects` — **Response mẫu:** [§12.4](#124-projects)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=&active=` | `ProjectResponse[]` | `200` |
| `POST` | `/` | `ProjectResponse` | `201` |
| `PUT` | `/{id}` | `ProjectResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `ProjectResponse` | `200` |
| `PATCH` | `/{id}/featured` | `ProjectResponse` | `200` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `404` | `NOT_FOUND` | `ProjectsItem with id [uuid] not found` |
| `422` | `VALIDATION_FAILED` | Body validation |

---

## 8. Seed data

`ProjectsDataSeeder` (`@Order(60)`): 1 section, 6 filters, 6 projects.

---

## 9. Cách test

```bash
curl "http://localhost:8080/api/public/projects?type=1"

curl "http://localhost:8080/api/admin/projects/projects?type=1" \
  -H "Authorization: Bearer <token>"
```

---

## 10. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `PROJECTS_PUBLIC` | `GET /api/public/projects?type=1` |
| `PROJECTS_SECTION` | `GET/PUT /api/admin/projects/section` |
| `PROJECTS_FILTERS` | CRUD `/api/admin/projects/filters` |
| `PROJECTS_ITEMS` | CRUD `/api/admin/projects/projects` |

---

## 11. Mã lỗi chung

| Enum `error` | HTTP | Khi nào |
|--------------|------|---------|
| `BAD_REQUEST` | 400 | Thiếu/sai `type`, filter `all`, trùng key |
| `NOT_FOUND` | 404 | Section/filter/project không tồn tại |
| `VALIDATION_FAILED` | 422 | Body validation |
| `AUTH_UNAUTHORIZED` / `FORBIDDEN` | 401/403 | JWT / ADMIN |

---

## 12. Phụ lục — Tất cả response mẫu

### 12.1 `GET /api/public/projects`

#### `200`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "My Work",
      "titleAccent": "FEATURED",
      "titleText": "PROJECTS",
      "subtitle": "Some projects I have worked on - Showcasing my skills and experience in building scalable applications."
    },
    "filters": [
      { "id": "f1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "key": "all", "label": "All", "sortOrder": 1 }
    ],
    "projects": [
      {
        "id": "p1a2b3c4-d5e6-7890-abcd-ef1234567890",
        "type": 1,
        "name": "Hospital Information System",
        "role": "Software Engineer",
        "description": "Comprehensive hospital management platform with patient records, appointment scheduling, and medical inventory.",
        "technologies": [
          { "name": "Angular", "category": "frontend" },
          { "name": "Spring Boot", "category": "backend" }
        ],
        "status": "completed",
        "isFeatured": true,
        "demoUrl": "https://hospital-demo.com",
        "githubUrl": "https://github.com/yenhs/hospital-system",
        "statistics": [{ "label": "Modules", "value": "15+", "icon": "📦" }],
        "startDate": "Jan 2025",
        "endDate": "Present",
        "responsibilities": ["Design and implement RESTful APIs"],
        "features": ["Patient management with history tracking"],
        "teamSize": 5,
        "duration": "6+ months",
        "sortOrder": 1
      }
    ]
  },
  "timestamp": "2026-07-16T04:00:00Z"
}
```

> Public **không** trả: `isActive`, `longDescription`, `image`, `achievements`.

#### `404`

```json
{
  "success": false,
  "message": "ProjectsSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:00:01Z"
}
```

---

### 12.2 Section Admin

`GET/PUT /api/admin/projects/section` — cùng pattern section config (xem public `data.section`).

---

### 12.3 Filters

#### `GET /api/admin/projects/filters?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    { "id": "f1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "key": "all", "label": "All", "sortOrder": 1, "isActive": true }
  ],
  "timestamp": "2026-07-16T04:10:00Z"
}
```

#### `POST` — `201` | `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa bộ lọc", "timestamp": "2026-07-16T04:10:01Z" }
```

#### Lỗi filter `all`

```json
{
  "success": false,
  "message": "Cannot delete filter 'all'",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:10:02Z"
}
```

---

### 12.4 Projects

#### `GET /api/admin/projects/projects?type=1` — `200`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    {
      "id": "p1a2b3c4-d5e6-7890-abcd-ef1234567890",
      "type": 1,
      "name": "Hospital Information System",
      "role": "Software Engineer",
      "description": "Comprehensive hospital management platform...",
      "longDescription": "A full-stack hospital management system designed to streamline healthcare operations.",
      "technologies": [{ "name": "Angular", "category": "frontend" }],
      "status": "completed",
      "isFeatured": true,
      "isActive": true,
      "image": "/assets/projects/hospital.jpg",
      "demoUrl": "https://hospital-demo.com",
      "githubUrl": "https://github.com/yenhs/hospital-system",
      "statistics": [{ "label": "REST APIs", "value": "50+", "icon": "🔗" }],
      "startDate": "Jan 2025",
      "endDate": "Present",
      "responsibilities": ["Design and implement RESTful APIs"],
      "features": ["Patient management with history tracking"],
      "achievements": ["Reduced processing time by 40%"],
      "teamSize": 5,
      "duration": "6+ months",
      "sortOrder": 1
    }
  ],
  "timestamp": "2026-07-16T04:15:00Z"
}
```

#### `POST` — `201` | `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa dự án", "timestamp": "2026-07-16T04:15:01Z" }
```

#### `PATCH /{id}/featured` — `200`

**Request:** `{ "type": 1, "isFeatured": true }`

**Response:** `ProjectResponse` với `isFeatured` cập nhật.

#### Lỗi

```json
{
  "success": false,
  "message": "ProjectsItem with id [00000000-0000-0000-0000-000000000000] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:15:02Z"
}
```

---

### Mục đích từng field

| Field | Mục đích |
|-------|----------|
| `data.filters[].key` | Value filter bar FE |
| `data.projects[].technologies[].category` | Match filter key |
| `data.projects[].status` | Badge trạng thái |
| `data[].longDescription` / `image` / `achievements` | Admin only |
| `data[].isFeatured` | PATCH `/featured` |

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error)*
