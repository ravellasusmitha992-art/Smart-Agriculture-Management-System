package com.smartagri.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.math.BigDecimal;
@Service
public class WaterReportService {
    private final IrrigationService irrigation;
    public WaterReportService(IrrigationService irrigation) { this.irrigation=irrigation; }
    public record Report(ReportPeriod period, List<WaterUsage.FieldTotal> fields, BigDecimal totalLitres) {}
    @Transactional(readOnly=true)
    public Report report(ReportPeriod period) {
        var readings=irrigation.between(period.from(),period.to()).stream()
            .map(row -> new WaterUsage.Reading(row.getFieldName(),row.getLitres(),row.getDurationMinutes())).toList();
        var totals=WaterUsage.summarize(readings);
        return new Report(period,totals,totals.stream().map(WaterUsage.FieldTotal::litres).reduce(BigDecimal.ZERO,BigDecimal::add));
    }
}
