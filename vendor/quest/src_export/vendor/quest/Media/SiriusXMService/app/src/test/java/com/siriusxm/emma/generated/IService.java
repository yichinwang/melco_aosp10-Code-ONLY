package com.siriusxm.emma.generated;

public class IService {
    private transient long swigCPtr;
    private transient boolean swigCMemOwn;

    protected IService(long cPtr, boolean cMemoryOwn) {
    }

    protected static long getCPtr(IService obj) {
        return 0L;
    }

    protected void swigSetCMemOwn(boolean own) {
        this.swigCMemOwn = own;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {


    }

    protected void swigDirectorDisconnect() {
    }

    public void swigReleaseOwnership() {
    }

    public void swigTakeOwnership() {
    }

    public ServiceStatus addServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus removeServiceListener(IServiceListenerWeakPtr listener) {
        return null;
    }

    public ServiceStatus startService() {
        return null;
    }

    public ServiceStatus stopService() {
        return null;
    }

    public ServiceStatus getServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus setServiceConfiguration(SWIGTYPE_p_std__shared_ptrT_sxm__emma__IServiceConfiguration_t config) {
        return null;
    }

    public ServiceStatus getServiceState(ServiceStateScalar state) {
        return null;
    }

    public String getServiceName() {
        return "";
    }

    public StdStringList getServiceInterfaces() {
        return null;
    }

    public ServiceVersion getServiceVersion() {
        return null;
    }

    public ServiceInfo getServiceInfo() {
        return null;
    }

    public ServiceId getServiceId() {
        return null;
    }

    public ServiceStatus forceUpdate() {
        return null;
    }

    public ServiceStatus sleep() {
        return null;
    }

    public ServiceStatus wakeup() {
        return null;
    }

    public IService() {
    }
}
