package com.smartagri.model;
import jakarta.persistence.*;
@Entity
public class Farmer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String name, phone, village, landSize, email;
 public Farmer() {}
 public Farmer(String name,String phone,String village,String landSize,String email){this.name=name;this.phone=phone;this.village=village;this.landSize=landSize;this.email=email;}
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
 public String getVillage(){return village;} public void setVillage(String v){village=v;}
 public String getLandSize(){return landSize;} public void setLandSize(String v){landSize=v;}
 public String getEmail(){return email;} public void setEmail(String v){email=v;}
}
