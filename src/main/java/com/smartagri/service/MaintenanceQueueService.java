package com.smartagri.service;
import com.smartagri.model.FarmEquipment;
import com.smartagri.repo.EquipmentServiceJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MaintenanceQueueService {
    private final EquipmentService equipment;
    private final EquipmentServiceJobRepository jobs;
    public MaintenanceQueueService(EquipmentService equipment,EquipmentServiceJobRepository jobs){this.equipment=equipment;this.jobs=jobs;}
    public record Row(Long equipmentId,String assetCode,String equipmentName,String description,LocalDate dueDate,long daysUntilDue,boolean retired) {
        public boolean overdue(){return daysUntilDue<0;}
    }
    @Transactional(readOnly=true)
    public List<Row> due(LocalDate asOf,int days){
        if(asOf==null || days<0 || days>90) throw new IllegalArgumentException("Choose a horizon of zero to 90 days");
        Map<Long,FarmEquipment> assets=equipment.list(null).stream().collect(Collectors.toMap(FarmEquipment::getId,a->a));
        List<Row> rows=new ArrayList<>();
        for(var job:jobs.findByCompletedDateIsNullAndDueDateLessThanEqualOrderByDueDateAscIdAsc(asOf.plusDays(days))){
            if(!job.isPending()) continue;
            var asset=assets.get(job.getEquipmentId());
            if(asset==null) continue;
            rows.add(new Row(job.getEquipmentId(),asset.getAssetCode(),asset.getName(),job.getDescription(),job.getDueDate(),
                ChronoUnit.DAYS.between(asOf,job.getDueDate()),asset.getStatus()==FarmEquipment.Status.RETIRED));
        }
        return List.copyOf(rows);
    }
}
