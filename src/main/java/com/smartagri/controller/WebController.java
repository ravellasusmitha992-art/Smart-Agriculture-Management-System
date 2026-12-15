package com.smartagri.controller;
import com.smartagri.model.*; import com.smartagri.repo.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller; import org.springframework.ui.Model; import org.springframework.web.bind.annotation.*; import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
@Controller
public class WebController {
 private final FarmerRepository farmers; private final CropRepository crops; private final InventoryRepository inventory; private final FarmTaskRepository tasks;
 public WebController(FarmerRepository f,CropRepository c,InventoryRepository i,FarmTaskRepository t){farmers=f;crops=c;inventory=i;tasks=t;}
 @GetMapping("/") public String home(HttpSession s){return s.getAttribute("role")==null?"redirect:/login":"redirect:/dashboard";}
 @GetMapping("/login") public String login(){return "login";}
 @PostMapping("/login") public String doLogin(@RequestParam String role,HttpSession s){s.setAttribute("role",role);return "redirect:/dashboard";}
 @GetMapping("/logout") public String logout(HttpSession s){s.invalidate();return "redirect:/login";}
 @GetMapping("/dashboard") public String dashboard(HttpSession s,Model m){
  if(s.getAttribute("role")==null)return "redirect:/login";
  m.addAttribute("role",s.getAttribute("role"));m.addAttribute("farmerCount",farmers.count());m.addAttribute("cropCount",crops.count());m.addAttribute("inventoryCount",inventory.count());m.addAttribute("taskCount",tasks.count());
  m.addAttribute("lowStock",inventory.findAll().stream().filter(InventoryItem::isLowStock).toList());m.addAttribute("recentTasks",tasks.findAll());
  return "dashboard";
 }
 @GetMapping("/farmers") public String farmerList(Model m){m.addAttribute("items",farmers.findAll());m.addAttribute("type","farmers");return "farmers";}
 @PostMapping("/farmers/save") public String farmerSave(@RequestParam(required=false) Long id,@RequestParam String name,@RequestParam String phone,@RequestParam String village,@RequestParam String landSize,@RequestParam String email){Farmer f=id==null?new Farmer():farmers.findById(id).orElse(new Farmer());f.setName(name);f.setPhone(phone);f.setVillage(village);f.setLandSize(landSize);f.setEmail(email);farmers.save(f);return "redirect:/farmers";}
 @GetMapping("/farmers/delete/{id}") public String farmerDelete(@PathVariable Long id){farmers.deleteById(id);return "redirect:/farmers";}
 @GetMapping("/crops") public String cropList(Model m){m.addAttribute("items",crops.findAll());return "crops";}
 @PostMapping("/crops/save") public String cropSave(@RequestParam(required=false) Long id,@RequestParam String name,@RequestParam String season,@RequestParam String sowingDate,@RequestParam String status,@RequestParam String farmerName){Crop c=id==null?new Crop():crops.findById(id).orElse(new Crop());c.setName(name);c.setSeason(season);c.setSowingDate(sowingDate);c.setStatus(status);c.setFarmerName(farmerName);crops.save(c);return "redirect:/crops";}
 @GetMapping("/crops/delete/{id}") public String cropDelete(@PathVariable Long id){crops.deleteById(id);return "redirect:/crops";}
 @GetMapping("/inventory") public String inventoryList(Model m){m.addAttribute("items",inventory.findAll());return "inventory";}
 @PostMapping("/inventory/save") public String inventorySave(@RequestParam(required=false) Long id,@RequestParam String itemName,@RequestParam String category,@RequestParam Integer quantity,@RequestParam String unit,@RequestParam Integer reorderLevel){InventoryItem x=id==null?new InventoryItem():inventory.findById(id).orElse(new InventoryItem());x.setItemName(itemName);x.setCategory(category);x.setQuantity(quantity);x.setUnit(unit);x.setReorderLevel(reorderLevel);inventory.save(x);return "redirect:/inventory";}
 @GetMapping("/inventory/delete/{id}") public String inventoryDelete(@PathVariable Long id){inventory.deleteById(id);return "redirect:/inventory";}
 @GetMapping("/tasks") public String taskList(Model m){m.addAttribute("items",tasks.findAll());return "tasks";}
 @PostMapping("/tasks/save") public String taskSave(@RequestParam(required=false) Long id,@RequestParam String title,@RequestParam String assignedTo,@RequestParam String dueDate,@RequestParam String priority,@RequestParam String status){FarmTask t=id==null?new FarmTask():tasks.findById(id).orElse(new FarmTask());t.setTitle(title);t.setAssignedTo(assignedTo);t.setDueDate(dueDate);t.setPriority(priority);t.setStatus(status);tasks.save(t);return "redirect:/tasks";}
 @GetMapping("/tasks/delete/{id}") public String taskDelete(@PathVariable Long id){tasks.deleteById(id);return "redirect:/tasks";}
 @GetMapping("/advisory") public String advisory(){return "advisory";}
 @GetMapping("/reports") public String reports(Model m){m.addAttribute("farmers",farmers.count());m.addAttribute("crops",crops.count());m.addAttribute("items",inventory.count());m.addAttribute("tasks",tasks.count());return "reports";}
 @GetMapping("/api/summary") @ResponseBody public Map<String,Object> summary(){return Map.of("farmers",farmers.count(),"crops",crops.count(),"inventoryItems",inventory.count(),"tasks",tasks.count(),"lowStockItems",inventory.findAll().stream().filter(InventoryItem::isLowStock).count());}
}
