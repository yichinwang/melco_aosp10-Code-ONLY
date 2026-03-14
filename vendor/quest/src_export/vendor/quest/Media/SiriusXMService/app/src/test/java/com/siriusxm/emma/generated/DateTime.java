package com.siriusxm.emma.generated;

public class DateTime extends Object{
    private transient long swigCPtr;

    public DateTime(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(DateTime obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public DateTime() {
    }

    public DateTime(Milliseconds millisecondsSince1970) {
    }

    public DateTime(Seconds secondsSince1970) {
    }

    public DateTime(String iso8601String) {
    }

    public DateTime(DateTime other) {
    }

    public Milliseconds milliseconds() {
        return null;
    }

    public Seconds seconds() {
        return null;
    }

    public String iso8601StringWithSeconds() {
        return "";
    }

    public String iso8601StringWithMilliseconds() {
        return "";
    }

    public String iso8601timeStringMeridian() {
        return "";
    }

    public boolean isNull() {
        return true;
    }
}