package com.smartagri.config;
import com.smartagri.model.*; import com.smartagri.repo.*; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration;
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(name="app.demo-data", havingValue="true")
public class DataSeeder {
 @Bean CommandLineRunner seed(FarmerRepository farmers,CropRepository crops,InventoryRepository inventory,FarmTaskRepository tasks){
  return args -> {
   if(farmers.count()==0){farmers.save(new Farmer("Ravi Kumar","9876543210","Guntur","4 acres","ravi@example.com"));farmers.save(new Farmer("Lakshmi Devi","9876501234","Tenali","2.5 acres","lakshmi@example.com"));}
   if(crops.count()==0){crops.save(new Crop("Paddy","Kharif","2026-06-15","Growing","Ravi Kumar"));crops.save(new Crop("Chilli","Rabi","2026-11-10","Planned","Lakshmi Devi"));}
   if(inventory.count()==0){inventory.save(new InventoryItem("Urea","Fertilizer",12,"bags",20));inventory.save(new InventoryItem("Paddy seeds","Seeds",80,"kg",25));inventory.save(new InventoryItem("Neem oil","Pesticide",8,"litres",10));}
   if(tasks.count()==0){tasks.save(new FarmTask("Check irrigation pump","Field Worker","2026-12-16","High","Pending"));tasks.save(new FarmTask("Inspect paddy field","Agriculture Officer","2026-12-17","Medium","In Progress"));}
  };
 }
}
