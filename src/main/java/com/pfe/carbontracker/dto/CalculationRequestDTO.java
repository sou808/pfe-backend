package com.pfe.carbontracker.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

public class CalculationRequestDTO {

   @NotNull(message = "sectorId obligatoire")
   public Long sectorId;

   @NotNull(message = "equipmentId obligatoire")
   public Long equipmentId;

   @Min(value = 1, message = "La quantité doit être ≥ 1")
   public int quantity = 1;

   // Scopes sélectionnés par l'utilisateur (0=Scope1, 1=Scope2, 2=Scope3)
   @NotNull
   public List<Integer> selectedScopes;

   // Variables saisies par l'utilisateur { "heures_vol": 3200, ... }
   @NotNull
   public Map<String, Double> inputs;
}