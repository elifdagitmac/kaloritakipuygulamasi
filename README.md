# Kalori Takip Uygulaması

Yediğini düz yazı olarak yazıyorsun, uygulama kalorisini hesaplayıp kaydediyor.
Android için Java ile yazıldı, veriler telefondaki SQLite veritabanında tutuluyor.

Piri Reis Üniversitesi, Bilgisayar Programcılığı, **Nesneye Dayalı Programlama 2 (BIP 2037)** dersi projesi.

**Ekip:** Elif Nur Dağıtmaç, Çınar Ali Kaya

## Ekran görüntüleri

| Bugün | Öğünler kayıtlı | Haftalık |
|---|---|---|
| <img src="docs/bugun-bos.png" width="220"> | <img src="docs/bugun.png" width="220"> | <img src="docs/haftalik-2.png" width="220"> |

## Neler yapabiliyor?

- **Bugün:** Öğünü yaz (örn. `1 tabak makarna, 2 dilim ekmek`), kaydet. Öğünler ve günlük toplam, 2000 kcal hedefe göre görünür.
- **Haftalık:** Son 7 günün toplamı ve günlük ortalaması.
- **Fotoğraf:** Öğüne kamera ile fotoğraf eklenir ve telefonda saklanır (yemek tanıma yok).
- **Yeni besin:** Tabloda olmayan bir besin yazılırsa uygulama porsiyon gramını ve 100 g'daki kaloriyi sorar, tabloya ekler ve hesabı yeniler.
- **Silme:** Bir öğüne uzun basınca silinir.

## Kalori nasıl hesaplanıyor?

1. Yazı virgül, noktalı virgül ve satır sonundan parçalara ayrılır.
2. Her parçada miktar ve besin adı bulunur. Türkçe harfler sadeleştirilir, "ekmeği" de "ekmek" olarak bulunur.
3. `200 g` veya `250 ml` yazılırsa o miktar kullanılır. `dilim`, `tabak`, `bardak` gibi kelimeler yazılırsa besinin tablodaki hazır porsiyon değeri kullanılır (ekmek 25 g, makarna 150 g, su 200 ml).
4. Kalori = miktar × 100 g'daki kalori ÷ 100.

Örnek: `1 tabak makarna, 2 dilim ekmek` → makarna 237 + ekmek 133 = **370 kcal**.

Henüz tanımadığı bir ifade: "yarım bardak". Bunun yerine `0,5 bardak` yazılabilir.

## Kodda kullanılan yapılar

- **Kalıtım:** `Yiyecek` ve `Icecek` → `Besin`; `Ogun` ve `OgunKalemi` → `Kayit`; `MainActivity` ve `HaftalikActivity` → `TemelActivity`
- **Soyut sınıf:** `Kayit`, `Besin`, `TemelActivity`
- **Arayüz:** `Depo<T>` (`BesinDeposu`, `OgunDeposu`)
- **Kapsülleme:** private alanlar ve getter metotları
- **Çok biçimlilik:** `ozet()`, `getTur()`, `birim()` metotları alt sınıflarda farklı çalışır

## Veritabanı

SQLite, üç tablo:

- `besin_tablo`: yaklaşık 80 hazır besin (ad, tür, porsiyon, 100 g'daki kalori)
- `ogun`: günün öğünleri
- `ogun_kalemi`: öğünün içindeki besinler (öğün silinince kalemleri de silinir)

## Proje yapısı

```
app/src/main/java/com/example/kaloritakipuygulamasi/
  MainActivity, HaftalikActivity, TemelActivity, OgunAdaptoru
  model/   Kayit, Besin, Yiyecek, Icecek, Ogun, OgunKalemi
  db/      VeriTabani, BesinDeposu, OgunDeposu, Depo
  hesap/   KaloriHesaplayici, HesapSonucu
```

## Çalıştırma

1. Projeyi Android Studio ile aç.
2. Gradle senkronizasyonunun bitmesini bekle.
3. Emülatörde veya bağlı telefonda **Run** ile çalıştır.

## Bilinen sınırlar

- Kalori değerleri yaklaşıktır.
- Günlük hedef 2000 kcal olarak sabittir.
- Fotoğraftan besin tanıma yoktur.
- Mağazaya yüklemek için imzalı sürüm henüz hazırlanmadı.
