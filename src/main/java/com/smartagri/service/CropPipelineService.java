package com.smartagri.service;
import com.smartagri.repo.CropRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CropPipelineService {
    private final CropRepository repository;

    public CropPipelineService(CropRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public CropPipeline.Result report() {
        return CropPipeline.calculate(repository.findAll().stream().map(c->new CropPipeline.Entry(c.getSeason(),c.getStatus(),c.getSowingDate())).toList());
    }
}
