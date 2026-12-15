package com.smartagri.service;
import com.smartagri.model.FieldActivity;
import com.smartagri.repo.FieldActivityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class FieldActivityService {
    private final FarmFieldService fields;
    private final FieldActivityRepository activities;
    public FieldActivityService(FarmFieldService fields,FieldActivityRepository activities){this.fields=fields;this.activities=activities;}
    @Transactional
    public FieldActivity record(Long fieldId,LocalDate date,String kind,String operator,String notes){
        if(date==null || date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Activity date cannot be in the future");
        kind=InputRules.choice(kind,"Activity","Preparation","Sowing","Weeding","Inspection","Harvest","Other");
        operator=InputRules.required(operator,"Operator");
        notes=InputRules.required(notes,"Activity notes");
        if(fields.find(fieldId).isArchived()) throw new IllegalArgumentException("Restore the field before recording work");
        return activities.save(new FieldActivity(fieldId,date,kind,operator,notes));
    }
    @Transactional(readOnly=true)
    public List<FieldActivity> list(Long fieldId,ReportPeriod period){
        fields.find(fieldId);
        return activities.findByFieldIdAndActivityDateBetweenOrderByActivityDateDescIdDesc(fieldId,period.from(),period.to());
    }
}
