package com.smartagri.controller;
import com.smartagri.service.*;
import com.smartagri.model.FarmField;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

@Controller
public class FarmFieldController {
    private final FarmFieldService fields;
    public FarmFieldController(FarmFieldService fields){this.fields=fields;}

    @GetMapping("/fields")
    public String page(@RequestParam(defaultValue="") String search,@RequestParam(defaultValue="false") boolean archived,@RequestParam(required=false) Long edit,Model model){
        model.addAttribute("rows",fields.list(search,archived));
        model.addAttribute("archived",archived);
        model.addAttribute("search",search);
        if(edit!=null) model.addAttribute("editing",fields.find(edit));
        return "fields";
    }
    @GetMapping("/api/fields") @ResponseBody
    public List<FarmField> api(@RequestParam(defaultValue="") String search,@RequestParam(defaultValue="false") boolean archived){return fields.list(search,archived);}
    @PostMapping("/fields/{id}/archive")
    public String archive(@PathVariable Long id,@RequestParam boolean archived){
        fields.setArchived(id,archived);
        return "redirect:/fields?archived="+archived;
    }

    @PostMapping("/fields")
    public String save(@RequestParam(required=false) Long id,@RequestParam String code,@RequestParam String name,
                       @RequestParam(defaultValue="") String location,@RequestParam BigDecimal areaHectares,
                       @RequestParam(defaultValue="") String notes){
        var input=new FieldInput(code,name,location,areaHectares,notes);
        if(id==null) fields.create(input); else fields.update(id,input);
        return "redirect:/fields";
    }
}
