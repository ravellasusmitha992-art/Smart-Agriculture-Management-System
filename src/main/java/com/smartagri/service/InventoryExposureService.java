package com.smartagri.service;
import com.smartagri.repo.InventoryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class InventoryExposureService {
    private final InventoryRepository repository;

    public InventoryExposureService(InventoryRepository repository) { this.repository=repository;  }
    @Transactional(readOnly=true)
    public InventoryExposure.Result report() {
        return InventoryExposure.calculate(repository.findAll().stream().map(i->new InventoryExposure.Entry(i.getItemName(),i.getUnit(),i.getQuantity(),i.getReorderLevel())).toList());
    }
}
