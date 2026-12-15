package com.smartagri.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Arrays;
import java.util.List;
@Service
public class RegisterExportService {
    private final ExpenseService expenses;
    private final HarvestService harvests;
    public RegisterExportService(ExpenseService expenses,HarvestService harvests) { this.expenses=expenses; this.harvests=harvests; }
    @Transactional(readOnly=true)
    public String expenses(ReportPeriod period) {
        var csv=new StringBuilder(CsvExport.row(List.of("Date","Category","Description","Amount INR")));
        for(var row:expenses.between(period.from(),period.to())) csv.append(CsvExport.row(Arrays.asList(row.getExpenseDate(),row.getCategory(),row.getDescription(),row.getAmount())));
        return csv.toString();
    }
    @Transactional(readOnly=true)
    public String harvests(ReportPeriod period) {
        var csv=new StringBuilder(CsvExport.row(List.of("Date","Crop","Field","Total kg","Rejected kg","Marketable kg")));
        for(var row:harvests.register(period).batches()) csv.append(CsvExport.row(Arrays.asList(row.getHarvestDate(),row.getCropName(),row.getFieldName(),row.getTotalKg(),row.getRejectedKg(),row.getMarketableKg())));
        return csv.toString();
    }
}
