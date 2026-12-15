package com.smartagri.controller;
import com.smartagri.service.InventoryService;
import com.smartagri.service.StockMovementService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class StockMovementController {
    private final InventoryService inventory;
    private final StockMovementService movements;
    public StockMovementController(InventoryService inventory,StockMovementService movements){this.inventory=inventory;this.movements=movements;}
    @GetMapping("/inventory/{id}/movements")
    public String history(@PathVariable Long id,@RequestParam(defaultValue="0") int page,Model model){
        model.addAttribute("item",inventory.get(id));
        model.addAttribute("history",movements.history(id,page));
        return "stock-movements";
    }
    @PostMapping("/inventory/{id}/movements")
    public String record(@PathVariable Long id,@RequestParam int delta,@RequestParam String reason){
        movements.record(id,delta,reason);
        return "redirect:/inventory/"+id+"/movements";
    }
}
