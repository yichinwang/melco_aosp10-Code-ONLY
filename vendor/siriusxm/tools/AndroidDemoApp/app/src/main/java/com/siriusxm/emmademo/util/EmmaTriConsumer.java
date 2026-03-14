package com.siriusxm.emmademo.util;

public interface EmmaTriConsumer<T, U, V> {
    void accept(T x, U y, V z);
}
