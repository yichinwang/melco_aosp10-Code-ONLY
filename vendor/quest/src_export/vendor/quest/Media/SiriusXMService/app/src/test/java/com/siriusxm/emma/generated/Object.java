package com.siriusxm.emma.generated;

public class Object {
    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;
    protected transient ObjectCallback defaultCallback;

    public Object(long cPtr, boolean cMemoryOwn) {
        this.swigCMemOwn = cMemoryOwn;
        this.swigCPtr = cPtr;
        this.initDefaultCallback();
    }

    public void initDefaultCallback() {
    }

    public static long getCPtr(Object obj) {
        return 0L;
    }

    /** @deprecated */
    @Deprecated
    public void swigReleaseOwnership() {
    }

    /** @deprecated */
    @Deprecated
    public void swigTakeOwnership() {
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public boolean isDeleted() {
        return false;
    }

    protected void onResult() {
    }

    protected void onRequestInProgress() {
    }

    public Object() {
    }

    public Object(Object arg0) {
    }

    public boolean isNull() {
        return false;
    }

    public AsyncStatus status() {
        return null;
    }

    public void setOnResultCallback(SWIGTYPE_p_std__functionT_void_fsxm__emma__Object_RF_t callback) {
    }

    public void setOnRequestInProgressCallback(SWIGTYPE_p_std__functionT_void_fsxm__emma__Object_RF_t callback) {
    }
}
