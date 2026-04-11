package com.ahmetsahin.MediFood.AI.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DrugAnalysisRequest {

    @NotBlank(message = "İlaç adı boş olamaz")
    @Size(min = 2, max = 100, message = "İlaç adı 2-100 karakter arasında olmalıdır")
    @Pattern(regexp = "^[a-zA-ZğüşıöçĞÜŞİÖÇ\\s-]+$", message = "İlaç adı sadece harf, tire ve boşluk içerebilir")
    private String drugName;
}

