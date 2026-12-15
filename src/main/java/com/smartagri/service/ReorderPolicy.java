package com.smartagri.service;

public final class ReorderPolicy {
    private ReorderPolicy() {}
    public record Recommendation(long orderQuantity, long targetQuantity, boolean lowStock) {}
    public static Recommendation recommend(int onHand, int reorderLevel, int bufferPercent) {
        if (onHand < 0 || reorderLevel < 0 || bufferPercent < 0 || bufferPercent > 200) {
            throw new IllegalArgumentException("Invalid stock quantities or buffer percentage");
        }
        long buffer = ((long) reorderLevel * bufferPercent + 99) / 100;
        long target = (long) reorderLevel + Math.max(1, buffer);
        boolean lowStock = onHand <= reorderLevel;
        return new Recommendation(lowStock ? Math.max(0,target-onHand) : 0, target, lowStock);
    }
}
