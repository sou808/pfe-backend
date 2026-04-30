package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.CalculationRequestDTO;
import com.pfe.carbontracker.dto.CalculationResponseDTO;
import com.pfe.carbontracker.dto.UserStatsDTO;
import com.pfe.carbontracker.service.CalculationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
 
@RestController
@RequestMapping("/api/calculations")
@CrossOrigin(origins = "*")
public class CalculationController {
 
    private final CalculationService calcService;
 
    public CalculationController(CalculationService calcService) {
        this.calcService = calcService;
    }
 
    /**
     * POST /api/calculations
     * Body : CalculationRequestDTO
     * Évalue les formules et persiste le résultat.
     */
    @PostMapping
    public ResponseEntity<CalculationResponseDTO> calculate(
            @AuthenticationPrincipal Long userId,          // injecté par Spring Security
            @Valid @RequestBody CalculationRequestDTO req) {
        CalculationResponseDTO result = calcService.calculate(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }
 
    /**
     * GET /api/calculations?page=0&size=20
     * Historique paginé du user connecté.
     */
    @GetMapping
    public ResponseEntity<Page<CalculationResponseDTO>> getHistory(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(calcService.getHistory(userId, page, size));
    }
 
    /**
     * GET /api/calculations/stats
     * Statistiques agrégées (total bilans, total CO₂e) du user connecté.
     */
    @GetMapping("/stats")
    public ResponseEntity<UserStatsDTO> getStats(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(calcService.getStats(userId));
    }
 
    /**
     * DELETE /api/calculations/{id}
     * Supprime un calcul (vérifie l'ownership).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCalculation(
            @AuthenticationPrincipal Long userId,
            @PathVariable Long id) {
        calcService.deleteCalculation(userId, id);
        return ResponseEntity.noContent().build();
    }
 
    /**
     * DELETE /api/calculations
     * Vide tout l'historique du user connecté.
     */
    @DeleteMapping
    public ResponseEntity<Void> clearHistory(@AuthenticationPrincipal Long userId) {
        calcService.clearHistory(userId);
        return ResponseEntity.noContent().build();
    }
}
