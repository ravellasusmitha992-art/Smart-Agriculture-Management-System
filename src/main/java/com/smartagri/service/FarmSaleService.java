package com.smartagri.service;
import com.smartagri.model.FarmSale;
import com.smartagri.repo.FarmSaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class FarmSaleService {
    private final FarmSaleRepository repository;
    public FarmSaleService(FarmSaleRepository repository){this.repository=repository;}
    @Transactional public FarmSale record(SaleInput input){
        return repository.save(new FarmSale(input.crop(),input.buyer(),input.date(),input.quantityKg(),input.pricePerKg()));
    }
    @Transactional(readOnly=true) public List<FarmSale> list(ReportPeriod period){
        return repository.findBySaleDateBetweenOrderBySaleDateDescIdDesc(period.from(),period.to());
    }
    @Transactional public void delete(Long id){repository.delete(repository.findById(id).orElseThrow());}
}
