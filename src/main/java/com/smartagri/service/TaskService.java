package com.smartagri.service;
import com.smartagri.model.FarmTask;
import com.smartagri.repo.FarmTaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class TaskService {
    private final FarmTaskRepository repository;
    public TaskService(FarmTaskRepository repository) { this.repository = repository; }
    public List<FarmTask> list() { return repository.findAll(); }
    public FarmTask get(Long id) { return repository.findById(id).orElseThrow(); }
    @Transactional
    public FarmTask save(Long id, String title, String assignedTo, String dueDate, String priority, String status) {
        FarmTask record = id == null ? new FarmTask() : get(id);
        record.setTitle(InputRules.required(title, "title"));
        record.setAssignedTo(InputRules.required(assignedTo, "assignedTo"));
        record.setDueDate(InputRules.date(dueDate, "dueDate"));
        record.setPriority(InputRules.choice(priority, "priority", "Low", "Medium", "High"));
        record.setStatus(InputRules.choice(status, "status", "Pending", "In Progress", "Completed"));
        return repository.save(record);
    }
    @Transactional
    public void delete(Long id) { repository.delete(get(id)); }
}
