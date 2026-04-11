package com.ahmetsahin.MediFood.AI.controller;

import com.ahmetsahin.MediFood.AI.dto.DrugAnalysisRequest;
import com.ahmetsahin.MediFood.AI.exception.InvalidInputException;
import com.ahmetsahin.MediFood.AI.service.GeminiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drugs")
@CrossOrigin(origins = "*")
@Validated
public class DrugController {

    private static final Logger logger = LoggerFactory.getLogger(DrugController.class);

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public DrugController(GeminiService geminiService, ObjectMapper objectMapper) {
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/analyze")
    public ResponseEntity<Object> analyzeDrug(
            @RequestParam
            @NotBlank(message = "İlaç adı boş olamaz")
            @Size(min = 2, max = 100, message = "İlaç adı 2-100 karakter arasında olmalıdır")
            @Pattern(regexp = "^[a-zA-ZğüşıöçĞÜŞİÖÇ\\s-]+$", message = "İlaç adı sadece harf, tire ve boşluk içerebilir")
            String name) {

        logger.info("İlaç analizi başlatıldı: {}", name);

        // İlaç adını temizle
        String cleanedName = name.trim();

        if (cleanedName.isEmpty()) {
            logger.warn("Boş ilaç adı gönderildi");
            throw new InvalidInputException("İlaç adı boş olamaz");
        }

        // 1. Servisten String (Yazı) olarak cevabı al
        String jsonString = geminiService.getDrugAnalysis(cleanedName);

        try {
            // 2. Bu yazıyı "Gerçek JSON Nesnesine" çevir
            Object jsonObject = objectMapper.readTree(jsonString);

            logger.info("İlaç analizi başarıyla tamamlandı: {}", cleanedName);
            // 3. Nesne olarak dön (Böylece application.properties ayarı çalışacak)
            return ResponseEntity.ok(jsonObject);

        } catch (Exception e) {
            logger.error("JSON dönüştürme hatası: {}", e.getMessage());
            // Eğer çeviremezse düz yazı olarak dön (Hata durumunda)
            return ResponseEntity.ok(jsonString);
        }
    }

    @PostMapping("/analyze")
    public ResponseEntity<Object> analyzeDrugPost(@Valid @RequestBody DrugAnalysisRequest request) {

        logger.info("İlaç analizi başlatıldı (POST): {}", request.getDrugName());

        // 1. Servisten String (Yazı) olarak cevabı al
        String jsonString = geminiService.getDrugAnalysis(request.getDrugName().trim());

        try {
            // 2. Bu yazıyı "Gerçek JSON Nesnesine" çevir
            Object jsonObject = objectMapper.readTree(jsonString);

            logger.info("İlaç analizi başarıyla tamamlandı (POST): {}", request.getDrugName());
            // 3. Nesne olarak dön
            return ResponseEntity.ok(jsonObject);

        } catch (Exception e) {
            logger.error("JSON dönüştürme hatası (POST): {}", e.getMessage());
            return ResponseEntity.ok(jsonString);
        }
    }
}