# MediFood-AI - Validation ve Hata Ayıklama Dokümantasyonu

## 📋 Eklenen Özellikler

### 1. **Validation (Doğrulama)**
- İlaç adı boş olamaz
- İlaç adı 2-100 karakter arasında olmalı
- İlaç adı sadece harf, tire ve boşluk içerebilir
- Türkçe karakter desteği (ğüşıöçĞÜŞİÖÇ)

### 2. **Hata Yönetimi (Exception Handling)**
- **ApiException**: API bağlantı hataları için
- **InvalidInputException**: Geçersiz girdi hataları için
- **DrugNotFoundException**: İlaç bulunamadığında
- **GlobalExceptionHandler**: Tüm hataları yakalayan merkezi handler

### 3. **Logging (Günlük Kayıtları)**
- Console ve dosya logları
- DEBUG seviyesinde uygulama logları
- `logs/medifood-ai.log` dosyasına otomatik kayıt

### 4. **Yeni Endpoint'ler**

#### GET Request (Mevcut)
```bash
GET /api/drugs/analyze?name=aspirin
```

#### POST Request (Yeni)
```bash
POST /api/drugs/analyze
Content-Type: application/json

{
  "drugName": "aspirin"
}
```

#### Health Check (Yeni)
```bash
GET /api/health
```

## 🧪 Test Senaryoları

### ✅ Başarılı İstek
```bash
curl -X GET "http://localhost:8080/api/drugs/analyze?name=aspirin"
```

### ❌ Boş İlaç Adı
```bash
curl -X GET "http://localhost:8080/api/drugs/analyze?name="
```
**Beklenen Yanıt:**
```json
{
  "timestamp": "2025-12-20T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Girdi doğrulama hatası",
  "path": "/api/drugs/analyze",
  "details": ["İlaç adı boş olamaz"]
}
```

### ❌ Çok Kısa İlaç Adı
```bash
curl -X GET "http://localhost:8080/api/drugs/analyze?name=a"
```
**Beklenen Yanıt:**
```json
{
  "timestamp": "2025-12-20T10:30:00",
  "status": 400,
  "error": "Invalid Input",
  "message": "İlaç adı en az 2 karakter olmalıdır",
  "path": "/api/drugs/analyze",
  "details": []
}
```

### ❌ Geçersiz Karakterler
```bash
curl -X GET "http://localhost:8080/api/drugs/analyze?name=aspirin123"
```
**Beklenen Yanıt:**
```json
{
  "timestamp": "2025-12-20T10:30:00",
  "status": 400,
  "error": "Constraint Violation",
  "message": "Kısıtlama ihlali",
  "path": "/api/drugs/analyze",
  "details": ["İlaç adı sadece harf, tire ve boşluk içerebilir"]
}
```

### ✅ POST İsteği
```bash
curl -X POST "http://localhost:8080/api/drugs/analyze" \
  -H "Content-Type: application/json" \
  -d '{"drugName": "parol"}'
```

### ❌ POST - Geçersiz JSON
```bash
curl -X POST "http://localhost:8080/api/drugs/analyze" \
  -H "Content-Type: application/json" \
  -d '{"drugName": ""}'
```
**Beklenen Yanıt:**
```json
{
  "timestamp": "2025-12-20T10:30:00",
  "status": 400,
  "error": "Validation Error",
  "message": "Girdi doğrulama hatası",
  "path": "/api/drugs/analyze",
  "details": ["İlaç adı boş olamaz"]
}
```

## 📁 Eklenen Dosyalar

### DTO (Data Transfer Object)
- `DrugAnalysisRequest.java` - İlaç analizi için request DTO
- `ErrorResponse.java` - Hata yanıtları için DTO
- `SuccessResponse.java` - Başarılı yanıtlar için DTO

### Exception
- `ApiException.java` - API hataları
- `InvalidInputException.java` - Girdi hataları
- `DrugNotFoundException.java` - İlaç bulunamadı hatası
- `GlobalExceptionHandler.java` - Merkezi hata yöneticisi

### Config
- `ValidationConfig.java` - Validation yapılandırması

### Controller
- `HealthController.java` - Sağlık kontrolü endpoint'i

### Resources
- `messages.properties` - Türkçe hata mesajları

## 🔍 Loglama

Loglar hem konsola hem de `logs/medifood-ai.log` dosyasına yazılır:

```
2025-12-20 10:30:00 - İlaç analizi başlatıldı: aspirin
2025-12-20 10:30:01 - İlaç veritabanında bulunamadı, API'ye istek atılıyor: aspirin
2025-12-20 10:30:02 - Gemini API'ye istek gönderiliyor: aspirin
2025-12-20 10:30:03 - Gemini API'den yanıt alındı
2025-12-20 10:30:03 - JSON başarıyla ayrıştırıldı
2025-12-20 10:30:03 - İlaç bilgisi veritabanına kaydedildi: aspirin
2025-12-20 10:30:03 - İlaç analizi başarıyla tamamlandı: aspirin
```

## 🛠️ Yapılandırma

`application.properties` dosyasına eklenenler:
```properties
# Logging ayarları
logging.level.com.ahmetsahin.MediFood.AI=DEBUG
logging.file.name=logs/medifood-ai.log

# Server error handling
server.error.include-message=always
server.error.include-binding-errors=always
```

## 🎯 Özellikler

1. **Otomatik Validation**: Spring Boot validation annotations kullanılarak otomatik doğrulama
2. **Merkezi Hata Yönetimi**: Tüm hatalar tek bir yerde yönetiliyor
3. **Detaylı Logging**: Her işlem için ayrıntılı log kaydı
4. **Türkçe Hata Mesajları**: Kullanıcı dostu Türkçe hata mesajları
5. **API Hata Yakalama**: Gemini API hatalarını düzgün yönetme
6. **Database Hata Yönetimi**: Veritabanı hatalarını yakalama

## 🚀 Projeyi Çalıştırma

```bash
# Maven ile derleme
mvnw clean install

# Projeyi çalıştırma
mvnw spring-boot:run
```

## ✅ Kontrol Listesi

- ✅ Input validation eklendi
- ✅ Exception handling eklendi
- ✅ Logging yapılandırıldı
- ✅ Error response DTO'ları oluşturuldu
- ✅ Global exception handler eklendi
- ✅ Health check endpoint'i eklendi
- ✅ Türkçe hata mesajları eklendi
- ✅ POST endpoint eklendi
package com.ahmetsahin.MediFood.AI.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("message", "MediFood-AI servisi çalışıyor");
        health.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(health);
    }
}

