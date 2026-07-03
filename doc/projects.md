# PROJECTS — Tài liệu Backend API

Tài liệu module **Featured Projects** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/projects.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.projects` |
| Anchor Home | `#projects` |
| Section type | **`1`** |
| Base admin | `/api/admin/projects/*` |
| Base public | `/api/public/projects?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

> Endpoint thực tế: `/api/admin/projects` (FE `PROJECTS_*` constants). Doc FE cũ ghi `/api/featured-projects` — đã deprecated.

---

## Tổng quan

```
PROJECTS SECTION (type = 1)
├── 0. Cấu hình Section       → singleton
├── 1. Bộ lọc                 → ProjectFilterItem[] (key `all` không xóa được)
└── 2. Dự án                  → FeaturedProject[] (nested JSON)
```

**Public aggregate** — section + filters + projects (chỉ `isActive = true`).

---

## Cấu trúc file

```
com.portfolio.module.projects/
├── ProjectsConstants / ProjectsTypeValidator
├── ProjectsService
├── ProjectsAdminController / ProjectsPublicController
├── ProjectsDataSeeder (@Order(60))
├── domain/
│   ├── ProjectsSectionConfig
│   ├── ProjectsFilter
│   ├── ProjectsItem
│   └── *Repository
└── dto/ ProjectsDto + ProjectsMapper
```

---

## Database

| Bảng | Mô tả |
|------|-------|
| `projects_section_configs` | Singleton |
| `projects_filters` | Filter bar (`filter_key`, `label`, `sort_order`) |
| `projects_items` | Featured projects + JSONB nested fields |

JSONB fields trên `projects_items`: `technologies`, `statistics`, `responsibilities`, `features`, `achievements`.

---

## Endpoints

### Public

| Method | Endpoint |
|--------|----------|
| GET | `/api/public/projects?type=1` |

### Admin — Section

| Method | Endpoint |
|--------|----------|
| GET | `/api/admin/projects/section?type=1` |
| PUT | `/api/admin/projects/section` |

### Admin — Filters

CRUD + `PATCH /filters/{id}/status`

### Admin — Projects

| Method | Endpoint |
|--------|----------|
| GET | `/api/admin/projects/projects?type=1` |
| GET | `/api/admin/projects/projects?type=1&active=true` |
| POST | `/api/admin/projects/projects` |
| PUT | `/api/admin/projects/projects/{id}` |
| DELETE | `/api/admin/projects/projects/{id}?type=1` |
| PATCH | `/api/admin/projects/projects/{id}/status` |
| PATCH | `/api/admin/projects/projects/{id}/featured` |

---

## Public response

```json
{
  "success": true,
  "data": {
    "type": 1,
    "section": { "type": 1, "sectionTag": "My Work", "titleAccent": "FEATURED", "titleText": "PROJECTS", "subtitle": "..." },
    "filters": [{ "id": "uuid", "type": 1, "key": "all", "label": "All", "sortOrder": 1 }],
    "projects": [{
      "id": "uuid", "type": 1, "name": "Hospital Information System",
      "technologies": [{ "name": "Angular", "category": "frontend" }],
      "status": "completed", "isFeatured": true, "sortOrder": 1
    }]
  }
}
```

Public **không trả** `isActive`, `longDescription`, `image`, `achievements`.

---

## Validation

| Field | Rule |
|-------|------|
| Filter `key` | lowercase, unique, không xóa `all` |
| Project `status` | `completed`, `in-progress`, `private`, `open-source` |
| Tech `category` | `frontend`, `backend`, `database`, `devops` |
| Project `name` | 3–120 ký tự |
| Project `description` | 10–500 ký tự |
| `technologies` | max 20 items |
| `teamSize` | 1–100 |

---

## Seed data

`ProjectsDataSeeder` — 1 section, 6 filters, 6 projects (khớp `featured-projects.model.ts`).

---

## Cách test

```bash
curl "http://localhost:8080/api/public/projects?type=1"

curl "http://localhost:8080/api/admin/projects/projects?type=1" \
  -H "Authorization: Bearer <token>"
```

Swagger: **Projects Admin** / **Projects Public**

---

## Checklist

- [x] `GET /api/public/projects?type=1`
- [x] Section GET/PUT
- [x] CRUD filters + PATCH status (protect `all`)
- [x] CRUD projects + PATCH status + PATCH featured
- [x] Nested JSON fields
- [x] Validate `type = 1`
- [x] Seed data

---

*Cập nhật: 2026-07-03 — Phase Projects API hoàn thành*
