package com.smartagri.service;
import com.smartagri.repo.HarvestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class YieldQualityService {
    private final HarvestRepository harvests;
    public YieldQualityService(HarvestRepository harvests){this.harvests=harvests;}
    @Transactional(readOnly=true)
    public List<YieldQuality.Row> report(ReportPeriod period){
        return YieldQuality.summarize(harvests.findByHarvestDateBetweenOrderByHarvestDateDescIdDesc(period.from(),period.to()).stream()
            .map(batch->new YieldQuality.Sample(batch.getCropName(),batch.getTotalKg(),batch.getRejectedKg())).toList());
    }
}
