package com.siriusxm.emma.generated;
import com.siriusxm.emma.generated.FaultEventTypes.Core.Failure;

public class FaultEventCore extends FaultEvent{
    private transient long swigCPtr;

    public FaultEventCore(long cPtr, boolean cMemoryOwn) {
        super(sxmapiJNI.FaultEventCore_SWIGUpcast(cPtr), cMemoryOwn);
        this.swigCPtr = cPtr;
    }

    public static long getCPtr(FaultEventCore obj) {
        return obj == null ? 0L : obj.swigCPtr;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {
        if (this.swigCPtr != 0L) {
            if (this.swigCMemOwn) {
                this.swigCMemOwn = false;
                sxmapiJNI.delete_FaultEventCore(this.swigCPtr);
            }

            this.swigCPtr = 0L;
        }

        super.delete();
    }

    public FaultEventCore() {
        this(sxmapiJNI.new_FaultEventCore__SWIG_0(), true);
    }

    public FaultEventCore(Failure type) {
        this(sxmapiJNI.new_FaultEventCore__SWIG_1(type.swigValue()), true);
    }

    public FaultEventCore(FaultEventCore others) {
        this(sxmapiJNI.new_FaultEventCore__SWIG_2(getCPtr(others), others), true);
    }

    public String name() {
        return sxmapiJNI.FaultEventCore_name(this.swigCPtr, this);
    }

    public static FaultEventCore instance() {
        return new FaultEventCore(sxmapiJNI.FaultEventCore_instance(), false);
    }

    public FaultEventCoreFailureType failure() {
        return new FaultEventCoreFailureType(sxmapiJNI.FaultEventCore_failure(this.swigCPtr, this), true);
    }

    public boolean isNull() {
        return sxmapiJNI.FaultEventCore_isNull(this.swigCPtr, this);
    }
}
