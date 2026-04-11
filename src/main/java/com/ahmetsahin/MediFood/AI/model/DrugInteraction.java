package com.ahmetsahin.MediFood.AI.model;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity // Bu sınıfın bir veritabanı tablosu olduğunu belirtir.
@Table(name = "drug_interactions") // Veritabanındaki tablo adı
@Data // Lombok: Getter, Setter, toString vb. otomatik oluşturur.
@NoArgsConstructor // Parametresiz constructor
@AllArgsConstructor // Tüm parametreli constructor
@Builder // Nesne oluşturmayı kolaylaştırır (DrugInteraction.builder()...build())
public class DrugInteraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "İlaç adı boş olamaz")
    @Size(min = 2, max = 100, message = "İlaç adı 2-100 karakter arasında olmalıdır")
    @Column(nullable = false, unique = true) // İlaç ismi boş olamaz ve tekrar edemez
    private String drugName;

    @NotBlank(message = "JSON yanıtı boş olamaz")
    @Column(columnDefinition = "TEXT", nullable = false) // ÇOK ÖNEMLİ: Uzun JSON verisi için
    private String jsonResponse;

    @CreationTimestamp // Kayıt atıldığı anı otomatik ekler
    private LocalDateTime createdAt;
}
