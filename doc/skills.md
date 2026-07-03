# SKILLS — Tài liệu Backend API

Tài liệu module **Tech Stack (Skills)** cho **portfolio-api**, đồng bộ với FE tại `portfolio-fe/doc/skills.md`.

| Thuộc tính | Giá trị |
|------------|---------|
| Module | `com.portfolio.module.skills` |
| Anchor Home | `#skills` |
| Section type | **`1`** (Skills) |
| Base admin | `/api/admin/skills/*` |
| Base public | `/api/public/skills?type=1` |
| Auth admin | Bearer JWT + role `ADMIN` |
| Auth public | Không cần token |

---

## Mục lục

1. [Tổng quan](#1-tổng-quan)
2. [Cấu trúc file](#2-cấu-trúc-file)
3. [Database](#3-database)
4. [Quy tắc `type`](#4-quy-tắc-type)
5. [Danh sách endpoint](#5-danh-sách-endpoint)
6. [Chi tiết request/response](#6-chi-tiết-requestresponse)
7. [Seed data](#7-seed-data)
8. [Cách test](#8-cách-test)
9. [Tích hợp Frontend](#9-tích-hợp-frontend)

---

## 1. Tổng quan

Section Tech Stack gồm **4 nhóm dữ liệu**:

```
SKILLS SECTION (type = 1, path /api/admin/skills)
├── 0. Cấu hình Section       → sectionTag, title, subtitle (singleton)
├── 1. Thống kê               → count-up metrics (collection)
├── 2. Danh mục               → Frontend, Backend... (collection)
└── 3. Kỹ năng                → skill + logo trong category (collection)
```

**Public aggregate** trả categories **nested skills** — chỉ category có ≥ 1 skill active mới hiển thị.

**Cascade delete:** Xóa category → soft delete tất cả skills thuộc category đó.

---

## 2. Cấu trúc file

```
src/main/java/com/portfolio/module/skills/
├── SkillsConstants.java
├── SkillsTypeValidator.java
├── SkillsService.java
├── SkillsAdminController.java
├── SkillsPublicController.java
├── SkillsDataSeeder.java          (@Order(50))
├── domain/
│   ├── SkillsSectionConfig.java
│   ├── SkillsStatistic.java
│   ├── SkillsCategory.java
│   ├── SkillsItem.java
│   └── *Repository.java
└── dto/
    ├── SkillsDto.java
    └── SkillsMapper.java
```

---

## 3. Database

| Entity | Bảng | Loại |
|--------|------|------|
| `SkillsSectionConfig` | `skills_section_configs` | Singleton |
| `SkillsStatistic` | `skills_statistics` | Collection |
| `SkillsCategory` | `skills_categories` | Collection |
| `SkillsItem` | `skills_items` | Collection (FK `category_id`) |

**Category name** unique trong section (case-insensitive).

---

## 4. Quy tắc `type`

| HTTP Method | Cách truyền |
|-------------|-------------|
| GET | Query `?type=1` |
| POST / PUT / PATCH | Body `"type": 1` |
| DELETE | Query `?type=1` |

Form Add/Edit **không gửi** `isActive` — đổi trạng thái qua `PATCH .../status`.

---

## 5. Danh sách endpoint

### Public

| Method | Endpoint |
|--------|----------|
| GET | `/api/public/skills?type=1` |

### Admin — Section

| Method | Endpoint |
|--------|----------|
| GET | `/api/admin/skills/section?type=1` |
| PUT | `/api/admin/skills/section` |

### Admin — Statistics / Categories / Skills

Mỗi entity: `GET`, `POST`, `PUT /{id}`, `DELETE /{id}?type=1`, `PATCH /{id}/status`

| Entity | Base path |
|--------|-----------|
| Statistics | `/api/admin/skills/statistics` |
| Categories | `/api/admin/skills/categories` |
| Skills | `/api/admin/skills/skills` |

---

## 6. Chi tiết request/response

### Public aggregate — `GET /api/public/skills?type=1`

```json
{
  "success": true,
  "data": {
    "type": 1,
    "section": {
      "type": 1,
      "sectionTag": "What I Know",
      "titleAccent": "TECH",
      "titleText": "STACK",
      "subtitle": "Technologies I Work With - ..."
    },
    "statistics": [
      { "id": "uuid", "type": 1, "valueNumber": 15, "valueSuffix": "+", "label": "Technologies", "sortOrder": 1 }
    ],
    "categories": [
      {
        "id": "uuid",
        "type": 1,
        "name": "Frontend",
        "icon": "🎨",
        "color": "#00f5ff",
        "sortOrder": 1,
        "skills": [
          { "id": "uuid", "type": 1, "name": "Angular", "logo": "https://...", "level": 90, "sortOrder": 1 }
        ]
      }
    ]
  }
}
```

> Public: không trả `isActive`. Categories rỗng (không có skill active) bị loại bỏ.

### POST skill — `POST /api/admin/skills/skills`

```json
{
  "type": 1,
  "categoryId": "uuid-of-category",
  "name": "Angular",
  "logo": "https://cdn.jsdelivr.net/gh/devicons/devicon/icons/angular/angular-original.svg",
  "level": 90,
  "sortOrder": 1
}
```

### Validation

| Entity | Field | Rule |
|--------|-------|------|
| Section | `sectionTag`, `titleAccent`, `titleText` | 1–100 ký tự |
| Section | `subtitle` | max 500 ký tự |
| Statistic | `valueNumber` | integer ≥ 0 |
| Category | `name` | 2–50 ký tự, unique trong section |
| Category | `color` | Hex `#RRGGBB` |
| Skill | `name` | 1–50 ký tự |
| Skill | `level` | 0–100 |
| Skill | `categoryId` | Phải tồn tại |

---

## 7. Seed data

`SkillsDataSeeder` (`@Order(50)`) — nếu chưa có data:

- 1 section config
- 4 statistics
- 4 categories (Frontend, Backend, Database, Tools)
- 24 skills

Dữ liệu khớp `tech-stack.model.ts`.

---

## 8. Cách test

```bash
# Public
curl "http://localhost:8080/api/public/skills?type=1"

# Admin
curl "http://localhost:8080/api/admin/skills/categories?type=1" \
  -H "Authorization: Bearer <token>"
```

Swagger: **Skills Admin** / **Skills Public**

---

## 9. Tích hợp Frontend

| FE constant | Backend endpoint |
|-------------|-----------------|
| `SKILLS_PUBLIC` | `GET /api/public/skills?type=1` |
| `SKILLS_SECTION` | `GET/PUT /api/admin/skills/section` |
| `SKILLS_STATISTICS` | CRUD `/api/admin/skills/statistics` |
| `SKILLS_CATEGORIES` | CRUD `/api/admin/skills/categories` |
| `SKILLS_ITEMS` | CRUD `/api/admin/skills/skills` |

FE files:
```
portfolio-fe/src/app/features/admin/models/tech-stack.model.ts
portfolio-fe/src/app/features/admin/store/tech-stack.store.ts
portfolio-fe/doc/skills.md
```

---

## Checklist Backend Skills

- [x] `GET /api/public/skills?type=1` — aggregate nested
- [x] Singleton GET/PUT: section config
- [x] CRUD statistics + PATCH status
- [x] CRUD categories + PATCH status + cascade delete skills
- [x] CRUD skills + PATCH status
- [x] Category name unique validation
- [x] Public không trả `isActive`
- [x] Validate `type = 1`
- [x] Seed data mặc định

---

*Cập nhật: 2026-07-03 — Phase Skills API hoàn thành*
