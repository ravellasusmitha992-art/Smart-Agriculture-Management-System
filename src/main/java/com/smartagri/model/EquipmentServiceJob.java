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
    private LocalDate completedDate;
    @Column(precision=12,scale=2) private java.math.BigDecimal actualCost;
    @Column(length=200) private String completionNotes;
    private Boolean cancelled;
    protected EquipmentServiceJob() {}
    public EquipmentServiceJob(Long equipmentId,LocalDate dueDate,String description){this.equipmentId=equipmentId;this.dueDate=dueDate;this.description=description;}
    public boolean isPending(){return completedDate==null && !Boolean.TRUE.equals(cancelled);}
    public String getStatus(){return completedDate!=null?"Completed":Boolean.TRUE.equals(cancelled)?"Cancelled":"Pending";}
    public void complete(LocalDate date,java.math.BigDecimal cost,String notes){completedDate=date;actualCost=cost;completionNotes=notes;}
    public void cancel(){cancelled=true;}
    public LocalDate getCompletedDate(){return completedDate;}
    public java.math.BigDecimal getActualCost(){return actualCost;}
    public String getCompletionNotes(){return completionNotes;}
    public Long getId(){return id;}
    public Long getEquipmentId(){return equipmentId;}
    public LocalDate getDueDate(){return dueDate;}
    public String getDescription(){return description;}
}
