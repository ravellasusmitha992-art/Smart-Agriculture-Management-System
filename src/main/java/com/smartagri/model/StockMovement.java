package com.smartagri.model;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(indexes=@Index(name="idx_stock_movement_item",columnList="item_id,recorded_at"))
public class StockMovement {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="item_id",nullable=false) private Long itemId;
    @Column(nullable=false,length=200) private String itemName;
    @Column(nullable=false,length=200) private String unit;
    @Column(nullable=false) private int delta;
    @Column(nullable=false) private int quantityBefore;
    @Column(nullable=false) private int quantityAfter;
    @Column(nullable=false,length=200) private String reason;
    @Column(name="recorded_at",nullable=false) private Instant recordedAt;
    protected StockMovement() {}
    public StockMovement(Long itemId,String itemName,String unit,int delta,int before,int after,String reason,Instant recordedAt) {
        this.itemId=itemId;
        this.itemName=itemName;
        this.unit=unit;
        this.delta=delta;
        this.quantityBefore=before;
        this.quantityAfter=after;
        this.reason=reason;
        this.recordedAt=recordedAt;
    }
    public Long getId(){return id;}
    public Long getItemId(){return itemId;}
    public String getItemName(){return itemName;}
    public String getUnit(){return unit;}
    public int getDelta(){return delta;}
    public int getQuantityBefore(){return quantityBefore;}
    public int getQuantityAfter(){return quantityAfter;}
    public String getReason(){return reason;}
    public Instant getRecordedAt(){return recordedAt;}
}
