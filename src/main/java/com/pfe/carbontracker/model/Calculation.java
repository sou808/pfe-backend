package com.pfe.carbontracker.model;


import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
 
@Entity
@Table(name = "calculations")
public class Calculation {
 
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    // Référence à l'utilisateur — reprend votre entité Users existante
    @Column(name = "user_id", nullable = false)
    private Long userId;
 
    @Column(name = "sector_id")
    private Long sectorId;
 
    @Column(name = "equipment_id")
    private Long equipmentId;
 
    @Column(name = "equipment_name", length = 150)
    private String equipmentName;    // snapshot
 
    @Column(name = "sector_name", length = 100)
    private String sectorName;       // snapshot
 
    @Column(nullable = false)
    private Integer quantity = 1;
 
    @Column(nullable = false)
    private Double scope1 = 0.0;
 
    @Column(nullable = false)
    private Double scope2 = 0.0;
 
    @Column(nullable = false)
    private Double scope3 = 0.0;
 
    @Column(nullable = false)
    private Double total;
 
    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt = LocalDateTime.now();
 
    @OneToMany(mappedBy = "calculation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CalculationInput> inputs = new ArrayList<>();
 
    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }
    public Long getUserId()                     { return userId; }
    public void setUserId(Long u)               { this.userId = u; }
    public Long getSectorId()                   { return sectorId; }
    public void setSectorId(Long s)             { this.sectorId = s; }
    public Long getEquipmentId()                { return equipmentId; }
    public void setEquipmentId(Long e)          { this.equipmentId = e; }
    public String getEquipmentName()            { return equipmentName; }
    public void setEquipmentName(String e)      { this.equipmentName = e; }
    public String getSectorName()               { return sectorName; }
    public void setSectorName(String s)         { this.sectorName = s; }
    public Integer getQuantity()                { return quantity; }
    public void setQuantity(Integer q)          { this.quantity = q; }
    public Double getScope1()                   { return scope1; }
    public void setScope1(Double s)             { this.scope1 = s; }
    public Double getScope2()                   { return scope2; }
    public void setScope2(Double s)             { this.scope2 = s; }
    public Double getScope3()                   { return scope3; }
    public void setScope3(Double s)             { this.scope3 = s; }
    public Double getTotal()                    { return total; }
    public void setTotal(Double t)              { this.total = t; }
    public LocalDateTime getCalculatedAt()      { return calculatedAt; }
    public List<CalculationInput> getInputs()   { return inputs; }
    public void setInputs(List<CalculationInput> i){ this.inputs = i; }
}
 