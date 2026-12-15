package com.smartagri.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(indexes=@Index(name="idx_equipment_service_due",columnList="equipment_id,due_date"))
public class EquipmentServiceJob {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="equipment_id",nullable=false) private Long equipmentId;
    @Column(name="due_date",nullable=false) private LocalDate dueDate;
    @Column(nullable=false,length=200) private String description;
    protected EquipmentServiceJob() {}
    public EquipmentServiceJob(Long equipmentId,LocalDate dueDate,String description){this.equipmentId=equipmentId;this.dueDate=dueDate;this.description=description;}
    public Long getId(){return id;}
    public Long getEquipmentId(){return equipmentId;}
    public LocalDate getDueDate(){return dueDate;}
    public String getDescription(){return description;}
}
