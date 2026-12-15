package com.smartagri.model;
import jakarta.persistence.*;
@Entity
public class Crop {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name, season, sowingDate, status, farmerName;
 public Crop() {}
 public Crop(String name,String season,String sowingDate,String status,String farmerName){this.name=name;this.season=season;this.sowingDate=sowingDate;this.status=status;this.farmerName=farmerName;}
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getSeason(){return season;} public void setSeason(String v){season=v;}
 public String getSowingDate(){return sowingDate;} public void setSowingDate(String v){sowingDate=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getFarmerName(){return farmerName;} public void setFarmerName(String v){farmerName=v;}
}
