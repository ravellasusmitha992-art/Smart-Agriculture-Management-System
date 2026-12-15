package com.smartagri.service;
import java.math.BigDecimal;
import java.time.LocalDate;
public record SaleInput(String crop,String buyer,LocalDate date,BigDecimal quantityKg,BigDecimal pricePerKg) {
    public SaleInput {
        crop=InputRules.required(crop,"Crop");buyer=InputRules.required(buyer,"Buyer");
        if(date==null || date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid sale date");
        quantityKg=positive(quantityKg,"Quantity");pricePerKg=positive(pricePerKg,"Unit price");
    }
    private static BigDecimal positive(BigDecimal value,String name){
        if(value==null || value.signum()<=0 || value.scale()>2 || value.compareTo(new BigDecimal("99999999.99"))>0)
            throw new IllegalArgumentException("Invalid "+name);
        return value;
    }
}
