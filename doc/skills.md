# SKILLS — Tài liệu Backend API

Tài liệu module **Tech Stack (Skills)** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/skills.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.skills` |
| Anchor Home | `#skills` |
| Section type mặc định | **`1`** |
| Base admin | `/api/admin/skills/*` |
| Base public | `/api/public/skills?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Quy ước chung](#2-quy-ước-chung)
3. [Shared DTO types](#3-shared-dto-types)
4. [Chi tiết từng API — Public](#4-chi-tiết-từng-api--public)
5. [Chi tiết từng API — Admin Section](#5-chi-tiết-từng-api--admin-section)
6. [Chi tiết từng API — Admin Statistics](#6-chi-tiết-từng-api--admin-statistics)
7. [Chi tiết từng API — Admin Categories](#7-chi-tiết-từng-api--admin-categories)
8. [Chi tiết từng API — Admin Skills](#8-chi-tiết-từng-api--admin-skills)
9. [Seed data](#9-seed-data)
10. [Cách test](#10-cách-test)
11. [Tích hợp Frontend](#11-tích-hợp-frontend)
12. [Mã lỗi chung](#12-mã-lỗi-chung)
13. [Phụ lục — Tất cả response mẫu](#13-phụ-lục--tất-cả-response-mẫu)

---

## 1. Tổng quan

```
SKILLS SECTION (type = 1)
├── 0. Cấu hình Section       → sectionTag, title, subtitle (singleton)
├── 1. Thống kê               → count-up metrics (collection)
├── 2. Danh mục               → Frontend, Backend... (collection)
└── 3. Kỹ năng                → skill + logo trong category (collection)
```

**Public aggregate** trả categories **nested skills** — chỉ category có ≥ 1 skill active mới hiển thị.

**Cascade delete:** Xóa category → soft delete tất cả skills thuộc category đó.

---

## 2. Quy ước chung

### Quy tắc `type`

| Context | Validation |
|---------|------------|
| Query `?type=` | Bắt buộc, integer ≥ 1 |
| Body `type` | `@NotNull`, integer ≥ 1 |
| DELETE query | `?type=` bắt buộc |

### Quy tắc `isActive`

- Form Add/Edit **không gửi** `isActive` — đổi trạng thái qua `PATCH .../status`.
- Tạo mới: `isActive` mặc định `true`.
- Public response: **không trả** `isActive`.

### HTTP status

| Operation | Status |
|-----------|--------|
| GET, PUT, PATCH, DELETE | `200` |
| POST | `201` |

### Response envelope

Mọi endpoint trả về `ApiResponse<T>` — xem [`doc/auth.md` §2](auth.md#2-response-envelope-chung).

> **Response mẫu đầy đủ:** [Phụ lục §13](#13-phụ-lục--tất-cả-response-mẫu).

---

## 3. Shared DTO types

### `SectionConfigResponse` / `SectionConfigRequest`

| Field | Type | Bắt buộc (request) | Validation | Mô tả |
|-------|------|:------------------:|------------|-------|
| `type` | `int` / `Integer` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `sectionTag` | `string` | ✅ | `@NotBlank`, `@Size(1..100)` | Tag nhỏ phía trên tiêu đề, vd `"What I Know"` |
| `titleAccent` | `string` | ✅ | `@NotBlank`, `@Size(1..100)` | Phần accent tiêu đề, vd `"TECH"` |
| `titleText` | `string` | ✅ | `@NotBlank`, `@Size(1..100)` | Phần text tiêu đề, vd `"STACK"` |
| `subtitle` | `string` | ❌ | `@Size(max=500)` | Mô tả phụ. `null` → lưu `""` |

### `StatisticResponse` / `StatisticPublicResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID thống kê |
| `type` | `int` | ✅ | Mã section |
| `valueNumber` | `int` | ✅ | Số đếm, vd `15` |
| `valueSuffix` | `string` | ✅ | Hậu tố, vd `"+"` |
| `label` | `string` | ✅ | Nhãn, vd `"Technologies"` |
| `sortOrder` | `int` | ✅ | Thứ tự hiển thị |
| `isActive` | `boolean` | ❌ (admin only) | Trạng thái |

### `StatisticCreateRequest` / `StatisticUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `valueNumber` | ✅ | `@NotNull`, `@Min(0)` | Số đếm |
| `valueSuffix` | ❌ | — | Hậu tố |
| `label` | ✅ | `@NotBlank` | Nhãn |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `CategoryResponse` / `CategoryPublicResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID danh mục |
| `type` | `int` | ✅ | Mã section |
| `name` | `string` | ✅ | Tên danh mục, vd `"Frontend"` |
| `icon` | `string` | ✅ | Emoji/icon, vd `"🎨"` |
| `color` | `string` | ✅ | Màu hex `#RRGGBB` |
| `sortOrder` | `int` | ✅ | Thứ tự |
| `isActive` | `boolean` | ❌ | Trạng thái (admin) |
| `skills` | `SkillPublicResponse[]` | ✅ (public only) | Skills nested, chỉ active |

### `CategoryCreateRequest` / `CategoryUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `name` | ✅ | `@NotBlank`, `@Size(2..50)` | Unique per `type`, không phân biệt hoa thường |
| `icon` | ❌ | — | Emoji/icon |
| `color` | ✅ | `@NotBlank`, regex `^#[0-9A-Fa-f]{6}$` | Màu hex |
| `sortOrder` | ✅ | `@NotNull`, `@Min(1)` | Thứ tự |

### `SkillResponse` / `SkillPublicResponse`

| Field | Type | Public? | Mô tả |
|-------|------|:-------:|-------|
| `id` | `string` (UUID) | ✅ | ID skill |
| `type` | `int` | ✅ | Mã section |
| `categoryId` | `string` (UUID) | ❌ (admin only) | FK danh mục |
| `name` | `string` | ✅ | Tên skill, vd `"Angular"` |
| `logo` | `string` | ✅ | URL logo |
| `level` | `int` | ✅ | Mức độ 0–100 |
| `sortOrder` | `int` | ✅ | Thứ tự trong category |
| `isActive` | `boolean` | ❌ | Trạng thái (admin) |

### `SkillCreateRequest` / `SkillUpdateRequest`

| Field | Bắt buộc | Validation | Mô tả |
|-------|:--------:|------------|-------|
| `type` | ✅ | `@NotNull`, ≥ 1 | Mã section |
| `categoryId` | ✅ | `@NotBlank` | UUID category phải tồn tại, cùng `type` |
| `name` | ✅ | `@NotBlank`, `@Size(1..50)` | Tên skill |
| `logo` | ❌ | — | URL logo |
| `level` | ✅ | `@NotNull`, `@Min(0)`, `@Max(100)` | Mức độ |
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
| `section` | `SectionConfigResponse` | Cấu hình section |
| `statistics` | `StatisticPublicResponse[]` | Chỉ active |
| `categories` | `CategoryPublicResponse[]` | Chỉ category có ≥ 1 skill active |

---

## 4. Chi tiết từng API — Public

> **Response mẫu:** [§13.1](#131-get-apipublicskills)

### `GET /api/public/skills`

| | |
|---|---|
| **Auth** | Không cần |
| **Query** | `type` (bắt buộc, ≥ 1) |
| **Response** | `PublicAggregateResponse` |

| HTTP | Enum | Khi nào |
|------|------|---------|
| `400` | `BAD_REQUEST` | Thiếu/sai `type` |
| `404` | `NOT_FOUND` | Section không tồn tại |

---

## 5. Chi tiết từng API — Admin Section

> **Response mẫu:** [§13.2](#132-section-admin)

### `GET /api/admin/skills/section` | `PUT /api/admin/skills/section`

Upsert section config — pattern giống module khác.

---

## 6. Chi tiết từng API — Admin Statistics

Base: `/api/admin/skills/statistics` — **Response mẫu:** [§13.3](#133-statistics)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=` | `StatisticResponse[]` | `200` |
| `POST` | `/` | `StatisticResponse` | `201` |
| `PUT` | `/{id}` | `StatisticResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `StatisticResponse` | `200` |

DELETE → `"Đã xóa thống kê"`. 404 → `SkillsStatistic with id [uuid] not found`.

---

## 7. Chi tiết từng API — Admin Categories

Base: `/api/admin/skills/categories` — **Response mẫu:** [§13.4](#134-categories)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=` | `CategoryResponse[]` | `200` |
| `POST` | `/` | `CategoryResponse` | `201` |
| `PUT` | `/{id}` | `CategoryResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `CategoryResponse` | `200` |

DELETE → `"Đã xóa danh mục và các kỹ năng liên quan"`. 400 → `Category name already exists: {name}`.

---

## 8. Chi tiết từng API — Admin Skills

Base: `/api/admin/skills/skills` — **Response mẫu:** [§13.5](#135-skills)

| Method | Path | Response | HTTP |
|--------|------|----------|------|
| `GET` | `?type=` | `SkillResponse[]` | `200` |
| `POST` | `/` | `SkillResponse` | `201` |
| `PUT` | `/{id}` | `SkillResponse` | `200` |
| `DELETE` | `/{id}?type=` | message | `200` |
| `PATCH` | `/{id}/status` | `SkillResponse` | `200` |

DELETE → `"Đã xóa kỹ năng"`. 400 → `Category not found: {id}` / `Invalid categoryId: {id}`.

---

## 9. Seed data

`SkillsDataSeeder` (`@Order(50)`): 1 section, 4 statistics, 4 categories, 24 skills.

---

## 10. Cách test

```bash
curl "http://localhost:8080/api/public/skills?type=1"

curl "http://localhost:8080/api/admin/skills/categories?type=1" \
  -H "Authorization: Bearer <token>"
```

---

## 11. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `SKILLS_PUBLIC` | `GET /api/public/skills?type=1` |
| `SKILLS_SECTION` | `GET/PUT /api/admin/skills/section` |
| `SKILLS_STATISTICS` | CRUD `/api/admin/skills/statistics` |
| `SKILLS_CATEGORIES` | CRUD `/api/admin/skills/categories` |
| `SKILLS_ITEMS` | CRUD `/api/admin/skills/skills` |

---

## 12. Mã lỗi chung

| Enum `error` | HTTP | Khi nào |
|--------------|------|---------|
| `BAD_REQUEST` | 400 | Thiếu/sai `type`, category invalid/trùng tên |
| `NOT_FOUND` | 404 | Section/statistic/category/skill không tồn tại |
| `VALIDATION_FAILED` | 422 | Body validation (color hex, level 0–100...) |
| `AUTH_UNAUTHORIZED` / `FORBIDDEN` | 401/403 | JWT / ADMIN |

---

## 13. Phụ lục — Tất cả response mẫu

### 13.1 `GET /api/public/skills`

#### `200`

```json
{
  "success": true,
  "message": "Success",
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "What I Know",
      "titleAccent": "TECH",
      "titleText": "STACK",
      "subtitle": "Technologies I Work With - Building modern, scalable applications with cutting-edge tools."
    },
    "statistics": [
      { "id": "s1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "valueNumber": 15, "valueSuffix": "+", "label": "Technologies", "sortOrder": 1 }
    ],
    "categories": [
      {
        "id": "c1a2b3c4-d5e6-7890-abcd-ef1234567890",
        "type": 1,
        "name": "Frontend",
        "icon": "🎨",
        "color": "#00f5ff",
        "sortOrder": 1,
        "skills": [
          {
            "id": "k1a2b3c4-d5e6-7890-abcd-ef1234567890",
            "type": 1,
            "name": "Angular",
            "logo": "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/angular/angular-original.svg",
            "level": 90,
            "sortOrder": 1
          }
        ]
      }
    ]
  },
  "timestamp": "2026-07-16T04:00:00Z"
}
```

> Public không trả `isActive`, `categoryId`. Categories không có skill active bị loại.

#### `404`

```json
{
  "success": false,
  "message": "SkillsSectionConfig with type [2] not found",
  "error": "NOT_FOUND",
  "timestamp": "2026-07-16T04:00:01Z"
}
```

---

### 13.2 Section Admin

`GET/PUT /api/admin/skills/section` — shape giống `data.section` public.

---

### 13.3 Statistics

#### `GET` — `200` | `POST` — `201`

```json
{
  "success": true,
  "message": "Success",
  "data": [
    { "id": "s1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "valueNumber": 15, "valueSuffix": "+", "label": "Technologies", "sortOrder": 1, "isActive": true }
  ],
  "timestamp": "2026-07-16T04:10:00Z"
}
```

#### `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa thống kê", "timestamp": "2026-07-16T04:10:01Z" }
```

---

### 13.4 Categories

#### `GET` — `200`

```json
{
  "success": true,
  "data": [
    { "id": "c1a2b3c4-d5e6-7890-abcd-ef1234567890", "type": 1, "name": "Frontend", "icon": "🎨", "color": "#00f5ff", "sortOrder": 1, "isActive": true }
  ],
  "timestamp": "2026-07-16T04:15:00Z"
}
```

#### `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa danh mục và các kỹ năng liên quan", "timestamp": "2026-07-16T04:15:01Z" }
```

#### Lỗi trùng tên

```json
{
  "success": false,
  "message": "Category name already exists: Frontend",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:15:02Z"
}
```

---

### 13.5 Skills

#### `GET` — `200` | `POST` — `201`

```json
{
  "success": true,
  "data": [
    {
      "id": "k1a2b3c4-d5e6-7890-abcd-ef1234567890",
      "type": 1,
      "categoryId": "c1a2b3c4-d5e6-7890-abcd-ef1234567890",
      "name": "Angular",
      "logo": "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/angular/angular-original.svg",
      "level": 90,
      "sortOrder": 1,
      "isActive": true
    }
  ],
  "timestamp": "2026-07-16T04:20:00Z"
}
```

#### `DELETE` — `200`

```json
{ "success": true, "message": "Đã xóa kỹ năng", "timestamp": "2026-07-16T04:20:01Z" }
```

#### Lỗi category

```json
{
  "success": false,
  "message": "Category not found: 00000000-0000-0000-0000-000000000000",
  "error": "BAD_REQUEST",
  "timestamp": "2026-07-16T04:20:02Z"
}
```

---

### Mục đích từng field

| Field | Mục đích |
|-------|----------|
| `data.statistics[].valueNumber` / `label` | Count-up metrics đầu section |
| `data.categories[].color` | Màu card category |
| `data.categories[].skills[].level` | Progress bar 0–100 |
| `data[].categoryId` (admin) | Liên kết skill ↔ category |
| `data[].isActive` (admin) | PATCH `/status` |

---

*Cập nhật: 2026-07-16 — Bổ sung đầy đủ response mẫu (success + error)*
