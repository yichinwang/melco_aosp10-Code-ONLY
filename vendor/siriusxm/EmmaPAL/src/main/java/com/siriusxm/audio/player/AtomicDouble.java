package com.siriusxm.audio.player;

import java.util.concurrent.atomic.AtomicLong;

class AtomicDouble extends Number {

    private AtomicLong bits;

    AtomicDouble() {
        this(0.0);
    }

    AtomicDouble(double initialValue) {
        bits = new AtomicLong(Double.doubleToLongBits(initialValue));
    }

    final boolean compareAndSet(double expect, double update) {
        return bits.compareAndSet(Double.doubleToLongBits(expect),
                Double.doubleToLongBits(update));
    }

    public final void set(double newValue) {
        bits.set(Double.doubleToLongBits(newValue));
    }

    public final double get() {
        return Double.longBitsToDouble(bits.get());
    }

    public double doubleValue() {
        return get();
    }

    final double getAndSet(double newValue) {
        return Double.longBitsToDouble(bits.getAndSet(Double.doubleToLongBits(newValue)));
    }

    final boolean weakCompareAndSet(double expect, double update) {
        return bits.weakCompareAndSet(Double.doubleToLongBits(expect),
                Double.doubleToLongBits(update));
    }

    public float floatValue() {
        return (float) doubleValue();
    }

    public int intValue() {
        return (int) get();
    }

    public long longValue() {
        return (long) get();
    }
}
