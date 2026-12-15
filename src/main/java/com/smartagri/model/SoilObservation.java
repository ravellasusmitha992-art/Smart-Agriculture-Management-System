package com.smartagri.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Entity
@Table(indexes=@Index(name="idx_soil_sample_date",columnList="sample_date"))
public class SoilObservation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=200) private String fieldName;
    @Column(name="sample_date",nullable=false) private LocalDate sampleDate;
    @Column(nullable=false,precision=4,scale=2) private BigDecimal ph;
    @Column(precision=5,scale=2) private BigDecimal organicMatterPercent;
    @Column(nullable=false,length=200) private String notes;
    protected SoilObservation(){}
    public SoilObservation(String fieldName,LocalDate sampleDate,BigDecimal ph,BigDecimal organicMatterPercent,String notes){
        this.fieldName=fieldName;this.sampleDate=sampleDate;this.ph=ph;this.organicMatterPercent=organicMatterPercent;this.notes=notes;
    }
    public Long getId(){return id;}
    public String getFieldName(){return fieldName;}
    public LocalDate getSampleDate(){return sampleDate;}
    public BigDecimal getPh(){return ph;}
    public BigDecimal getOrganicMatterPercent(){return organicMatterPercent;}
    public String getNotes(){return notes;}
}
