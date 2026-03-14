package com.siriusxm.emma.generated;

public class ISatSystemService {

    protected ISatSystemService(long cPtr, boolean cMemoryOwn) {
    }

    protected static long getCPtr(ISatSystemService obj) {
        return 0L;
    }

    protected void swigSetCMemOwn(boolean own) {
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

    public StatusCode queryPackage(Int index) {
        return null;
    }

    public StatusCode queryPackage() {
        return null;
    }

    public StatusCode selectPackage(Int index) {
        return null;
    }

    public StatusCode validatePackage() {
        return null;
    }

    public StatusCode getPellet(VectorInt pellet) {
        return null;
    }

    public StatusCode getPackageIndication(VectorInt packageIndication) {
        return null;
    }

    public StatusCode playIvsmAudio() {
        return null;
    }

    public StatusCode setTimeEpochBias(Int time) {
        return null;
    }

    public StatusCode resetIvsm() {
        return null;
    }

    public StatusCode cleanCycleFiles() {
        return null;
    }

    public static String getServiceTypeName() {
        return "";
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
        return  null;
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

    public ISatSystemService() {
    }
}
