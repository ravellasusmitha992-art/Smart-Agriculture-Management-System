package com.smartagri.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(indexes=@Index(name="idx_planting_field_date",columnList="field_id,planned_date"))
public class PlantingPlan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="field_id",nullable=false) private Long fieldId;
    @Column(nullable=false,length=200) private String cropName;
    @Column(name="planned_date",nullable=false) private LocalDate plannedDate;
    @Column(nullable=false) private LocalDate expectedHarvest;
    private LocalDate actualPlanting;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private Status status;
    public enum Status { PLANNED, PLANTED, CANCELLED }
    protected PlantingPlan() {}
    public PlantingPlan(Long fieldId,String cropName,LocalDate plannedDate,LocalDate expectedHarvest){
        this.fieldId=fieldId;this.cropName=cropName;this.plannedDate=plannedDate;
        this.expectedHarvest=expectedHarvest;this.status=Status.PLANNED;
    }
    public void plant(LocalDate date){actualPlanting=date;status=Status.PLANTED;}
    public void cancel(){status=Status.CANCELLED;}
    public Long getId(){return id;}
    public Long getFieldId(){return fieldId;}
    public String getCropName(){return cropName;}
    public LocalDate getPlannedDate(){return plannedDate;}
    public LocalDate getExpectedHarvest(){return expectedHarvest;}
    public LocalDate getActualPlanting(){return actualPlanting;}
    public Status getStatus(){return status;}
}
