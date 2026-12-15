package com.smartagri.service;
public final class StockQuantity {
    private StockQuantity() {}
    public static int adjust(Integer current,int delta) {
        if(current==null || current<0) throw new IllegalArgumentException("Invalid current stock");
        if(delta==0) throw new IllegalArgumentException("Stock movement cannot be zero");
        long next=(long)current+delta;
        if(next<0 || next>Integer.MAX_VALUE) throw new IllegalArgumentException("Stock movement exceeds available capacity");
        return (int)next;
    }
}
