package com.pfe.carbontracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipment_presets")
public class EquipmentPreset {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id", nullable = false)
    private Sector sector;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100) private String manufacturer;
    @Column(length = 100) private String family;
    @Column(length = 100) private String category;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<EquipmentSpec> specs = new ArrayList<>();

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EquipmentPresetValue> presetValues = new ArrayList<>();

    public Long getId()                                        { return id; }
    public void setId(Long id)                                 { this.id = id; }
    public Sector getSector()                                  { return sector; }
    public void setSector(Sector s)                            { this.sector = s; }
    public String getName()                                    { return name; }
    public void setName(String n)                              { this.name = n; }
    public String getManufacturer()                            { return manufacturer; }
    public void setManufacturer(String m)                      { this.manufacturer = m; }
    public String getFamily()                                  { return family; }
    public void setFamily(String f)                            { this.family = f; }
    public String getCategory()                                { return category; }
    public void setCategory(String c)                          { this.category = c; }
    public LocalDateTime getCreatedAt()                        { return createdAt; }
    public List<EquipmentSpec> getSpecs()                      { return specs; }
    public void setSpecs(List<EquipmentSpec> specs)            { this.specs = specs; }       // ← setter requis
    public List<EquipmentPresetValue> getPresetValues()        { return presetValues; }
    public void setPresetValues(List<EquipmentPresetValue> pv) { this.presetValues = pv; }   // ← setter requis
}