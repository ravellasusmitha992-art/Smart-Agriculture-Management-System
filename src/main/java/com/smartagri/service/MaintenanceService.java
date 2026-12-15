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
    @Transactional
    public void complete(Long equipmentId,Long jobId,LocalDate date,java.math.BigDecimal cost,String notes){
        if(date==null || date.isAfter(LocalDate.now())) throw new IllegalArgumentException("Invalid completion date");
        if(cost==null || cost.signum()<0 || cost.scale()>2 || cost.compareTo(new java.math.BigDecimal("9999999999.99"))>0)
            throw new IllegalArgumentException("Invalid service cost");
        notes=InputRules.optional(notes,"Completion notes");
        pending(equipmentId,jobId).complete(date,cost,notes);
    }
    @Transactional
    public void cancel(Long equipmentId,Long jobId){pending(equipmentId,jobId).cancel();}
    private EquipmentServiceJob pending(Long equipmentId,Long jobId){
        var job=jobs.findByIdAndEquipmentId(jobId,equipmentId).orElseThrow();
        if(!job.isPending()) throw new IllegalArgumentException("This service job is already closed");
        return job;
    }
    @Transactional(readOnly=true)
    public List<EquipmentServiceJob> list(Long equipmentId){equipment.find(equipmentId);return jobs.findByEquipmentIdOrderByDueDateAscIdAsc(equipmentId);}
}
