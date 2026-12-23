# backfill

Diş klinikleri için online randevu sistemi. Amacı, iptal edilen randevudan boşalan saati bekleme listesindeki uygun kişiye teklif ederek yeniden doldurmak.

> Proje parça parça ekleniyor. Şu an randevu altyapısı hazır. Giriş ve yetkiler, ekranlar, bekleme listesi ve raporlar sırada.

## Şu an neler var?

- Hekim, hizmet, çalışma saati ve izin yönetimi
- 15 dakikalık aralıklarla boş saat hesabı
- Randevu alma ve iptal kuralları

## Aynı saat iki kişiye nasıl verilmiyor?

1. Randevu işlemi önce hekimin satırını kilitler, takvimi ancak ondan sonra okur. Aynı hekime gelen istekler sıraya girer.
2. PostgreSQL `EXCLUDE` kısıtı, kodda bir hata olsa bile çakışan kaydı reddeder.

[`BookingServiceTest`](backend/src/test/java/com/backfill/appointment/BookingServiceTest.java) aynı saate aynı anda 20 istek gönderir: yalnızca biri başarılı olur.

## Testler

Java 21 ve çalışan bir Docker gerekir. Testler gerçek PostgreSQL kullanır.

```bash
cd backend
./mvnw test
```

## Teknolojiler

Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, JUnit, Testcontainers
