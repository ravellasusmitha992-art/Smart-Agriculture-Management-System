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
    @Transactional(readOnly=true) public FarmSale find(Long id){
        return repository.findById(id).orElseThrow();
    }
    @Transactional public FarmSale revise(Long id,SaleInput input){
        FarmSale sale=repository.findById(id).orElseThrow();
        sale.revise(input.crop(),input.buyer(),input.date(),input.quantityKg(),input.pricePerKg());
        return sale;
    }
    @Transactional public void delete(Long id){repository.delete(repository.findById(id).orElseThrow());}
}
