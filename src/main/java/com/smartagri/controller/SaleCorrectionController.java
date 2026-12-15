package com.smartagri.controller;
import com.smartagri.service.FarmSaleService;
import com.smartagri.service.SaleInput;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
@Controller
public class SaleCorrectionController {
    private final FarmSaleService sales;
    public SaleCorrectionController(FarmSaleService sales){this.sales=sales;}
    private void requireAdmin(Authentication auth){
        if(auth==null || auth.getAuthorities().stream().noneMatch(a->a.getAuthority().equals("ROLE_ADMIN")))
            throw new AccessDeniedException("Administrator required");
    }
    @GetMapping("/sales/{id}/edit")
    public String edit(@PathVariable Long id,Authentication auth,Model model){
        requireAdmin(auth);
        model.addAttribute("sale",sales.find(id));
        return "sale-edit";
    }
    @PostMapping("/sales/{id}/edit")
    public String update(@PathVariable Long id,Authentication auth,@RequestParam String crop,@RequestParam String buyer,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date,
        @RequestParam BigDecimal quantityKg,@RequestParam BigDecimal pricePerKg){
        requireAdmin(auth);
        sales.revise(id,new SaleInput(crop,buyer,date,quantityKg,pricePerKg));
        return "redirect:/sales?from="+date+"&to="+date;
    }
}
