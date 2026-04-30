package com.pfe.carbontracker.model;


import jakarta.persistence.*;

@Entity
@Table(name = "calculation_inputs")
public class CalculationInput {

   @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "calculation_id", nullable = false)
   private Calculation calculation;

   @Column(name = "var_key", nullable = false, length = 80)
   private String key;

   @Column(nullable = false)
   private Double value;

   public Long getId()                        { return id; }
   public void setId(Long id)                 { this.id = id; }
   public Calculation getCalculation()        { return calculation; }
   public void setCalculation(Calculation c)  { this.calculation = c; }
   public String getKey()                     { return key; }
   public void setKey(String k)               { this.key = k; }
   public Double getValue()                   { return value; }
   public void setValue(Double v)             { this.value = v; }
}