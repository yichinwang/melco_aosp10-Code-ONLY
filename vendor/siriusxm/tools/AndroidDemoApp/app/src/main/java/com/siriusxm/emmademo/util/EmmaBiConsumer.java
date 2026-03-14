package com.siriusxm.emmademo.util;

public interface EmmaBiConsumer<T, U> {
    void accept(T x, U y);
}
