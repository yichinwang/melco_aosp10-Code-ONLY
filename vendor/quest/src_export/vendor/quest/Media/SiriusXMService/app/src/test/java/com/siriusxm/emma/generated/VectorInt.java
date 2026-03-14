package com.siriusxm.emma.generated;

public class VectorInt extends ScalarBase{

    private transient long swigCPtr;

    public VectorInt(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(VectorInt obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
    }

    public VectorInt() {
    }

    public VectorInt(VectorInt rhs) {
    }

    public Int at(long pos) {
        return null;
    }

    public Int front() {
        return new Int(sxmapiJNI.VectorInt_front(this.swigCPtr, this), true);
    }

    public Int back() {
        return new Int(sxmapiJNI.VectorInt_back(this.swigCPtr, this), true);
    }

    public void clear() {
    }

    public long size() {
        return 0L;
    }

    public boolean empty() {
        return false;
    }

    public void push_back(Int value) {
    }
}
