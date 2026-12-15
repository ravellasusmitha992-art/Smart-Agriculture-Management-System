package com.smartagri.service;
import java.math.BigDecimal;
import java.time.LocalDate;
public record SoilReading(String field,LocalDate date,BigDecimal ph,BigDecimal organicMatter,String notes){
    public SoilReading {
        field=InputRules.required(field,"Field");
        notes=InputRules.optional(notes,"Notes");
        if(date==null || date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid sampling date");
        validate(ph,BigDecimal.valueOf(14),"pH");
        if(organicMatter!=null) validate(organicMatter,BigDecimal.valueOf(100),"Organic matter percentage");
    }
    private static void validate(BigDecimal value,BigDecimal max,String label){
        if(value==null || value.signum()<0 || value.compareTo(max)>0 || value.scale()>2)
            throw new IllegalArgumentException(label+" must be between zero and "+max+" with at most two decimal places");
    }
}
