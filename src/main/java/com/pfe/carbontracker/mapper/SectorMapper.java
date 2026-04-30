package com.pfe.carbontracker.mapper;

import com.pfe.carbontracker.dto.SectorDTO;
import com.pfe.carbontracker.model.EquipmentPreset;
import com.pfe.carbontracker.model.EquipmentSpec;
import com.pfe.carbontracker.model.EquipmentPresetValue;
import com.pfe.carbontracker.model.Sector;
import com.pfe.carbontracker.model.ScopeDefinition;
import com.pfe.carbontracker.model.ScopeVariable;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class SectorMapper {

    private SectorMapper() {}

    public static SectorDTO toDTO(Sector sector) {

        SectorDTO dto   = new SectorDTO();
        dto.id          = sector.getId();
        dto.name        = sector.getName();         // String ← getName()
        dto.description = sector.getDescription();
        dto.icon        = sector.getIcon();         // String ← getIcon()   (corrigé : était getTitle() + type Long)
        dto.color       = sector.getColor();        // String ← getColor()  (corrigé : était getSector() + type Sector)
        dto.unitLabel   = sector.getUnitLabel();

        dto.scopes = sector.getScopes()
            .stream()
            .map(SectorMapper::mapScope)
            .collect(Collectors.toList());

        dto.equipments = sector.getEquipments()
            .stream()
            .map(SectorMapper::mapEquipment)
            .collect(Collectors.toList());

        return dto;
    }

    // ── Scope ─────────────────────────────────────────────────────────────────
    private static SectorDTO.ScopeDTO mapScope(ScopeDefinition sc) {
        SectorDTO.ScopeDTO sdto = new SectorDTO.ScopeDTO();
        sdto.id          = sc.getId();
        sdto.label       = sc.getLabel();
        sdto.title       = sc.getTitle();
        sdto.description = sc.getDescription();
        sdto.formula     = sc.getFormula();
        sdto.unit        = sc.getUnit();

        sdto.vars = sc.getVars()
            .stream()
            .map(SectorMapper::mapVar)
            .collect(Collectors.toList());

        return sdto;
    }

    // ── Variable ──────────────────────────────────────────────────────────────
    private static SectorDTO.VarDTO mapVar(ScopeVariable v) {
        SectorDTO.VarDTO vdto = new SectorDTO.VarDTO();
        vdto.id          = v.getId();
        vdto.key         = v.getKey();
        vdto.description = v.getDescription();
        return vdto;
    }

    // ── Équipement ────────────────────────────────────────────────────────────
    private static SectorDTO.EquipmentDTO mapEquipment(EquipmentPreset eq) {
        SectorDTO.EquipmentDTO edto = new SectorDTO.EquipmentDTO();
        edto.id           = eq.getId();
        edto.name         = eq.getName();
        edto.manufacturer = eq.getManufacturer();
        edto.family       = eq.getFamily();
        edto.category     = eq.getCategory();

        edto.specs = eq.getSpecs()
            .stream()
            .map(SectorMapper::mapSpec)
            .collect(Collectors.toList());

        Map<String, Double> pv = new HashMap<>();
        eq.getPresetValues().forEach(p -> pv.put(p.getKey(), p.getValue()));
        edto.presetValues = pv;

        return edto;
    }

    // ── Spec ──────────────────────────────────────────────────────────────────
    private static SectorDTO.SpecDTO mapSpec(EquipmentSpec sp) {
        SectorDTO.SpecDTO spdto = new SectorDTO.SpecDTO();
        spdto.label = sp.getLabel();
        spdto.value = sp.getValue();
        spdto.icon  = sp.getIcon();
        return spdto;
    }
}