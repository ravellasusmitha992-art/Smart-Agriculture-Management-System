package com.smartagri.service;
import java.math.BigDecimal;
import java.util.Locale;

public record FieldInput(String code,String name,String location,BigDecimal areaHectares,String notes) {
    public FieldInput {
        code=InputRules.required(code,"Field code").toUpperCase(Locale.ROOT);
        if (!code.matches("[A-Z0-9][A-Z0-9_-]{0,39}")) {
            throw new IllegalArgumentException("Field code must use letters, numbers, underscores or hyphens");
        }
        name=InputRules.required(name,"Field name");
        location=InputRules.optional(location,"Location");
        notes=InputRules.optional(notes,"Notes");
        if(areaHectares==null || areaHectares.signum()<=0 || areaHectares.scale()>2
                || areaHectares.compareTo(new BigDecimal("99999999.99"))>0) {
            throw new IllegalArgumentException("Area must be positive with at most two decimal places");
        }
    }
}
