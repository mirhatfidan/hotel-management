# Hotel Management MVP

A full-stack management system for a travel agency to track the **hotels** it works with and the **guests** staying at those hotels.

> **TL;DR:** `docker compose up --build` → UI at http://localhost:3000 · API at http://localhost:8080

**Language:** [English](#english) · [Türkçe](#türkçe)

---

## English

### Features

- **Hotel management:** create, list, update, delete (CRUD)
- **Guest management:** guests linked to hotels, full CRUD
  - **Sorting:** by check-in date, check-out date, and voucher number
  - **Filtering:** by voucher number and last name (case-insensitive, partial match)
  - **Pagination**
- **Data integrity:** a hotel that has guests cannot be deleted (409 Conflict)
- Validation, clean error responses, phone-format enforcement

### Tech Stack

| Layer | Technology |
|---|---|
| Backend | Spring Boot 3 (Java 21), Spring Data JPA, Bean Validation, Flyway |
| Database | PostgreSQL 16 |
| Frontend | Nuxt 3 (Vue 3) + Tailwind CSS + Nuxt UI |
| Infrastructure | Docker & Docker Compose |

### Project Structure

```
hotel-management/
├── docker-compose.yml       # postgres + backend + frontend
├── backend/                 # Spring Boot API (layered architecture + Flyway)
└── frontend/                # Nuxt 3 UI
```

### 🚀 Quick Start (Docker — recommended)

**Only requirement:** Docker + Docker Compose.

```bash
git clone <repo-url>
cd hotel-management
docker compose up --build
```

All services (PostgreSQL + Backend + Frontend) start with a single command. The first run may take a few minutes while images are built.

| Service | URL |
|---|---|
| **Frontend (UI)** | http://localhost:3000 |
| **Backend (API)** | http://localhost:8080 |
| Health check | http://localhost:8080/actuator/health |

Stop:

```bash
docker compose down        # stop services (data is kept)
docker compose down -v      # also drop the database (clean slate)
```

### API Endpoints

**Hotels**

| Method | Path | Description |
|---|---|---|
| GET | `/api/hotels` | All hotels |
| GET | `/api/hotels/{id}` | Single hotel |
| POST | `/api/hotels` | Create |
| PUT | `/api/hotels/{id}` | Update |
| DELETE | `/api/hotels/{id}` | Delete (409 if it has guests) |

**Guests**

| Method | Path | Description |
|---|---|---|
| GET | `/api/guests` | List (filter + sort + pagination) |
| GET | `/api/guests/{id}` | Single guest |
| POST | `/api/guests` | Create |
| PUT | `/api/guests/{id}` | Update |
| DELETE | `/api/guests/{id}` | Delete |

**Guest list query parameters**

| Parameter | Example | Description |
|---|---|---|
| `lastName` | `?lastName=smith` | Filter by last name (partial, case-insensitive) |
| `voucherNumber` | `?voucherNumber=VCH` | Filter by voucher (partial) |
| `hotelId` | `?hotelId=3` | Filter by hotel |
| `sort` | `?sort=checkInDate,desc` | Sort (`checkInDate`, `checkOutDate`, `voucherNumber`) |
| `page`, `size` | `?page=0&size=20` | Pagination (0-based) |

Example:
```
GET /api/guests?lastName=smith&sort=checkInDate,desc&page=0&size=20
```

### 🛠️ Local Development (without Docker)

Requirements: **Java 21**, **Maven**, **Node.js 22+**, and a **PostgreSQL** instance (via Docker below).

```bash
# 1) Database only
docker compose up -d postgres

# 2) Backend
cd backend
mvn spring-boot:run          # http://localhost:8080

# 3) Frontend
cd frontend
npm install
npm run dev                  # http://localhost:3000
```

> The frontend reads the API base URL from `NUXT_PUBLIC_API_BASE` (browser) and `NUXT_API_BASE` (SSR); default `http://localhost:8080`.

### ✅ Tests

Backend integration tests run against a real PostgreSQL via Testcontainers (Docker required):

```bash
cd backend
mvn verify
```

They cover hotel/guest CRUD, validation, filtering, sorting, pagination, the delete restriction (409) and edge cases.

### ⚙️ Configuration (Environment Variables)

| Variable | Service | Default | Description |
|---|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` | backend | `localhost` / `5432` / `hoteldb` / `hotel` / `hotel` | Database connection |
| `APP_CORS_ALLOWED_ORIGINS` | backend | `http://localhost:3000` | Allowed frontend origin |
| `NUXT_API_BASE` | frontend | `http://localhost:8080` | SSR (server) API base |
| `NUXT_PUBLIC_API_BASE` | frontend | `http://localhost:8080` | Browser API base |

### Notes

- **No authentication** (per scope); the focus is direct data management.
- Hotel–Guest is a **one-to-many** relationship; the schema is managed with **Flyway** migrations.
- Hotel deletion policy is **RESTRICT**: deletion is blocked while guests are attached (to prevent data loss).

---

## Türkçe

Bir acentanın çalıştığı **otelleri** ve bu otellerde konaklayan **misafirleri** takip edebileceği, uçtan uca (full-stack) çalışan bir yönetim sistemi.

### Özellikler

- **Otel yönetimi:** ekleme, listeleme, güncelleme, silme (CRUD)
- **Misafir yönetimi:** otelle eşleştirilmiş misafir CRUD
  - **Sıralama:** check-in tarihi, check-out tarihi ve voucher numarasına göre
  - **Filtreleme:** voucher numarası ve soyisme göre (harf duyarsız, kısmi eşleşme)
  - **Sayfalama**
- **Veri bütünlüğü:** misafiri olan bir otel silinemez (409 Conflict)
- Validasyon, temiz hata yanıtları, telefon format kontrolü

### Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| Backend | Spring Boot 3 (Java 21), Spring Data JPA, Bean Validation, Flyway |
| Veritabanı | PostgreSQL 16 |
| Frontend | Nuxt 3 (Vue 3) + Tailwind CSS + Nuxt UI |
| Altyapı | Docker & Docker Compose |

### Proje Yapısı

```
hotel-management/
├── docker-compose.yml       # postgres + backend + frontend
├── backend/                 # Spring Boot API (katmanlı mimari + Flyway)
└── frontend/                # Nuxt 3 arayüzü
```

### 🚀 Hızlı Başlangıç (Docker ile — önerilen)

**Tek gereksinim:** Docker + Docker Compose.

```bash
git clone <repo-url>
cd hotel-management
docker compose up --build
```

Tüm servisler (PostgreSQL + Backend + Frontend) tek komutla ayağa kalkar. İlk çalıştırmada imajlar derlendiği için birkaç dakika sürebilir.

| Servis | Adres |
|---|---|
| **Arayüz (Frontend)** | http://localhost:3000 |
| **API (Backend)** | http://localhost:8080 |
| Sağlık kontrolü | http://localhost:8080/actuator/health |

Durdurmak için:

```bash
docker compose down        # servisleri durdurur (veri kalır)
docker compose down -v      # + veritabanını da siler (tertemiz başlangıç)
```

### API Uç Noktaları

**Oteller**

| Method | Path | Açıklama |
|---|---|---|
| GET | `/api/hotels` | Tüm oteller |
| GET | `/api/hotels/{id}` | Tek otel |
| POST | `/api/hotels` | Yeni otel |
| PUT | `/api/hotels/{id}` | Güncelle |
| DELETE | `/api/hotels/{id}` | Sil (misafiri varsa 409) |

**Misafirler**

| Method | Path | Açıklama |
|---|---|---|
| GET | `/api/guests` | Liste (filtre + sıralama + sayfalama) |
| GET | `/api/guests/{id}` | Tek misafir |
| POST | `/api/guests` | Yeni misafir |
| PUT | `/api/guests/{id}` | Güncelle |
| DELETE | `/api/guests/{id}` | Sil |

**Misafir listesi parametreleri**

| Parametre | Örnek | Açıklama |
|---|---|---|
| `lastName` | `?lastName=yilmaz` | Soyisme göre filtre (kısmi, harf duyarsız) |
| `voucherNumber` | `?voucherNumber=VCH` | Voucher'a göre filtre (kısmi) |
| `hotelId` | `?hotelId=3` | Otele göre filtre |
| `sort` | `?sort=checkInDate,desc` | Sıralama (`checkInDate`, `checkOutDate`, `voucherNumber`) |
| `page`, `size` | `?page=0&size=20` | Sayfalama (0-tabanlı) |

Örnek:
```
GET /api/guests?lastName=yilmaz&sort=checkInDate,desc&page=0&size=20
```

### 🛠️ Lokal Geliştirme (Docker olmadan)

Gereksinimler: **Java 21**, **Maven**, **Node.js 22+**, ve bir **PostgreSQL** (aşağıda Docker ile).

```bash
# 1) Sadece veritabanı
docker compose up -d postgres

# 2) Backend
cd backend
mvn spring-boot:run          # http://localhost:8080

# 3) Frontend
cd frontend
npm install
npm run dev                  # http://localhost:3000
```

> Frontend, API adresini `NUXT_PUBLIC_API_BASE` (tarayıcı) ve `NUXT_API_BASE` (SSR) ortam değişkenlerinden okur; varsayılan `http://localhost:8080`.

### ✅ Testler

Backend entegrasyon testleri Testcontainers ile gerçek PostgreSQL üzerinde çalışır (Docker gerekir):

```bash
cd backend
mvn verify
```

Testler otel/misafir CRUD, validasyon, filtreleme, sıralama, sayfalama, silme kısıtı (409) ve kenar durumlarını kapsar.

### ⚙️ Yapılandırma (Ortam Değişkenleri)

| Değişken | Servis | Varsayılan | Açıklama |
|---|---|---|---|
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` | backend | `localhost` / `5432` / `hoteldb` / `hotel` / `hotel` | Veritabanı bağlantısı |
| `APP_CORS_ALLOWED_ORIGINS` | backend | `http://localhost:3000` | İzin verilen frontend origin'i |
| `NUXT_API_BASE` | frontend | `http://localhost:8080` | SSR (sunucu) API adresi |
| `NUXT_PUBLIC_API_BASE` | frontend | `http://localhost:8080` | Tarayıcı API adresi |

### Notlar

- **Kimlik doğrulama yoktur** (görev kapsamı gereği); doğrudan veri yönetimine odaklanılmıştır.
- Otel–Misafir ilişkisi **bire-çok**tur; şema **Flyway** migration'ları ile yönetilir.
- Otel silme politikası **RESTRICT**: bağlı misafir varsa silme engellenir (veri kaybını önlemek için).
