package com.smartagri.model;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(name="uk_equipment_asset",columnNames="asset_code"))
public class FarmEquipment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="asset_code",nullable=false,length=40) private String assetCode;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,length=200) private String location;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status;
    public enum Status { AVAILABLE, IN_USE, OUT_OF_SERVICE, RETIRED }
    protected FarmEquipment() {}
    public FarmEquipment(String assetCode,String name,String location,Status status){this.assetCode=assetCode;revise(name,location,status);}
    public void revise(String name,String location,Status status){this.name=name;this.location=location;this.status=status;}
    public Long getId(){return id;}
    public String getAssetCode(){return assetCode;}
    public String getName(){return name;}
    public String getLocation(){return location;}
    public Status getStatus(){return status;}
}
