package com.smartagri.service;
import com.smartagri.model.PlantingPlan;
import com.smartagri.repo.PlantingPlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class PlantingPlanService {
    private final FarmFieldService fields;
    private final PlantingPlanRepository plans;
    public PlantingPlanService(FarmFieldService fields,PlantingPlanRepository plans){this.fields=fields;this.plans=plans;}
    @Transactional
    public PlantingPlan schedule(Long fieldId,String crop,LocalDate date,LocalDate expectedHarvest){
        crop=InputRules.required(crop,"Crop");
        if(date==null || expectedHarvest==null || !expectedHarvest.isAfter(date))
            throw new IllegalArgumentException("Expected harvest must follow planting");
        if(fields.find(fieldId).isArchived()) throw new IllegalArgumentException("Field is retired");
        return plans.save(new PlantingPlan(fieldId,crop,date,expectedHarvest));
    }
    @Transactional
    public void planted(Long fieldId,Long planId,LocalDate actual){
        if(actual==null || actual.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid actual planting date");
        if(fields.find(fieldId).isArchived()) throw new IllegalArgumentException("Field is retired");
        var plan=pending(fieldId,planId);
        if(!actual.isBefore(plan.getExpectedHarvest())) throw new IllegalArgumentException("Actual planting must precede expected harvest");
        plan.plant(actual);
    }
    @Transactional
    public void cancel(Long fieldId,Long planId){pending(fieldId,planId).cancel();}
    private PlantingPlan pending(Long fieldId,Long planId){
        var plan=plans.findByIdAndFieldId(planId,fieldId).orElseThrow();
        if(plan.getStatus()!=PlantingPlan.Status.PLANNED) throw new IllegalArgumentException("Only pending plans can be changed");
        return plan;
    }
    @Transactional(readOnly=true)
    public List<PlantingPlan> list(Long fieldId){fields.find(fieldId);return plans.findByFieldIdOrderByPlannedDateDescIdDesc(fieldId);}
}
