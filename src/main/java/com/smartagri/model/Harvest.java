package com.smartagri.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(indexes = @Index(name="idx_harvest_date", columnList="harvest_date"))
public class Harvest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=200) private String cropName;
    @Column(nullable=false, length=200) private String fieldName;
    @Column(name="harvest_date", nullable=false) private LocalDate harvestDate;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal totalKg;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal rejectedKg;
    protected Harvest() {}
    public Harvest(String cropName, String fieldName, LocalDate harvestDate,
                   BigDecimal totalKg, BigDecimal rejectedKg) {
        revise(cropName, fieldName, harvestDate, totalKg, rejectedKg);
    }
    public void revise(String cropName, String fieldName, LocalDate harvestDate,
                       BigDecimal totalKg, BigDecimal rejectedKg) {
        this.cropName = cropName;
        this.fieldName = fieldName;
        this.harvestDate = harvestDate;
        this.totalKg = totalKg;
        this.rejectedKg = rejectedKg;
    }
    public Long getId() { return id; }
    public String getCropName() { return cropName; }
    public String getFieldName() { return fieldName; }
    public LocalDate getHarvestDate() { return harvestDate; }
    public BigDecimal getTotalKg() { return totalKg; }
    public BigDecimal getRejectedKg() { return rejectedKg; }
    public BigDecimal getMarketableKg() { return totalKg.subtract(rejectedKg); }
}
