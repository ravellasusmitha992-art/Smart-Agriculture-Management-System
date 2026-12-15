package com.smartagri.model;
import jakarta.persistence.*;
@Entity
public class InventoryItem {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String itemName, category, unit; private Integer quantity, reorderLevel;
 public InventoryItem() {}
 public InventoryItem(String itemName,String category,Integer quantity,String unit,Integer reorderLevel){this.itemName=itemName;this.category=category;this.quantity=quantity;this.unit=unit;this.reorderLevel=reorderLevel;}
 public Long getId(){return id;} public String getItemName(){return itemName;} public void setItemName(String v){itemName=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public Integer getQuantity(){return quantity;} public void setQuantity(Integer v){quantity=v;}
 public String getUnit(){return unit;} public void setUnit(String v){unit=v;}
 public Integer getReorderLevel(){return reorderLevel;} public void setReorderLevel(Integer v){reorderLevel=v;}
 public boolean isLowStock(){return quantity!=null && reorderLevel!=null && quantity<=reorderLevel;}
}
