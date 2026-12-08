# İstopark: Otopark Doluluk Takip ve Rezervasyon Sistemi

İstanbul'daki İSPARK otoparklarının anlık doluluk durumunu harita üzerinde gösteren; kullanıcıların araçlarını kaydedip otopark rezervasyonu yapabildiği, favori otopark ekleyebildiği ve abonelik satın alabildiği bir web uygulaması.

**Ders:** Web Tasarımı ve Programlama (BLM22441), 2026–2027 Güz
**Öğrenci:** Beyza Yılmaz (2321021036)
**Yayın adresi:** http://13.60.99.234 · Admin paneli: http://13.60.99.234/admin

---

## Özellikler

**Kullanıcı tarafı (React)**
- Giriş ve kayıt (JWT ile kimlik doğrulama, "Beni hatırla" seçeneği)
- İstanbul ilçe haritası: ilçe bazında doluluk oranı, ilçe arama
- İlçedeki otoparkların listesi: tür filtresi, "sadece boş yeri olanlar" filtresi, doluluk çubuğu
- Google Haritalar ile yol tarifi
- **Araçlarım:** araç ekleme, listeleme, düzenleme, silme (plaka doğrulama ve normalizasyon)
- **Rezervasyon:** araç ve saat seçimi, ücret ön izleme, çakışma kontrolü, iptal
- **Favorilerim:** otopark kartındaki kalp ile ekleme ve çıkarma (iyimser güncelleme)
- **Abonelik:** paket seçimi, araç ve otopark için abonelik başlatma, iptal

**Yönetici tarafı (Thymeleaf)**
- Özel giriş sayfası, yalnızca `ADMIN` rolü erişebilir
- Dashboard: kullanıcı, otopark ve aktif rezervasyon sayısı, son senkronizasyon zamanı
- İSPARK verisini elle senkronize etme
- Abonelik paketleri için tam CRUD (form doğrulama, Post/Redirect/Get)

**Harici web servisi**
- İBB Açık Veri Portalı **İSPARK API**'si (`https://api.ibb.gov.tr/ispark`)
- `@Scheduled` görevle 5 dakikada bir senkronizasyon (upsert); her senkronizasyonda doluluk geçmişi kaydedilir

---

## Teknolojiler

| Katman | Teknoloji |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA (Hibernate), Spring Security, Bean Validation |
| Kimlik doğrulama | JWT (REST API, oturumsuz) + form login (admin paneli, oturumlu) · BCrypt |
| Sunucu tarafı sayfalar | Thymeleaf + thymeleaf-extras-springsecurity6 |
| Frontend | React 19, Vite, React Router 7, Axios |
| Veritabanı | MySQL 8 |
| Harici API | İBB İSPARK API (Spring `RestClient`) |
| Yayın | AWS EC2 (Ubuntu 24.04), Nginx, systemd |

---

## Mimari

```
          Tarayıcı
             │  http://SUNUCU
             ▼
   ┌──────────────────────┐
   │        Nginx         │  React build (statik dosyalar)
   │  /         → React   │  /api, /admin → Spring Boot
   └─────────┬────────────┘
             │ :8080
             ▼
   ┌──────────────────────────────────────────┐
   │              Spring Boot                 │
   │  Controller → Service → Repository (JPA) │
   │  SecurityFilterChain #1: /api/** (JWT)   │
   │  SecurityFilterChain #2: /admin/** (form)│
   │  IsparkSyncScheduler (@Scheduled, 5 dk)  │──► İSPARK API
   └─────────┬────────────────────────────────┘
             ▼
          MySQL 8
```

- **Controller** katmanı yalnızca HTTP ile ilgilenir. İş kuralları **Service** katmanındadır (plaka doğrulama, rezervasyon çakışması, ücret hesabı, sahiplik kontrolü). Veri erişimi **Repository** arayüzleriyle yapılır.
- Entity'ler doğrudan dışarı verilmez; istek ve cevaplar için **DTO** (Java `record`) kullanılır.
- Kullanıcı kimliği her zaman JWT'den alınır. Kullanıcı yalnızca kendi araç, rezervasyon, favori ve aboneliklerine erişebilir; başkasının kaydına erişmeye çalışan istekler 404 alır.

---

## Veritabanı

11 tablo. ER diyagramı: [`docs/otopark_er_diyagrami.pdf`](docs/otopark_er_diyagrami.pdf)

| Tablo | Açıklama |
|---|---|
| `users` | Kullanıcılar (rol: USER / ADMIN, BCrypt şifre) |
| `vehicles` | Kullanıcıların araçları |
| `districts` | İlçeler (normalizasyon) |
| `parking_lots` | İSPARK'tan gelen otoparklar |
| `occupancy_history` | Her senkronizasyonda kaydedilen doluluk değeri |
| `favorites` | users ↔ parking_lots ara tablosu (N:N) |
| `reviews` | users ↔ parking_lots puan ve yorum (N:N) |
| `reservations` | Rezervasyonlar (ACTIVE / COMPLETED / CANCELLED) |
| `subscription_plans` | Admin'in yönettiği abonelik paketleri |
| `subscriptions` | Satın alınan abonelikler (ACTIVE / EXPIRED / CANCELLED) |
| `audit_logs` | Güvenlik ve işlem kayıtları |

**İlişkiler:** users → vehicles, districts → parking_lots, parking_lots → occupancy_history, users/vehicles/parking_lots → reservations, subscription_plans → subscriptions (1:N); users ↔ parking_lots (favorites ve reviews üzerinden N:N).

İptal edilen rezervasyon ve abonelikler silinmez, durumları değiştirilir (soft delete). Abonelik paketi kullanımdaysa silinemez.

---

## REST API

`/api/auth/**` ile otopark ve ilçe okuma uçları herkese açıktır. Diğer uçlar `Authorization: Bearer <token>` başlığı ister.

| Metot | Yol | Açıklama |
|---|---|---|
| POST | `/api/auth/register` | Kayıt |
| POST | `/api/auth/login` | Giriş, JWT döner |
| GET | `/api/users/me` | Giriş yapan kullanıcı |
| GET | `/api/districts` | İlçe bazında doluluk özeti |
| GET | `/api/parking-lots?district=&type=&onlyAvailable=` | Otopark arama |
| GET | `/api/parking-lots/{id}` | Otopark detayı |
| GET | `/api/parking-lots/{id}/occupancy?hours=12` | Saatlik doluluk geçmişi |
| GET · POST | `/api/vehicles` | Araçları listele · araç ekle |
| PUT · DELETE | `/api/vehicles/{id}` | Araç güncelle · sil |
| GET · POST | `/api/reservations` | Rezervasyonları listele · oluştur |
| PATCH | `/api/reservations/{id}/cancel` | Rezervasyon iptali |
| GET | `/api/favorites` · `/api/favorites/ids` | Favori otoparklar · yalnızca id'ler |
| POST · DELETE | `/api/favorites/{parkingLotId}` | Favoriye ekle · çıkar |
| GET | `/api/subscriptions/plans` | Satın alınabilir paketler |
| GET · POST | `/api/subscriptions` | Abonelikleri listele · satın al |
| PATCH | `/api/subscriptions/{id}/cancel` | Abonelik iptali |

Hatalar merkezi olarak `GlobalExceptionHandler` ile `{ status, message, errors }` biçiminde döner; stack trace istemciye gönderilmez.

---

## Yerel kurulum

### Gereksinimler
- JDK 21
- Node.js 20+ ve npm
- MySQL 8 (`localhost:3306`)

### 1. Veritabanı
MySQL'in çalıştığından emin olun. `otopark_db` veritabanı ilk çalıştırmada otomatik oluşturulur (`createDatabaseIfNotExist=true`), tablolar Hibernate tarafından üretilir (`ddl-auto=update`).

### 2. Backend
```bash
cd backend
./mvnw spring-boot:run
```
Uygulama `http://localhost:8080` adresinde açılır. İlk çalıştırmada admin kullanıcısı oluşturulur ve İSPARK verisi senkronize edilir.

Ayarlar ortam değişkenleriyle değiştirilebilir:

| Değişken | Varsayılan | Açıklama |
|---|---|---|
| `DB_USERNAME` | `root` | MySQL kullanıcısı |
| `DB_PASSWORD` | (boş) | MySQL şifresi |
| `JWT_SECRET` | geliştirme anahtarı | JWT imzalama anahtarı (Base64) |
| `ADMIN_EMAIL` | `admin@otopark.local` | İlk admin hesabı |
| `ADMIN_PASSWORD` | `Admin12345` | İlk admin şifresi |

### 3. Frontend
```bash
cd frontend
npm install
npm run dev
```
Uygulama `http://localhost:5173` adresinde açılır. Vite, `/api` isteklerini `http://127.0.0.1:8080` adresine yönlendirir (CORS gerekmez).

### Sayfalar
- React: `/giris`, `/harita` (herkese açık), `/araclarim`, `/rezervasyonlarim`, `/favorilerim`, `/abonelik` (giriş gerekli)
- Thymeleaf: `/admin/login`, `/admin`, `/admin/plans`

---

## AWS'ye yayınlama

Uygulama tek bir **EC2** sunucusunda (eu-north-1, t3.micro, Ubuntu 24.04) çalışır:

1. **Build:** `./mvnw clean package -DskipTests` ile jar, `npm run build` ile React `dist/` klasörü üretilir.
2. **MySQL:** sunucuda ayrı bir `otopark` kullanıcısı ve `otopark_db` veritabanı oluşturulur.
3. **Spring Boot:** `/opt/otopark/app.jar` bir **systemd** servisi olarak çalışır. Veritabanı şifresi ve JWT anahtarı servis dosyasında ortam değişkeni olarak verilir, kodda yer almaz.
4. **Nginx:** 80. portta React dosyalarını sunar, `/api` ve `/admin` isteklerini 8080'e iletir. React sayfaları yenilendiğinde `try_files ... /index.html` ile uygulamaya döner.
5. **Güvenlik grubu:** yalnızca HTTP (80) herkese açık; SSH (22) yalnızca geliştiricinin IP'sine açık; 8080 ve 3306 dışarıya kapalı.

**Not:** İBB İSPARK API'si yurt dışı IP adreslerinden gelen bağlantıları kabul etmediği için bulut sunucusunda canlı senkronizasyon çalışmaz; sunucuda son aktarılan doluluk verisi gösterilir. Yerel ortamda senkronizasyon 5 dakikada bir canlı olarak çalışır.

---

## Proje yapısı

```
ispark-otopark-takip/
├── backend/                     Spring Boot
│   └── src/main/
│       ├── java/com/beyza/otopark/
│       │   ├── client/          İSPARK API istemcisi
│       │   ├── config/          Güvenlik, JWT filtresi, başlangıç verisi
│       │   ├── controller/      REST ve Thymeleaf controller'ları
│       │   ├── dto/             İstek/cevap record'ları
│       │   ├── entity/          JPA entity'leri ve enum'lar
│       │   ├── exception/       Merkezi hata yönetimi
│       │   ├── repository/      Spring Data JPA arayüzleri
│       │   └── service/         İş kuralları, senkronizasyon, JWT
│       └── resources/
│           ├── application.properties
│           └── templates/admin/ Thymeleaf sayfaları
├── frontend/                    React + Vite
│   └── src/
│       ├── api/client.js        Axios istemcisi ve interceptor'lar
│       ├── components/          Header, harita, otopark kartı, rezervasyon penceresi…
│       ├── pages/               Sayfalar
│       └── utils/               Token saklama, hata mesajları
└── docs/                        Ödev belgesi ve ER diyagramı
```
