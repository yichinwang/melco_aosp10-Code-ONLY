package com.siriusxm.emma.generated;

public class FaultEventTuneFailed extends FaultEvent{
    private transient long swigCPtr;

    public FaultEventTuneFailed(long cPtr, boolean cMemoryOwn) {
        super(sxmapiJNI.FaultEventTuneFailed_SWIGUpcast(cPtr), cMemoryOwn);
    }

    public static long getCPtr(FaultEventTuneFailed obj) {
        return 0L;
    }


    public synchronized void delete() {
    }

    public FaultEventTuneFailed() {
        this(sxmapiJNI.new_FaultEventTuneFailed__SWIG_0(), true);
    }

    public FaultEventTuneFailed(int httpCode) {
        this(sxmapiJNI.new_FaultEventTuneFailed__SWIG_1(httpCode), true);
    }

    public FaultEventTuneFailed(FaultEventTuneFailedHttpCodeType type) {
        this(sxmapiJNI.new_FaultEventTuneFailed__SWIG_2(FaultEventTuneFailedHttpCodeType.getCPtr(type), type), true);
    }

    public FaultEventTuneFailed(FaultEventTuneFailed others) {
        this(sxmapiJNI.new_FaultEventTuneFailed__SWIG_3(getCPtr(others), others), true);
    }

    public String name() {
        return sxmapiJNI.FaultEventTuneFailed_name(this.swigCPtr, this);
    }

    public static FaultEventTuneFailed instance() {
        return new FaultEventTuneFailed(sxmapiJNI.FaultEventTuneFailed_instance(), false);
    }

    public FaultEventTuneFailedHttpCodeType code() {
        return new FaultEventTuneFailedHttpCodeType(sxmapiJNI.FaultEventTuneFailed_code(this.swigCPtr, this), true);
    }

    public boolean isNull() {
        return sxmapiJNI.FaultEventTuneFailed_isNull(this.swigCPtr, this);
    }
}
