package com.smartagri.service;
import com.smartagri.repo.CropRepository;
import com.smartagri.repo.FarmTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
@Service
public class FarmCalendarService {
    private final CropRepository crops;
    private final FarmTaskRepository tasks;
    public FarmCalendarService(CropRepository crops,FarmTaskRepository tasks) { this.crops=crops; this.tasks=tasks; }
    public record Calendar(ReportPeriod period, boolean includeCompleted, List<FarmCalendar.Event> events) {}
    @Transactional(readOnly=true)
    public Calendar calendar(ReportPeriod period,boolean includeCompleted) {
        var events=new ArrayList<FarmCalendar.Event>();
        for(var crop:crops.findAll()) FarmCalendar.parseDate(crop.getSowingDate()).ifPresent(date ->
            events.add(new FarmCalendar.Event(crop.getId(),"Crop",crop.getName(),crop.getFarmerName(),crop.getStatus(),date)));
        for(var task:tasks.findAll()) FarmCalendar.parseDate(task.getDueDate()).ifPresent(date ->
            events.add(new FarmCalendar.Event(task.getId(),"Task",task.getTitle(),task.getAssignedTo(),task.getStatus(),date)));
        return new Calendar(period,includeCompleted,FarmCalendar.inPeriod(period,events,includeCompleted));
    }
}
