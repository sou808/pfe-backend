package com.pfe.carbontracker.model;


import jakarta.persistence.*;
 
@Entity
@Table(name = "equipment_preset_values",
       uniqueConstraints = @UniqueConstraint(columnNames = {"equipment_id","var_key"}))
public class EquipmentPresetValue {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    private EquipmentPreset equipment;
 
    @Column(name = "var_key", nullable = false, length = 80)
    private String key;
 
    @Column(nullable = false)
    private Double value;
 
    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public EquipmentPreset getEquipment()      { return equipment; }
    public void setEquipment(EquipmentPreset e){ this.equipment = e; }
    public String getKey()                     { return key; }
    public void setKey(String k)               { this.key = k; }
    public Double getValue()                   { return value; }
    public void setValue(Double v)             { this.value = v; }
}
 