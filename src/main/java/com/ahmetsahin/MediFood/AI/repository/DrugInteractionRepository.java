package com.ahmetsahin.MediFood.AI.repository;

import com.ahmetsahin.MediFood.AI.model.DrugInteraction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DrugInteractionRepository extends JpaRepository<DrugInteraction, Long> {

    Optional<DrugInteraction> findByDrugNameIgnoreCase(String drugName);
}
