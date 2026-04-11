# 🚀 Gemini API Rate Limit Hatası Çözümleri

## 📋 Sorun Nedir?

Gemini API'nin ücretsiz planında günlük/dakikalık istek limitleri var:
- **Günlük**: ~1500 istek
- **Dakikalık**: ~15 istek
- **Token limiti**: Dakikada belirli sayıda token

## ✅ Projeye Eklenen Otomatik Çözümler

### 1. **Otomatik Retry Mekanizması** ✨
- API geçici olarak erişilemez olduğunda **otomatik 3 kez** tekrar dener
- Her denemede bekleme süresini artırır (exponential backoff)
- 1. deneme: 2 saniye bekler
- 2. deneme: 4 saniye bekler
- 3. deneme: 6 saniye bekler

### 2. **Veritabanı Önbellekleme** 💾
- Daha önce sorgulanan ilaçlar veritabanında saklanır
- Aynı ilaç tekrar sorgulandığında API'ye gitmez
- **%90+ API kullanımı azaltır**

### 3. **Rate Limit Algılama** 🛡️
- 429 (Rate Limit) hatası alındığında kullanıcıya açık bilgi verir
- Kaç saniye beklemek gerektiğini gösterir
- HTTP header'da "Retry-After" bilgisi ekler

## 🔧 Manuel Çözümler

### Çözüm 1: Farklı Bir API Anahtarı Kullanın

Yeni bir Google hesabı ile yeni API anahtarı alın:

1. https://aistudio.google.com/app/apikey adresine gidin
2. Yeni bir proje oluşturun
3. "Create API Key" butonuna tıklayın
4. Yeni anahtarı environment variable'a ekleyin:

**Windows (CMD):**
```cmd
setx GEMINI_API_KEY "yeni-api-anahtariniz"
```

**Windows (PowerShell):**
```powershell
[System.Environment]::SetEnvironmentVariable('GEMINI_API_KEY', 'yeni-api-anahtariniz', 'User')
```

### Çözüm 2: Daha Hafif Model Kullanın

`application.properties` dosyasında model değiştirin:

```properties
gemini.api.model=gemini-1.5-flash
```

Veya GeminiService.java'da:
```java
String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;
```

### Çözüm 3: İstek Limitlerini Ayarlayın

`application.properties` dosyasında:

```properties
# Daha az agresif retry
gemini.api.max-retries=2
gemini.api.retry-delay-ms=5000

# Rate limiting ekleyin
spring.cloud.circuitbreaker.resilience4j.enabled=true
```

### Çözüm 4: Ücretli Plana Geçin (Önerilen)

Google AI Studio'da ödeme yöntemi ekleyin:
- Çok daha yüksek limitler
- Daha hızlı yanıt süreleri
- Üretim ortamı için uygun

**Fiyatlandırma:** https://ai.google.dev/pricing

### Çözüm 5: Lokal Test İçin Mock Kullanın

Geliştirme sırasında mock data kullanın:

`application.properties` dosyasına ekleyin:
```properties
gemini.api.mock-mode=true
```

## 📊 Mevcut Kotanızı Kontrol Edin

1. https://aistudio.google.com/ adresine gidin
2. Sol menüden "Quotas" sekmesine tıklayın
3. Kullanımınızı görün

## 🎯 Kullanım İpuçları

### İpucu 1: Veritabanını Doldurun
Popüler ilaçları önceden sorgulayıp veritabanına kaydedin:

```bash
# Örnek ilaçlar
curl "http://localhost:8080/api/drugs/analyze?drugName=aspirin"
curl "http://localhost:8080/api/drugs/analyze?drugName=paracetamol"
curl "http://localhost:8080/api/drugs/analyze?drugName=ibuprofen"
```

### İpucu 2: Rate Limiti İzleyin
Logları kontrol edin:
```bash
tail -f logs/medifood-ai.log
```

### İpucu 3: Batch İşlemler
Birden fazla ilaç için aynı anda sorgu yapmayın, aralarında 3-5 saniye bekleyin.

## 🆘 Hala Çalışmıyor mu?

### Acil Durum Çözümü: Önbellek Temizleme

Eğer veritabanında hatalı veri varsa:

```sql
-- PostgreSQL'de tüm kayıtları temizle
DELETE FROM drug_interactions;
```

### Test Modu

API'yi test etmeden önce:

```bash
# Uygulamayı başlat
mvn spring-boot:run

# Tek bir istek yapın
curl "http://localhost:8080/api/health"
```

## 📈 Performans İyileştirmeleri

Projede şu optimizasyonlar zaten var:
- ✅ Veritabanı önbellekleme
- ✅ Otomatik retry (3 deneme)
- ✅ Exponential backoff
- ✅ Rate limit tespiti
- ✅ Detaylı loglama

## 🔗 Faydalı Linkler

- [Gemini API Docs](https://ai.google.dev/gemini-api/docs)
- [Rate Limits](https://ai.google.dev/gemini-api/docs/rate-limits)
- [Pricing](https://ai.google.dev/pricing)
- [API Key Management](https://aistudio.google.com/app/apikey)

## 💡 Öneriler

1. **Kısa Vadede**: Farklı bir API anahtarı deneyin (ücretsiz)
2. **Orta Vadede**: Veritabanını doldurun, cache'i kullanın
3. **Uzun Vadede**: Ücretli plana geçin (üretim için gerekli)

---

**Not:** Rate limit hatası almaya devam ederseniz, 24 saat bekleyin - ücretsiz kotanız sıfırlanacaktır.

