package com.pfe.carbontracker.service;

import com.pfe.carbontracker.dto.CalculationRequestDTO;
import com.pfe.carbontracker.dto.CalculationResponseDTO;
import com.pfe.carbontracker.dto.UserStatsDTO;
import com.pfe.carbontracker.model.*;
import com.pfe.carbontracker.repository.CalculationRepository;
import com.pfe.carbontracker.repository.EquipmentPresetRepository;
import com.pfe.carbontracker.repository.SectorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
 
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
 
@Service
public class CalculationService {
 
    private final CalculationRepository  calcRepo;
    private final SectorRepository       sectorRepo;
    private final EquipmentPresetRepository eqRepo;
 
    public CalculationService(CalculationRepository calcRepo,
                              SectorRepository sectorRepo,
                              EquipmentPresetRepository eqRepo) {
        this.calcRepo   = calcRepo;
        this.sectorRepo = sectorRepo;
        this.eqRepo     = eqRepo;
    }
 
    // ── Effectuer un calcul et le persister ──────────────────────────────────
    @Transactional
    public CalculationResponseDTO calculate(Long userId, CalculationRequestDTO req) {
 
        Sector sector = sectorRepo.findById(req.sectorId)
            .orElseThrow(() -> new IllegalArgumentException("Secteur introuvable: " + req.sectorId));
 
        EquipmentPreset equipment = eqRepo.findById(req.equipmentId)
            .orElseThrow(() -> new IllegalArgumentException("Équipement introuvable: " + req.equipmentId));
 
        // Construire les valeurs = preset + overrides utilisateur + nb_appareils
        Map<String, Double> values = new HashMap<>();
        equipment.getPresetValues().forEach(pv -> values.put(pv.getKey(), pv.getValue()));
        if (req.inputs != null) values.putAll(req.inputs);
        values.put("nb_appareils", (double) req.quantity);
 
        // Évaluer chaque scope sélectionné
        List<ScopeDefinition> scopes = sector.getScopes();
        double[] results = new double[3];
        for (int i = 0; i < scopes.size() && i < 3; i++) {
            if (req.selectedScopes != null && req.selectedScopes.contains(i)) {
                results[i] = evaluateFormula(scopes.get(i).getFormula(), values);
            }
        }
        double total = results[0] + results[1] + results[2];
 
        // Persister le calcul
        Calculation calc = new Calculation();
        calc.setUserId(userId);
        calc.setSectorId(sector.getId());
        calc.setSectorName(sector.getName());
        calc.setEquipmentId(equipment.getId());
        calc.setEquipmentName(equipment.getName());
        calc.setQuantity(req.quantity);
        calc.setScope1(results[0]);
        calc.setScope2(results[1]);
        calc.setScope3(results[2]);
        calc.setTotal(total);
 
        // Persister les inputs (audit trail)
        if (req.inputs != null) {
            req.inputs.forEach((k, v) -> {
                CalculationInput input = new CalculationInput();
                input.setCalculation(calc);
                input.setKey(k);
                input.setValue(v);
                calc.getInputs().add(input);
            });
        }
 
        Calculation saved = calcRepo.save(calc);
        return toResponseDTO(saved, req.inputs);
    }
 
    // ── Historique paginé ────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public Page<CalculationResponseDTO> getHistory(Long userId, int page, int size) {
        return calcRepo
            .findByUserIdOrderByCalculatedAtDesc(userId, PageRequest.of(page, size))
            .map(c -> toResponseDTO(c, null));
    }
 
    // ── Statistiques agrégées ────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public UserStatsDTO getStats(Long userId) {
        UserStatsDTO stats = new UserStatsDTO();
        stats.totalCalcs = calcRepo.countByUserId(userId);
        stats.totalCO2   = calcRepo.sumTotalByUserId(userId);
        return stats;
    }
 
    // ── Suppression (ownership check) ───────────────────────────────────────
    @Transactional
    public void deleteCalculation(Long userId, Long calcId) {
        if (!calcRepo.existsByIdAndUserId(calcId, userId)) {
            throw new SecurityException("Accès non autorisé au calcul " + calcId);
        }
        calcRepo.deleteById(calcId);
    }
 
    // ── Vider tout l'historique d'un utilisateur ─────────────────────────────
    @Transactional
    public void clearHistory(Long userId) {
        List<Calculation> all = calcRepo
            .findByUserIdOrderByCalculatedAtDesc(userId, PageRequest.of(0, Integer.MAX_VALUE))
            .getContent();
        calcRepo.deleteAll(all);
    }
 
    // ── Évaluation sécurisée de formule ──────────────────────────────────────
    private double evaluateFormula(String formula, Map<String, Double> values) {
        try {
            String expr = formula;
            // Remplacer les variables par leurs valeurs numériques (du plus long au plus court)
            List<String> keys = values.keySet().stream()
                .sorted((a, b) -> b.length() - a.length())
                .collect(Collectors.toList());
            for (String k : keys) {
                expr = expr.replaceAll("\\b" + k + "\\b",
                        "(" + values.getOrDefault(k, 0.0) + ")");
            }
            // Valider que l'expression ne contient que des opérations arithmétiques
            if (!expr.matches("[\\d\\s+\\-*/().,E]+")) {
                System.err.println("[WARN] Variables non résolues dans: " + expr);
                return 0.0;
            }
            // Évaluation via ScriptEngine (Java 15+: remplacer par expression4j ou jexl si nécessaire)
            javax.script.ScriptEngine engine =
                new javax.script.ScriptEngineManager().getEngineByName("JavaScript");
            Object result = engine.eval(expr);
            return result instanceof Number ? ((Number) result).doubleValue() : 0.0;
        } catch (Exception e) {
            System.err.println("[ERROR] Évaluation formule: " + e.getMessage());
            return 0.0;
        }
    }
 
    // ── Conversion Calculation → DTO ─────────────────────────────────────────
    private CalculationResponseDTO toResponseDTO(Calculation c, Map<String, Double> inputs) {
        CalculationResponseDTO dto = new CalculationResponseDTO();
        dto.id            = c.getId();
        dto.sectorName    = c.getSectorName();
        dto.equipmentName = c.getEquipmentName();
        dto.quantity      = c.getQuantity();
        dto.scope1        = c.getScope1();
        dto.scope2        = c.getScope2();
        dto.scope3        = c.getScope3();
        dto.total         = c.getTotal();
        dto.calculatedAt  = c.getCalculatedAt();
        dto.inputs        = inputs;
        return dto;
    }
}