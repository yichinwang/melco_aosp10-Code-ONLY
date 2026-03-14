package com.siriusxm.emmademo.util;

public interface EmmaConsumer<T> {
    void accept(T param);
}
