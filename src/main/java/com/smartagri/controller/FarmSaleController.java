package com.smartagri.controller;
import com.smartagri.service.*;
import com.smartagri.model.FarmSale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
@Controller
public class FarmSaleController {
    private final FarmSaleService service;
    public FarmSaleController(FarmSaleService service){this.service=service;}
    private ReportPeriod period(LocalDate from,LocalDate to){
        var end=to==null?LocalDate.now():to;
        return new ReportPeriod(from==null?end.withDayOfMonth(1):from,end);
    }
    @GetMapping("/sales") public String page(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to,Model model){
        var period=period(from,to);model.addAttribute("period",period);model.addAttribute("rows",service.list(period));return "sales";
    }
    @GetMapping("/api/sales") @ResponseBody public List<FarmSale> api(@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to){return service.list(period(from,to));}
    @PostMapping("/sales") public String save(@RequestParam String crop,@RequestParam String buyer,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,@RequestParam BigDecimal quantityKg,@RequestParam BigDecimal pricePerKg){
        service.record(new SaleInput(crop,buyer,date,quantityKg,pricePerKg));return "redirect:/sales?from="+date+"&to="+date;
    }
    @PostMapping("/sales/{id}/delete") public String delete(@PathVariable Long id){service.delete(id);return "redirect:/sales";}
}
