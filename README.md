# YastıkAltı.io | Core Modülü, Sistem Mimarisi & Geliştirme Yol Haritası

> **Bu Depo:** `com.yastikalti.core:core:0.0.1-SNAPSHOT` (`yastikalti-core`)  
> **Amaç:** YastıkAltı.io mikroservis ekosisteminin ortak çekirdek kütüphanesi (Java 21 · Spring Boot 3.3.2) ve uçtan uca platform mimari/proje yol haritası.

---

## 1. `yastikalti.core`|  Hızlı Başlangıç

`yastikalti-core` tek başına çalışan bir uygulama değildir; diğer tüm Spring Boot mikroservislerinin tekrar eden altyapı kodlarını ortadan kaldıran bir **kütüphane (Library JAR)** modülüdür.

### Sağladığı Ortak Altyapı
* **Standart Yanıt & Hata Yönetimi:** `ApiResponse<T>`, `ErrorCode`, `BusinessException`, `ResourceNotFoundException`, `GlobalExceptionHandler` (`400/404/500`), `JpaExceptionHandler` (`409 Conflict`).
* **İzlenebilirlik (Traceability):** `CorrelationIdFilter` (gelen istekler + `MDC`), `CorrelationIdInterceptor` (`RestClientCustomizer` & `RestTemplateCustomizer` ile giden isteklere otomatik eklenir).
* **Generic Veri & Servis Katmanı:** `BaseEntity` (`UUID`, auditing alanları, `@Version`), `SoftDeletableEntity`, `CrudService`, `AbstractCrudService`, `BaseMapper`, `PagedRequest`, `PagedResponse`.
* **AOP & Event:** `@Loggable` + `LoggingAspect`, `@Auditable` + `AuditLogger` + `ActorProvider` (security bağımlılığı olmadan), `DomainEvent` + `DomainEventPublisher`.
* **Zero-Config Entegrasyon:** `YastikaltiCoreAutoConfiguration` + `YastikaltiCoreProperties` (`yastikalti.core.*`).

### Core Katmanı İç Akış Diyagramı

```mermaid
flowchart TD
    REQ["Gelen HTTP İsteği"] --> FILTER["CorrelationIdFilter<br/>(MDC ve Header: X-Correlation-Id)"]
    FILTER --> PROPS["YastikaltiCoreProperties<br/>(yastikalti.core.* ayarları)"]
    FILTER --> SEC["Servisin Kendi SecurityFilterChain'i"]
    SEC --> CTRL["Servisin RestController'ı"]

    CTRL --> LOG["@Loggable - LoggingAspect<br/>(Metot süresi ve hata logu)"]
    LOG --> SVC["AbstractCrudService<br/>(CrudService implementasyonu)"]

    SVC --> MAP["BaseMapper<br/>(DTO - Entity dönüşümü)"]
    SVC --> PAGE["PagedRequest / PagedResponse<br/>(Standart sayfalama)"]
    SVC --> REPO["JpaRepository<br/>(BaseEntity / SoftDeletableEntity)"]

    SVC -.->|"Başarılı işlem"| AUD["@Auditable - AuditLogger<br/>(ActorProvider ile aktör bilgisi)"]
    SVC -.->|"Olay yayınlama"| EVT["DomainEventPublisher<br/>(DomainEvent)"]
    SVC -.->|"Dış servise istek"| CLI["RestClient / RestTemplate<br/>(CorrelationIdInterceptor)"]

    CTRL -->|"Başarılı yanıt"| OK["ApiResponse.success(...)"]
    SVC -->|"İş / Bulunamadı hatası"| EX1["BusinessException / ResourceNotFoundException"]
    SVC -->|"Eşzamanlı güncelleme (@Version)"| EX2["ObjectOptimisticLockingFailureException"]

    EX1 --> GEH["GlobalExceptionHandler<br/>(400 / 404 / 500)"]
    EX2 --> JEH["JpaExceptionHandler<br/>(409 Conflict)"]

    GEH --> ERR["ApiResponse.error(...)"]
    JEH --> ERR

    AUTOCONF["YastikaltiCoreAutoConfiguration<br/>(AutoConfiguration.imports)"] -.->|"Otomatik bean kaydı"| FILTER
    AUTOCONF -.-> GEH
    AUTOCONF -.-> JEH
    AUTOCONF -.-> LOG
    AUTOCONF -.-> AUD
    AUTOCONF -.-> EVT
    AUTOCONF -.-> CLI
```

### Paketler ve İçerikleri

| Paket (`com.yastikalti.core.*`) | Sınıflar / Arayüzler | Ne İşe Yarar? |
|---|---|---|
| **`autoconfigure`** | `YastikaltiCoreAutoConfiguration`, `YastikaltiCoreProperties` | Core'u ekleyen her serviste tüm bean'leri sıfır ayarla otomatik başlatır (`AutoConfiguration.imports`) ve `yastikalti.core.*` ayarlarını yönetir. |
| **`model`** | `BaseEntity`, `SoftDeletableEntity` | Tüm JPA tabloları için ortak `id` (UUID), `createdAt/updatedAt`, `createdBy/updatedBy`, `@Version` ve mantıksal silme (`deleted`) alanlarını sağlar. |
| **`dto`** | `PagedRequest`, `PagedResponse<T>` | Tüm listeleme uçlarında standart sayfalama/sıralama isteği (`max=100`) ve Spring `Page` bağımlılığını gizleyen yanıt formatı sunar. |
| **`mapper`** | `BaseMapper<E, D>` | MapStruct uyumlu `toDto`, `toEntity`, `toDtoList` ve null alanları ezmeyen `updateEntityFromDto` sözleşmesini tanımlar. |
| **`service`** | `CrudService`, `AbstractCrudService` | Tekrar eden `findById`, `findAll`, `findPaged`, `create`, `update`, `deleteById` ve `@Transactional` kodlarını tek merkezde toplar. |
| **`exception`** | `ErrorCode`, `BusinessException`, `ResourceNotFoundException` | Standart HTTP hata kodlarını (`CORE_400`, `404`, `409`, `500`) ve iş kuralı/kayıt bulunamadı istisnalarını taşır. |
| **`web.advice`** | `GlobalExceptionHandler`, `JpaExceptionHandler` | Controller'da oluşan tüm hataları yakalayıp `ApiResponse.error(...)` zarfına çevirir (`JpaExceptionHandler` yalnızca JPA varsa yüklenir). |
| **`web.filter`** | `CorrelationIdFilter` | Gelen her HTTP isteğine `X-Correlation-Id` atar, log takibi için `MDC`'ye yazar ve istek bitince temizler. |
| **`web.response`** | `ApiResponse<T>` (`ErrorDetails`, `FieldViolation`) | Tüm servislerin dış dünyaya döndüğü tek tip başarı/hata JSON zarfını sağlar. |
| **`client`** | `CorrelationIdInterceptor` | `RestClient` ve `RestTemplate` ile diğer servislere atılan isteklere mevcut `correlationId` başlığını otomatik ekler. |
| **`audit`** | `ActorProvider`, `Auditable`, `AuditEvent`, `AuditLogger` | Security bağımlılığı olmadan `@Auditable` metotlar için kim, ne zaman, ne yaptı denetim kaydı oluşturur. |
| **`logging`** | `Loggable`, `LoggingAspect` | `@Loggable` ile işaretlenen sınıf/metotların giriş, çıkış süresi (ms) ve istisna loglarını otomatik yazar. |
| **`event`** | `DomainEvent`, `DomainEventPublisher` | Servis içi gevşek bağlı olay (event) yayınlama altyapısını sağlar. |
| **`util`** | `CoreConstants` | Varsayılan `X-Correlation-Id` başlık ve `correlationId` MDC anahtar sabitlerini tutar. |

### Yerel Maven Deposuna Kurulum ve Kullanım

```powershell
.\mvnw.cmd clean install
```

Alt mikroservislerin `pom.xml` dosyasına eklenmesi:

```xml
<dependency>
    <groupId>com.yastikalti.core</groupId>
    <artifactId>core</artifactId>
    <version>0.0.1-SNAPSHOT</version>
</dependency>
```

---

## 2. Sistem Mühendisi Perspektifi |  Teknoloji & Servis Mimarisi

### 2.1. Sistem Topolojisi

```mermaid
flowchart TB
    FE["Frontend (React 18 + TypeScript + Tailwind CSS)"]
    GW["API Gateway (Spring Cloud Gateway :8080)"]

    subgraph Core["Ortak Kütüphane: yastikalti.core (Maven Dependency)"]
        C1["ApiResponse / GlobalExceptionHandler / CorrelationId"]
        C2["BaseEntity / AbstractCrudService / AuditLogger / DomainEvent"]
    end

    subgraph Services["Backend Mikroservisleri"]
        AUTH["auth-user-service (:8081)<br/>Kayıt, Giriş, JWT, Profil, Sıfır Noktası"]
        KAKEIBO["kakeibo-finance-service (:8082)<br/>4 Sütun Harcama, Bekleme Odası, Kumbara, Yansıma"]
        ACADEMY["academy-community-service (:8083)<br/>Mikro-Akademi, Quiz, Rozet, Topluluk Endeksi"]
    end

    subgraph Infra["Veri & Altyapı"]
        PG["PostgreSQL 16 (Database-per-Service: auth_db, kakeibo_db, academy_db)"]
        RD["Redis (Opsiyonel: Rate Limit & Topluluk Sayacı Cache)"]
    end

    FE -->|"HTTPS / Axios + Bearer JWT"| GW
    GW -->|"JWT Doğrulama + X-User-Id + X-Correlation-Id"| AUTH
    GW -->|"JWT Doğrulama + X-User-Id + X-Correlation-Id"| KAKEIBO
    GW -->|"JWT Doğrulama + X-User-Id + X-Correlation-Id"| ACADEMY

    Core -.-> AUTH
    Core -.-> KAKEIBO
    Core -.-> ACADEMY

    AUTH --> PG
    KAKEIBO --> PG
    ACADEMY --> PG
    GW -.-> RD
    ACADEMY -.-> RD
```

### 2.2. Servisler ve Teknoloji Yığını

| Servis / Katman | Port | Teknolojiler | Temel Sorumluluk |
|---|---|---|---|
| **`yastikalti-core`** | — | Java 21, Spring Boot 3.3.2, JPA, AOP, MapStruct | Ortak zarf, hata yönetimi, correlation ID, CRUD, audit, loglama, event |
| **`api-gateway`** | `8080` | Spring Cloud Gateway (WebFlux), JJWT, Actuator | Merkezi routing, JWT doğrulama, `X-User-Id` & `X-Correlation-Id` iletimi, CORS, rate limit |
| **`auth-user-service`** | `8081` | `yastikalti-core`, Spring Security, JJWT, BCrypt, PostgreSQL (`auth_db`), Flyway | Kayıt, giriş, refresh token, profil, Sıfır Noktası (Onboarding) başlangıç bütçesi |
| **`kakeibo-finance-service`** | `8082` | `yastikalti-core`, Spring Data JPA, MapStruct, PostgreSQL (`kakeibo_db`), Flyway | 4 sütunlu harcama CRUD, duygu etiketi, 24-48s Bekleme Odası, Sanal Kumbara, Ay Sonu Yansıma |
| **`academy-community-service`** | `8083` | `yastikalti-core`, Spring Data JPA, `RestClient`, PostgreSQL (`academy_db`), Flyway | Mrs. Watanabe Mikro-Akademi modülleri, mini quiz, rütbe/rozet, anonim Gençlik Yaşam Endeksi |
| **`yastikalti-web`** | `5173` / `80` | React 18, TypeScript, Vite, Tailwind CSS, TanStack Query, Axios, Zustand, Recharts | Zen UX arayüzü, 8 ekran, JWT interceptor, geri sayım sayaçları, farkındalık grafikleri |
| **Altyapı & DevOps** | — | PostgreSQL 16, Redis (opsiyonel), Docker, Docker Compose, GitHub Actions | Database-per-Service izolasyonu, multi-stage Dockerfile, tek komutla ayağa kaldırma, CI |

> **Mimari Notlar:**
> * Her mikroservis `ActorProvider` bean'ini Gateway'den gelen `X-User-Id` header'ından (veya kendi SecurityContext'inden) okuyacak şekilde override eder; böylece `AuditLogger` ve `BaseEntity.createdBy` otomatik dolar.
> * Gateway WebFlux tabanlı olduğu için `yastikalti-core` (Servlet/MVC) bağımlılığını almaz; bağımsız ve hafif kalır.

### 2.3. Ekran ↔ Servis ↔ Endpoint Eşleştirmesi

| Ekran | Route | Konuştuğu Servis(ler) | Temel Endpoint'ler |
|---|---|---|---|
| **1. Landing & Auth** | `/`, `/auth` | `auth-user-service`, `academy-community-service` | `POST /auth/register`, `POST /auth/login`, `GET /community/public-counter` |
| **2. Sıfır Noktası Onboarding** | `/onboarding` | `auth-user-service`, `kakeibo-finance-service` | `PUT /users/me/onboarding`, `POST /finance/budgets/monthly` |
| **3. Kakeibo Dashboard** | `/dashboard` | `kakeibo-finance-service` | `GET /finance/dashboard/summary`, `GET /finance/expenses?page=0` |
| **4. Harcama Ekleme Modalı** | Modal / Drawer | `kakeibo-finance-service` | `POST /finance/expenses` (Tutar + Sütun + Mood + Niyet onayı) |
| **5. 24-48s Bekleme Odası** | `/waiting-room` | `kakeibo-finance-service` | `GET /finance/waiting-room`, `POST /waiting-room/{id}/save`, `POST /waiting-room/{id}/purchase` |
| **6. Mrs. Watanabe Akademisi** | `/academy` | `academy-community-service` | `GET /academy/modules`, `POST /academy/modules/{id}/quiz` |
| **7. Ay Sonu Yansıma** | `/reflection` | `kakeibo-finance-service` | `POST /finance/reflections`, `GET /finance/reflections/archive` |
| **8. Topluluk & Yaşam Endeksi** | `/community` | `academy-community-service` | `GET /community/youth-index`, `GET /community/badges` |

---

## 3. Proje Yöneticisi Perspektifi — 12 Haftalık Geliştirme Planı

### Faz 0: Çekirdek Altyapı (`yastikalti-core`) — **Tamamlandı**
* [x] Ortak hata, yanıt zarfı, `CorrelationIdFilter` + `RestClient`/`RestTemplate` customizer'ları
* [x] `BaseEntity`, `SoftDeletableEntity`, `AbstractCrudService`, `BaseMapper`, `PagedRequest/Response`
* [x] `AuditLogger` (`ActorProvider`), `LoggingAspect`, `DomainEventPublisher`, `AutoConfiguration`
* [x] Birim ve entegrasyon testleri (`7/7` başarılı)
* [ ] `.\mvnw.cmd clean install` ile yerel Maven deposuna yayınlama

### Faz 1: Altyapı, API Gateway & Auth Servisi (Hafta 1 – 2)
1. Kök `docker-compose.yml` ile PostgreSQL 16 (3 ayrı DB: `auth_db`, `kakeibo_db`, `academy_db`) kurulumu.
2. `auth-user-service`: `yastikalti-core` entegrasyonu, Flyway ilk migration, BCrypt, JWT üretim/refresh akışı, Sıfır Noktası Onboarding endpoint'i.
3. `api-gateway`: Route tanımları, merkezi `JwtAuthenticationFilter`, `X-User-Id` ve `X-Correlation-Id` header iletimi, CORS yapılandırması.
* **Definition of Done (DoD):** Gateway (`:8080`) üzerinden kayıt/giriş yapılıp JWT alınabiliyor, geçersiz/süresi dolmuş token'larda standart `401` dönülüyor.

### Faz 2: Kakeibo & Finance Core Servisi (Hafta 3 – 5)
1. `kakeibo-finance-service` iskeleti + `ActorProvider` (`X-User-Id` okuma).
2. Aylık bütçe (Sıfır Noktası) ve 4 sütunlu Harcama CRUD + `MoodType` etiketleme + Duygusal Fatura analiz sorguları.
3. **24-48 Saatlik Bekleme Odası** state machine (`WAITING` → `READY_FOR_DECISION` → `SAVED` / `PURCHASED`) ve `@Version` çakışma koruması (`409 Conflict`).
4. **Ay Sonu Yansıma Günlüğü** + geçmiş aylar arşivi + Dashboard özet endpoint'i.
* **DoD:** Bekleme Odası kumbara aktarımı ve harcama akışları entegrasyon testleriyle doğrulanmış, Swagger üzerinden uçtan uca çalışıyor.

### Faz 3: Academy & Topluluk Servisi (Hafta 6 – 7)
1. `academy-community-service` iskeleti + Flyway ile 4 temel Mrs. Watanabe ders modülü seed datası.
2. Mini quiz değerlendirme, rütbe (*Çırak Tasarrufçu → Bütçe Stratejisti*) ve rozet kazanım kuralları.
3. `RestClient` ile `kakeibo-finance-service` üzerinden anonim özet metrikleri toplayan Kolektif Sayaç & Gençlik Yaşam Endeksi servisi.
* **DoD:** Quiz tamamlandığında kullanıcı rütbesi güncelleniyor, topluluk sayacı anonimleştirilmiş gerçek veriden besleniyor.

### Faz 4: Frontend — Zen UX (Hafta 8 – 10)
1. Vite + React + TypeScript + Tailwind kurulumu, Zen UX renk/tipografi token'ları, Axios interceptor (JWT + `ApiResponse` hata yönetimi).
2. **Hafta 8:** Landing & Auth + 3 Adımlı Onboarding Sihirbazı.
3. **Hafta 9:** Kakeibo Dashboard + Mindful Expense Drawer + Bekleme Odası dairesel geri sayım sayaçları.
4. **Hafta 10:** Mrs. Watanabe Akademisi & Quiz Modalı + Ay Sonu Yansıma Odak Modu + Topluluk & Gençlik Endeksi grafikleri.
* **DoD:** 8 ekranın tamamı mobil ve masaüstünde responsive çalışıyor, API hataları standart kullanıcı mesajlarına dönüştürülüyor.

### Faz 5: Konteynerizasyon, CI/CD & Teslimat (Hafta 11 – 12)
1. Her servis ve frontend için multi-stage `Dockerfile` + kök `docker-compose.yml` ile tek komutta (`docker compose up -d`) tüm platformun ayağa kaldırılması.
2. GitHub Actions CI akışı (`mvn test`, `npm run build`, Docker image build kontrolü).
3. Nihai dokümantasyon, OpenAPI/Swagger doğrulaması ve örnek demo senaryoları.
* **DoD:** Temiz bir ortamda `git clone` + `docker compose up -d` ile tüm sistem hatasız açılıyor.

---

## 4. Risk Matrisi & Kapsam Sınırları

### Risk Yönetimi

| Risk | Etki | Azaltma Planı (Mitigation) |
|---|---|---|
| **Kapsam Kayması (Scope Creep)** | 12 haftanın taşması | Faz 2 kapsam dışı özelliklere (açık bankacılık, Kafka, AI, mobil app) MVP bitmeden başlanmaz. |
| **3 Servisin Operasyonel Yükü** | Context switch ve konfigürasyon yorgunluğu | `yastikalti-core` altyapıyı standartlaştırır; servislerde sadece iş mantığı yazılır. |
| **Bekleme Odası Zamanlayıcı Yükü** | Gereksiz cron/scheduler karmaşası | MVP'de `expiresAt <= Instant.now()` kontrolü okuma anında (lazy evaluation) hesaplanır. |
| **Servisler Arası Erişilebilirlik** | `kakeibo` kapalıyken `academy` hatası | `academy` içindeki `RestClient` çağrısına timeout ve son bilinen özet fallback'i eklenir. |

### Kapsam Dışı (Faz 2 — MVP Sonrası)
* Açık bankacılık / gerçek banka hesabı entegrasyonları
* Gerçek para transferi veya ödeme altyapısı
* Native mobil uygulama (iOS / Android)
* Eş zamanlı mesajlaşma / takas pazarı
* Yapay zekâ tabanlı kişiselleştirilmiş yatırım danışmanlığı
