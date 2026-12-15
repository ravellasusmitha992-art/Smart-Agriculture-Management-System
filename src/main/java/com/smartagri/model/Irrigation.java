package com.smartagri.model;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.math.BigDecimal;
@Entity
@Table(indexes = @Index(name="idx_watering_date", columnList="watering_date"))
public class Irrigation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String fieldName;
    @Column(name="watering_date", nullable=false) private LocalDate wateringDate;
    @Column(nullable=false, precision=14, scale=2) private BigDecimal litres;
    @Column(nullable=false) private Integer durationMinutes;
    public Long getId() { return id; }
    public String getFieldName() { return fieldName; }
    public void setFieldName(String value) { fieldName = value; }
    public LocalDate getWateringDate() { return wateringDate; }
    public void setWateringDate(LocalDate value) { wateringDate = value; }
    public BigDecimal getLitres() { return litres; }
    public void setLitres(BigDecimal value) { litres = value; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer value) { durationMinutes = value; }
}
