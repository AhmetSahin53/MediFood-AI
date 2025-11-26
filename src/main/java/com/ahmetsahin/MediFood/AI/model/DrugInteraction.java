package com.ahmetsahin.MediFood.AI.model;
import jakarta.persistence.*;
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

    @Column(nullable = false, unique = true) // İlaç ismi boş olamaz ve tekrar edemez
    private String drugName;

    @Column(columnDefinition = "TEXT", nullable = false) // ÇOK ÖNEMLİ: Uzun JSON verisi için
    private String jsonResponse;

    @CreationTimestamp // Kayıt atıldığı anı otomatik ekler
    private LocalDateTime createdAt;
}
