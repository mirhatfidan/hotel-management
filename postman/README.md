# Postman Collection — Hotel Management API

Bu klasör, API'yi elle test etmek için hazır bir Postman koleksiyonu içerir.

## Import

1. Postman → **Import** → `Hotel-Management.postman_collection.json` dosyasını seçin.
2. API'nin ayakta olduğundan emin olun: proje kökünde `docker compose up --build` (API: `http://localhost:8080`).

## Değişkenler (koleksiyon düzeyinde)

| Değişken | Varsayılan | Açıklama |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | API adresi. Farklı ortam için değiştirin. |
| `hotelId` | *(otomatik)* | **Create Hotel** çalışınca doldurulur. |
| `guestId` | *(otomatik)* | **Create Guest** çalışınca doldurulur. |

## Önerilen akış (uçtan uca)

İstekleri şu sırayla çalıştırın; id'ler otomatik taşınır:

1. **Hotels → Create Hotel** → `hotelId` kaydedilir
2. **Hotels → Get All / Get by Id / Update**
3. **Guests → Create Guest** (kayıtlı `hotelId`'yi kullanır) → `guestId` kaydedilir
4. **Guests → List / Get by Id / Update**
5. **Hotels → Delete Hotel** → **409** (aktif misafir var, silinmez)
6. **Guests → Delete Guest** → sonra **Hotels → Delete Hotel** → başarılı

> İpucu: Koleksiyonu tek seferde çalıştırmak için Postman **Collection Runner**'ı kullanabilirsiniz. Her istekte durum kodu kontrolleri (test script) mevcuttur.

## Filtre / sıralama / sayfalama

**List Guests** isteğinde `lastName`, `voucherNumber`, `hotelId` query parametreleri varsayılan olarak kapalıdır (disabled). Denemek için Postman'de ilgili satırın kutucuğunu işaretleyin.
