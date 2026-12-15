package com.smartagri.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name="farm_field", uniqueConstraints=@UniqueConstraint(name="uk_field_code", columnNames="code"))
public class FarmField {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,length=40)
    private String code;
    @Column(nullable=false,length=200)
    private String name;
    @Column(nullable=false,length=200)
    private String location;
    @Column(nullable=false,precision=10,scale=2)
    private BigDecimal areaHectares;
    @Column(nullable=false,length=200)
    private String notes;

    // Nullable for fields created before archiving was introduced.
    private Boolean archived;

    protected FarmField() {}

    public FarmField(String code,String name,String location,BigDecimal areaHectares,String notes) {
        this.code=code;
        revise(name,location,areaHectares,notes);
    }

    public void revise(String name,String location,BigDecimal areaHectares,String notes) {
        this.name=name;
        this.location=location;
        this.areaHectares=areaHectares;
        this.notes=notes;
    }
    public boolean isArchived(){return Boolean.TRUE.equals(archived);}
    public void archive(){archived=true;}
    public void restore(){archived=false;}
    public Long getId(){return id;}
    public String getCode(){return code;}
    public String getName(){return name;}
    public String getLocation(){return location;}
    public BigDecimal getAreaHectares(){return areaHectares;}
    public String getNotes(){return notes;}
}
