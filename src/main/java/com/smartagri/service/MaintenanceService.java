package com.smartagri.service;
import com.smartagri.model.EquipmentServiceJob;
import com.smartagri.model.FarmEquipment;
import com.smartagri.repo.EquipmentServiceJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
public class MaintenanceService {
    private final EquipmentService equipment;
    private final EquipmentServiceJobRepository jobs;
    public MaintenanceService(EquipmentService equipment,EquipmentServiceJobRepository jobs){this.equipment=equipment;this.jobs=jobs;}
    @Transactional
    public EquipmentServiceJob schedule(Long equipmentId,LocalDate due,String description){
        description=InputRules.required(description,"Service description");
        if(due==null) throw new IllegalArgumentException("Service date is required");
        if(equipment.find(equipmentId).getStatus()==FarmEquipment.Status.RETIRED) throw new IllegalArgumentException("Equipment is retired");
        return jobs.save(new EquipmentServiceJob(equipmentId,due,description));
    }
    @Transactional(readOnly=true)
    public List<EquipmentServiceJob> list(Long equipmentId){equipment.find(equipmentId);return jobs.findByEquipmentIdOrderByDueDateAscIdAsc(equipmentId);}
}
