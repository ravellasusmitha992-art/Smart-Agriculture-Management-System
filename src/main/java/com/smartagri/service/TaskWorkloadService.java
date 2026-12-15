package com.smartagri.service;
import com.smartagri.repo.FarmTaskRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class TaskWorkloadService {
    private final FarmTaskRepository repository;

    public TaskWorkloadService(FarmTaskRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public TaskWorkload.Result report() {
        return TaskWorkload.calculate(java.time.LocalDate.now(),repository.findAll().stream().map(t->new TaskWorkload.Entry(t.getAssignedTo(),t.getPriority(),t.getStatus(),t.getDueDate())).toList());
    }
}
