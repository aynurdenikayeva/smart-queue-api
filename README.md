# Smart Queue API — Növbə İdarəetmə Sistemi

**NV ProjectLab — Backend Interview Task**

Smart Queue API xidmət mərkəzlərində müştəri növbəsini idarə etmək üçün hazırlanmış RESTful API layihəsidir.

Sistem müştərilərin növbəyə əlavə edilməsini, gözləyən müştərilərin siyahısına baxılmasını, növbəti müştərinin çağırılmasını, müştərinin növbədəki mövqeyinin müəyyən edilməsini və növbədən silinməsini təmin edir.

## Layihənin məqsədi

Layihənin əsas məqsədi sadə, işlək və səliqəli backend API hazırlamaq, verilənlər bazası ilə işləməyi və eyni vaxtda göndərilən sorğuların düzgün idarə edilməsini nümayiş etdirməkdir.

## İstifadə olunan texnologiyalar

- **Java 17** — Proqramlaşdırma dili
- **Spring Boot 4.2.0** — Backend framework
- **Spring Web MVC** — REST API yaratmaq üçün
- **Spring Data JPA** — Verilənlər bazası əməliyyatları
- **Hibernate** — ORM texnologiyası
- **PostgreSQL** — Relasional verilənlər bazası
- **Maven** — Asılılıqların idarə edilməsi və layihənin qurulması
- **Jakarta Validation** — Məlumatların yoxlanılması
- **Lombok** — Təkrarlanan kodların azaldılması
- **Springdoc OpenAPI / Swagger UI** — API sənədləşdirilməsi və test edilməsi

## Əsas funksionallıqlar

- Yeni müştərinin növbəyə əlavə edilməsi
- Gözləyən bütün müştərilərin siyahısının əldə edilməsi
- ID vasitəsilə müştəri məlumatlarının əldə edilməsi
- Müştərinin növbədəki mövqeyinin göstərilməsi
- Növbəti müştərinin çağırılması
- Gözləyən müştərinin növbədən silinməsi
- Müştəri statuslarının idarə edilməsi
- Sorğularda daxil edilən məlumatların yoxlanılması
- Paralel `/next` sorğularında eyni müştərinin iki dəfə çağırılmasının qarşısının alınması

## Müştəri statusları

| Status | İzahı |
|---|---|
| WAITING | Müştəri növbədə gözləyir |
| SERVING | Müştəriyə hazırda xidmət göstərilir |
| COMPLETED | Müştəriyə xidmət tamamlanıb |

## API endpoint-lər

Əsas ünvan:

`http://localhost:8080/api/queue`

| HTTP metodu | Endpoint | Təyinatı |
|---|---|---|
| POST | `/api/queue` | Yeni müştəri əlavə edir |
| GET | `/api/queue` | Gözləyən bütün müştəriləri göstərir |
| GET | `/api/queue/{id}` | ID üzrə müştəri məlumatlarını və növbə mövqeyini göstərir |
| POST | `/api/queue/next` | Növbəti gözləyən müştərini çağırır |
| DELETE | `/api/queue/{id}` | Gözləyən müştərini növbədən silir |

## API sorğu nümunələri

### 1. Yeni müştəri əlavə etmək

**POST** `/api/queue`

Sorğu nümunəsi:

```json
{
  "name": "Aysel"
}
```

### 2. Gözləyən müştərilərin siyahısı

**GET** `/api/queue`

Bu endpoint yalnız `WAITING` statusunda olan müştəriləri növbə ardıcıllığına uyğun qaytarır.

### 3. Müştəri məlumatlarını əldə etmək

**GET** `/api/queue/1`

Müştərinin ID-si, adı, yaradılma tarixi, statusu və növbədəki mövqeyi haqqında məlumat qaytarır.

### 4. Növbəti müştərini çağırmaq

**POST** `/api/queue/next`

Növbədəki ilk gözləyən müştərini seçir və onun statusunu `SERVING` olaraq dəyişir.

### 5. Müştərini növbədən silmək

**DELETE** `/api/queue/1`

Yalnız `WAITING` statusunda olan müştərinin növbədən silinməsinə icazə verilir.

## Verilənlər bazası

Layihədə **PostgreSQL** verilənlər bazasından istifadə olunur.

Verilənlər bazasının adı:

`smart_queue_db`

Spring Data JPA və Hibernate vasitəsilə verilənlər bazası əməliyyatları həyata keçirilir.

### Müştəri modeli (QueueCustomer)

| Sahə | Tip | Təyinatı |
|---|---|---|
| id | Long | Müştərinin unikal identifikatoru |
| name | String | Müştərinin adı |
| createdAt | LocalDateTime | Növbəyə daxil olma tarixi və vaxtı |
| status | QueueStatus | Müştərinin cari statusu |

## Paralel sorğuların idarə edilməsi (Concurrency Handling)

Tapşırığın əsas tələblərindən biri eyni vaxtda iki istifadəçi `/next` endpoint-inə sorğu göndərdikdə eyni müştərinin iki dəfə çağırılmasının qarşısını almaqdır.

Bu problemi həll etmək üçün PostgreSQL-in **row-level locking** mexanizmindən istifadə edilmişdir.

İstifadə olunan SQL sorğusu:

```sql
SELECT *
FROM queue_customers
WHERE status = 'WAITING'
ORDER BY created_at ASC, id ASC
LIMIT 1
FOR UPDATE SKIP LOCKED;
```

Bu sorğu `@Transactional` annotasiyası ilə işarələnmiş servis metodu daxilində icra olunur.

**İş prinsipi:**

1. Birinci sorğu növbədəki ilk gözləyən müştərini seçir və həmin sətri kilidləyir.
2. Eyni vaxtda ikinci sorğu göndərildikdə, `SKIP LOCKED` artıq kilidlənmiş sətri ötürür.
3. İkinci sorğu növbədəki növbəti uyğun müştərini seçir.
4. Hər bir tranzaksiya müştərinin statusunu `SERVING` olaraq yeniləyir və əməliyyat tamamlandıqda dəyişikliklər bazaya yazılır.

Beləliklə, eyni müştərinin paralel sorğular vasitəsilə iki dəfə çağırılmasının qarşısı alınır.

## Layihənin işə salınması

### Tələblər

Layihəni işə salmaq üçün aşağıdakılar quraşdırılmalıdır:

- JDK 17 və ya daha yeni versiya
- Maven
- PostgreSQL

### 1. Repozitoriyanı klonlaşdırın

```bash
git clone https://github.com/YOUR_USERNAME/smart-queue-api.git
```

`YOUR_USERNAME` hissəsini öz GitHub istifadəçi adınızla əvəz edin.

### 2. Verilənlər bazasını yaradın

PostgreSQL-də aşağıdakı SQL sorğusunu icra edin:

```sql
CREATE DATABASE smart_queue_db;
```

### 3. Verilənlər bazası bağlantısını tənzimləyin

`src/main/resources/application.yml` faylını açın və PostgreSQL bağlantı məlumatlarını daxil edin:

```yaml
spring:
  application:
    name: smart-queue-api

  datasource:
    url: jdbc:postgresql://localhost:5432/smart_queue_db
    username: postgres
    password: ""
    driver-class-name: org.postgresql.Driver

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

server:
  port: 8080
```

Lazım olduqda `username` və `password` dəyərlərini öz PostgreSQL konfiqurasiyanıza uyğun dəyişin.

### 4. Layihəni başladın

Terminalda layihənin əsas qovluğunda aşağıdakı əmri icra edin:

```bash
mvn spring-boot:run
```

Tətbiq başladıqdan sonra aşağıdakı ünvanda əlçatan olacaq:

`http://localhost:8080`

## Swagger API sənədləşdirilməsi

Layihədə API endpoint-lərini yoxlamaq və sınaqdan keçirmək üçün Swagger UI istifadə olunur.

Tətbiqi başladıqdan sonra brauzerdə aşağıdakı ünvanı açın:

`http://localhost:8080/swagger-ui.html`

Swagger vasitəsilə mövcud endpoint-ləri görə və sorğuları birbaşa brauzerdən göndərə bilərsiniz.

## Xəta idarəetməsi (Error Handling)

API zamanı yarana biləcək əsas xətalar uyğun HTTP status kodları ilə idarə olunur:

| HTTP kodu | İzahı |
|---|---|
| 200 OK | Sorğu uğurla icra edildi |
| 201 Created | Yeni müştəri yaradıldı |
| 204 No Content | Müştəri uğurla silindi |
| 400 Bad Request | Sorğu məlumatları yanlışdır |
| 404 Not Found | Müştəri tapılmadı |
| 409 Conflict | Əməliyyat mövcud statusa görə icra edilə bilməz |
| 500 Internal Server Error | Serverdə gözlənilməz xəta baş verdi |

## Müəllif

**Hazırlayan:** Aynur Denikayeva

**Tapşırığı təqdim edən:** NV ProjectLab

**Layihə:** Smart Queue API  
**Backend:** Java / Spring Boot  
**Verilənlər bazası:** PostgreSQL
