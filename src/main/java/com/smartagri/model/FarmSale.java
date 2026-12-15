package com.smartagri.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity
@Table(indexes=@Index(name="idx_sale_date",columnList="sale_date"))
public class FarmSale {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=200) private String cropName;
    @Column(nullable=false,length=200) private String buyer;
    @Column(name="sale_date",nullable=false) private LocalDate saleDate;
    @Column(nullable=false,precision=10,scale=2) private BigDecimal quantityKg;
    @Column(nullable=false,precision=10,scale=2) private BigDecimal pricePerKg;
    protected FarmSale() {}
    public FarmSale(String cropName,String buyer,LocalDate saleDate,BigDecimal quantityKg,BigDecimal pricePerKg){
        this.cropName=cropName;this.buyer=buyer;this.saleDate=saleDate;
        this.quantityKg=quantityKg;this.pricePerKg=pricePerKg;
    }
    public void revise(String cropName,String buyer,LocalDate saleDate,BigDecimal quantityKg,BigDecimal pricePerKg){
        this.cropName=cropName;
        this.buyer=buyer;
        this.saleDate=saleDate;
        this.quantityKg=quantityKg;
        this.pricePerKg=pricePerKg;
    }
    public Long getId(){return id;}
    public String getCropName(){return cropName;}
    public String getBuyer(){return buyer;}
    public LocalDate getSaleDate(){return saleDate;}
    public BigDecimal getQuantityKg(){return quantityKg;}
    public BigDecimal getPricePerKg(){return pricePerKg;}
    public BigDecimal getRevenue(){return quantityKg.multiply(pricePerKg).setScale(2,java.math.RoundingMode.HALF_UP);}
}
