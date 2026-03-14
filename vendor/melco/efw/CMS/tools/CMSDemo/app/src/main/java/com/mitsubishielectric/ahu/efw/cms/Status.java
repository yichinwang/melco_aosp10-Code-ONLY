package com.mitsubishielectric.ahu.efw.cms;

public class Status<T> {
    private final T data;
    private final Error error;

    public Status(T data, Error error) {
        this.data = data;
        this.error = error;
    }

    public T getData() {
        return data;
    }

    public Error getError() {
        return error;
    }
}
