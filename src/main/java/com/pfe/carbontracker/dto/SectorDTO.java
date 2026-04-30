package com.pfe.carbontracker.dto;

import java.util.List;
import java.util.Map;

public class SectorDTO {

    public Long   id;
    public String name;           // String  ← getName()
    public String description;
    public String icon;           // String  ← getIcon()   (était Long  → ERREUR)
    public String color;          // String  ← getColor()  (était Sector → ERREUR)
    public String unitLabel;
    public List<ScopeDTO>     scopes;
    public List<EquipmentDTO> equipments;

    // ── Scope ─────────────────────────────────────────────────────────────
    public static class ScopeDTO {
        public Long   id;
        public String label;
        public String title;
        public String description;
        public String formula;
        public String unit;
        public List<VarDTO> vars;
    }

    // ── Variable de formule ───────────────────────────────────────────────
    public static class VarDTO {
        public Long   id;
        public String key;
        public String description;
    }

    // ── Équipement ────────────────────────────────────────────────────────
    public static class EquipmentDTO {
        public Long   id;
        public String name;
        public String manufacturer;
        public String family;
        public String category;
        public List<SpecDTO>        specs;
        public Map<String, Double>  presetValues;
    }

    // ── Spec technique ────────────────────────────────────────────────────
    public static class SpecDTO {
        public String label;
        public String value;
        public String icon;
    }
}