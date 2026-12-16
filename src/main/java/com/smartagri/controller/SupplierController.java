package com.smartagri.controller;
import com.smartagri.service.SupplierService;
import com.smartagri.model.Supplier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class SupplierController {
    private final SupplierService suppliers;
    public SupplierController(SupplierService suppliers){this.suppliers=suppliers;}
    @GetMapping("/suppliers")
    public String page(@RequestParam(defaultValue="") String search,@RequestParam(required=false) Long edit,Model model){
        model.addAttribute("rows",suppliers.list(search));model.addAttribute("search",search);
        if(edit!=null) model.addAttribute("editing",suppliers.find(edit));return "suppliers";
    }
    @GetMapping("/api/suppliers") @ResponseBody
    public List<Supplier> api(@RequestParam(defaultValue="") String search){return suppliers.list(search);}
    @PostMapping("/suppliers")
    public String save(@RequestParam(required=false) Long id,@RequestParam String code,@RequestParam String name,
                       @RequestParam(defaultValue="") String contact,@RequestParam(defaultValue="") String phone,@RequestParam(defaultValue="") String email){
        suppliers.save(id,code,name,contact,phone,email);return "redirect:/suppliers";
    }
}
