package com.ahmetsahin.MediFood.AI.service;

import com.ahmetsahin.MediFood.AI.model.DrugInteraction;
import com.ahmetsahin.MediFood.AI.exception.ApiException;
import com.ahmetsahin.MediFood.AI.exception.RateLimitException;
import com.ahmetsahin.MediFood.AI.repository.DrugInteractionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GeminiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);
    private final DrugInteractionRepository repository;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${gemini.api.key}")
    private String apiKey;

    public GeminiService(DrugInteractionRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    public String getDrugAnalysis(String drugName) {
        // Kullanıcının girdiği (örn: "kalpol")
        String userInputName = drugName.trim();

        // 1. Önce kullanıcının girdiği isimle DB'ye bak (Belki kullanıcı doğru yazmıştır)
        Optional<DrugInteraction> existingData = repository.findByDrugNameIgnoreCase(userInputName);
        if (existingData.isPresent()) {
            logger.info("✅ Veritabanından çekildi: {}", userInputName);
            return existingData.get().getJsonResponse();
        }

        // 2. DB'de yoksa API'ye sor
        logger.info("🌍 Veritabanında yok, API'ye soruluyor: {}", userInputName);
        String cleanResponse = callGeminiApi(userInputName);

        // 3. API'den gelen cevabı analiz et ve DOĞRU İSİMLE kaydet
        if (cleanResponse != null) {
            try {
                // JSON'u parçala ve içindeki 'drug_name' alanını al (Örn: "Calpol")
                JsonNode rootNode = objectMapper.readTree(cleanResponse);
                String officialDrugName = rootNode.path("drug_name").asText();

                // Eğer API isim döndürmezse (hata vs.) mecburen kullanıcının girdiğini kullan
                if (officialDrugName == null || officialDrugName.isEmpty()) {
                    officialDrugName = userInputName;
                }

                // Resmi ismi temizle (Örn: "Calpol" -> "calpol")
                String normalizedOfficialName = officialDrugName.trim();

                // 4. KRİTİK NOKTA: İlacın RESMİ adıyla veritabanını tekrar kontrol et
                // (Kullanıcı 'kalpol' yazdı ama bizde 'calpol' kayıtlı olabilir)
                Optional<DrugInteraction> realEntry = repository.findByDrugNameIgnoreCase(normalizedOfficialName);

                if (realEntry.isPresent()) {
                    logger.info("♻️ Kullanıcı yanlış yazdı ({}) ama doğrusu ({}) bizde var. Var olan kayıt dönülüyor.", userInputName, normalizedOfficialName);
                    return realEntry.get().getJsonResponse();
                }

                // 5. Kayıt yoksa, DOĞRU İSİMLE (calpol) yeni kayıt oluştur
                DrugInteraction newInteraction = new DrugInteraction();
                newInteraction.setDrugName(normalizedOfficialName); // 'kalpol' DEĞİL 'Calpol' kaydediyoruz
                newInteraction.setJsonResponse(cleanResponse);

                // id ve createdAt alanlarını JPA otomatik dolduracak
                repository.save(newInteraction);

                logger.info("💾 Yeni kayıt oluşturuldu. Kaydedilen İsim: {}", normalizedOfficialName);

            } catch (Exception e) {
                logger.error("Veritabanı kayıt işlemi sırasında hata: {}", e.getMessage());
                // Hata olsa bile API cevabını kullanıcıya dön, mağdur olmasın
            }
        }
        return cleanResponse;
    }

    private String callGeminiApi(String drugName) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new ApiException("API anahtarı yapılandırılmamış");
        }

        String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-flash-latest:generateContent?key=" + apiKey;

        // Prompt aynı kalıyor (Hala çok iyi)
        String prompt = String.format("""
            Sen uzman bir eczacısın. Kullanıcı '%s' isminde bir ilaç hakkında bilgi istiyor.
            
            ÖNCELİKLE KONTROL ET: Bu girdiği kelime gerçek, tıbbi literatürde var olan bir ilaç mı? (Yazım yanlışı olsa bile, örn: 'kalpol' -> 'Calpol' ise kabul et).
            Eğer girilen kelime tamamen anlamsızsa veya ilaç değilse;
            SADECE şu JSON'u döndür: {"error": "NOT_FOUND"}
            
            EĞER GERÇEK BİR İLAÇSA (veya ilacın yanlış yazılmış haliyse), şu formatta JSON ver:
            {
              "drug_name": "İlacın RESMİ ve DOĞRU Yazılışı (Örn: 'kalpol' aransa bile buraya 'Calpol' yaz)",
              "description": "5-6 kelimelik kısa tanım.",
              "consumable": {
                "summary": "Tüketilebilecek besin özeti.",
                "items": ["Madde 1", "Madde 2"]
              },
              "forbidden": {
                "summary": "Yasaklı besin özeti.",
                "items": ["Madde 1", "Madde 2"]
              },
              "interaction": {
                "summary": "İlaç etkileşimi özeti.",
                "items": ["Madde 1", "Madde 2"]
              },
              "ai_note": {
                "summary": "Kullanım önerisi özeti.",
                "items": ["Madde 1", "Madde 2"]
              }
            }
            Markdown kullanma, sadece saf JSON ver.
            """, drugName);

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        try {
            String rawResponse = restClient.post()
                    .uri(apiUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            String cleanedJson = extractCleanJson(rawResponse);

            if (cleanedJson.contains("\"error\": \"NOT_FOUND\"")) {
                throw new ApiException("Böyle bir ilaç bulunamadı. Lütfen ismini kontrol edin.");
            }

            return cleanedJson;

        } catch (RestClientException e) {
            String msg = e.getMessage();
            if (msg != null && (msg.contains("429") || msg.contains("RESOURCE_EXHAUSTED"))) {
                throw new RateLimitException("Kota dolu, lütfen bekleyin.", 60);
            }
            throw new ApiException("API hatası: " + e.getMessage(), e);
        } catch (Exception e) {
            if (e.getMessage().contains("Böyle bir ilaç bulunamadı")) {
                throw new ApiException(e.getMessage());
            }
            throw new ApiException("Beklenmeyen hata: " + e.getMessage(), e);
        }
    }

    private String extractCleanJson(String rawResponse) {
        try {
            JsonNode rootNode = objectMapper.readTree(rawResponse);
            String textContent = rootNode.path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text").asText();

            return textContent.replace("```json", "")
                    .replace("```", "")
                    .trim();
        } catch (Exception e) {
            throw new ApiException("Gelen veri okunamadı.");
        }
    }
}