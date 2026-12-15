package com.smartagri.controller;
import com.smartagri.model.*; import com.smartagri.repo.*;

import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
@Controller
public class WebController {
 private final FarmerRepository farmers; private final CropRepository crops; private final InventoryRepository inventory; private final FarmTaskRepository tasks;
 public WebController(FarmerRepository f,CropRepository c,InventoryRepository i,FarmTaskRepository t){farmers=f;crops=c;inventory=i;tasks=t;}
 @GetMapping("/") public String home(){return "redirect:/dashboard";}
 @GetMapping("/login") public String login(){return "login";}
 @GetMapping("/dashboard") public String dashboard(org.springframework.security.core.Authentication auth,Model m){
  m.addAttribute("role",auth.getName());m.addAttribute("farmerCount",farmers.count());m.addAttribute("cropCount",crops.count());m.addAttribute("inventoryCount",inventory.count());m.addAttribute("taskCount",tasks.count());
  m.addAttribute("lowStock",inventory.findAll().stream().filter(InventoryItem::isLowStock).toList());m.addAttribute("recentTasks",tasks.findAll());
  return "dashboard";
 }
 @GetMapping("/advisory") public String advisory(){return "advisory";}
 @GetMapping("/reports") public String reports(Model m){m.addAttribute("farmers",farmers.count());m.addAttribute("crops",crops.count());m.addAttribute("items",inventory.count());m.addAttribute("tasks",tasks.count());return "reports";}
 @GetMapping("/api/summary") @ResponseBody public Map<String,Object> summary(){return Map.of("farmers",farmers.count(),"crops",crops.count(),"inventoryItems",inventory.count(),"tasks",tasks.count(),"lowStockItems",inventory.findAll().stream().filter(InventoryItem::isLowStock).count());}
}
