package com.ahmetsahin.MediFood.AI.controller;

import com.ahmetsahin.MediFood.AI.service.GeminiService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drugs")
@CrossOrigin(origins = "*")
public class DrugController {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper; // Dönüştürücü eklendi

    public DrugController(GeminiService geminiService, ObjectMapper objectMapper) {
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/analyze")
    public ResponseEntity<Object> analyzeDrug(@RequestParam String name) {
        // 1. Servisten String (Yazı) olarak cevabı al
        String jsonString = geminiService.getDrugAnalysis(name);

        try {
            // 2. Bu yazıyı "Gerçek JSON Nesnesine" çevir
            Object jsonObject = objectMapper.readTree(jsonString);

            // 3. Nesne olarak dön (Böylece application.properties ayarı çalışacak)
            return ResponseEntity.ok(jsonObject);

        } catch (Exception e) {
            // Eğer çeviremezse düz yazı olarak dön (Hata durumunda)
            return ResponseEntity.ok(jsonString);
        }
    }
}