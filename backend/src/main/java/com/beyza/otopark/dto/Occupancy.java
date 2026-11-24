package com.beyza.otopark.dto;

public final class Occupancy {

    private Occupancy() {
    }

    /** Doluluk yüzdesi (0–100). Kapasite yoksa 0 döner. */
    public static int percent(Number empty, Number capacity) {
        if (empty == null || capacity == null || capacity.doubleValue() <= 0) {
            return 0;
        }
        double p = 100.0 - (empty.doubleValue() * 100.0 / capacity.doubleValue());
        return (int) Math.round(Math.max(0, Math.min(100, p)));
    }
}
