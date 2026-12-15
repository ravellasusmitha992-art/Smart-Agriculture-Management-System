package com.smartagri.controller;
import com.smartagri.service.EquipmentService;
import com.smartagri.model.FarmEquipment;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
public class EquipmentController {
    private final EquipmentService equipment;
    public EquipmentController(EquipmentService equipment){this.equipment=equipment;}
    @GetMapping("/equipment")
    public String page(@RequestParam(required=false) FarmEquipment.Status status,@RequestParam(required=false) Long edit,Model model){
        model.addAttribute("rows",equipment.list(status));model.addAttribute("statuses",FarmEquipment.Status.values());model.addAttribute("selected",status);
        if(edit!=null) model.addAttribute("editing",equipment.find(edit));return "equipment";
    }
    @GetMapping("/api/equipment") @ResponseBody
    public List<FarmEquipment> api(@RequestParam(required=false) FarmEquipment.Status status){return equipment.list(status);}
    @PostMapping("/equipment")
    public String save(@RequestParam(required=false) Long id,@RequestParam String code,@RequestParam String name,
                       @RequestParam(defaultValue="") String location,@RequestParam FarmEquipment.Status status){
        equipment.save(id,code,name,location,status);return "redirect:/equipment";
    }
}
