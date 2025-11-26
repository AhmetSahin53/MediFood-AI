package com.ahmetsahin.MediFood.AI.service;

import com.ahmetsahin.MediFood.AI.model.DrugInteraction;
import com.ahmetsahin.MediFood.AI.repository.DrugInteractionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value; // Bu import önemli!
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GeminiService {

    private final DrugInteractionRepository repository;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    // 1. Anahtarı application.properties dosyasından buraya çekiyoruz
    @Value("${gemini.api.key}")
    private String apiKey;

    public GeminiService(DrugInteractionRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    public String getDrugAnalysis(String drugName) {
        Optional<DrugInteraction> existingData = repository.findByDrugNameIgnoreCase(drugName);
        if (existingData.isPresent()) {
            return existingData.get().getJsonResponse();
        }

        String cleanResponse = callGeminiApi(drugName);

        if (cleanResponse != null && !cleanResponse.contains("Hata")) {
            DrugInteraction newInteraction = DrugInteraction.builder()
                    .drugName(drugName.toLowerCase())
                    .jsonResponse(cleanResponse)
                    .build();
            repository.save(newInteraction);
        }

        return cleanResponse;
    }

    private String callGeminiApi(String drugName) {

        String apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;

        String prompt = String.format("""
            Sen uzman bir diyetisyensin. Kullanıcı '%s' ilacını kullanıyor.
            Cevabı SADECE şu saf JSON formatında ver (Markdown veya ```json kullanma):
            {
              "drug": "%s",
              "avoid": [
                {"food": "Yiyecek Adı", "reason": "Kısa sebep"}
              ],
              "recommend": [
                {"food": "Yiyecek Adı", "reason": "Kısa faydası"}
              ]
            }
            """, drugName, drugName);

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

            return extractCleanJson(rawResponse);
        } catch (Exception e) {
            e.printStackTrace();
            return "{\"error\": \"API bağlantısında hata: " + e.getMessage() + "\"}";
        }
    }

    // extractCleanJson metodu aynı kalacak...
    private String extractCleanJson(String rawResponse) {
        try {
            JsonNode rootNode = objectMapper.readTree(rawResponse);
            String textContent = rootNode.path("candidates").get(0)
                    .path("content")
                    .path("parts").get(0)
                    .path("text").asText();
            return textContent.replace("```json", "").replace("```", "").trim();
        } catch (Exception e) {
            return "{\"error\": \"JSON işlenirken hata oluştu.\"}";
        }
    }
}