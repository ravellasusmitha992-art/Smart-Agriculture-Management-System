package com.smartagri.model;
import jakarta.persistence.*;

@Entity
@Table(uniqueConstraints=@UniqueConstraint(name="uk_supplier_code",columnNames="code"))
public class Supplier {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=40) private String code;
    @Column(nullable=false,length=200) private String name;
    @Column(nullable=false,length=200) private String contactName;
    @Column(nullable=false,length=200) private String phone;
    @Column(nullable=false,length=200) private String email;
    protected Supplier() {}
    public Supplier(String code,String name,String contactName,String phone,String email){this.code=code;revise(name,contactName,phone,email);}
    public void revise(String name,String contactName,String phone,String email){this.name=name;this.contactName=contactName;this.phone=phone;this.email=email;}
    public Long getId(){return id;}
    public String getCode(){return code;}
    public String getName(){return name;}
    public String getContactName(){return contactName;}
    public String getPhone(){return phone;}
    public String getEmail(){return email;}
}
