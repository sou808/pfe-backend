package com.pfe.carbontracker.dto;


import java.time.LocalDateTime;
import java.util.Map;

public class CalculationResponseDTO {
   public Long          id;
   public String        sectorName;
   public String        equipmentName;
   public int           quantity;
   public double        scope1;
   public double        scope2;
   public double        scope3;
   public double        total;
   public LocalDateTime calculatedAt;
   public Map<String, Double> inputs;   // pour audit trail côté front si besoin
}