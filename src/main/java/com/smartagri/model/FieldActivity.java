package com.smartagri.model;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(indexes=@Index(name="idx_field_activity_date",columnList="field_id,activity_date"))
public class FieldActivity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="field_id",nullable=false) private Long fieldId;
    @Column(name="activity_date",nullable=false) private LocalDate activityDate;
    @Column(nullable=false,length=30) private String kind;
    @Column(nullable=false,length=200) private String operatorName;
    @Column(nullable=false,length=200) private String notes;
    protected FieldActivity() {}
    public FieldActivity(Long fieldId,LocalDate activityDate,String kind,String operatorName,String notes){
        this.fieldId=fieldId;this.activityDate=activityDate;this.kind=kind;
        this.operatorName=operatorName;this.notes=notes;
    }
    public Long getId(){return id;}
    public Long getFieldId(){return fieldId;}
    public LocalDate getActivityDate(){return activityDate;}
    public String getKind(){return kind;}
    public String getOperatorName(){return operatorName;}
    public String getNotes(){return notes;}
}
