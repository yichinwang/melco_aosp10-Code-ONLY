package com.siriusxm.emma.generated;

public class ISMCUService extends IService{

    protected ISMCUService(long cPtr, boolean cMemoryOwn) {
    }

    protected static long getCPtr(ISMCUService obj) {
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

    public StatusCode startFirmwareUpdateService() {
        return null;
    }

    public StatusCode stopFirmwareUpdateService() {
        return null;
    }

    public StatusCode copUpdateProgress(Int copProgressIncrement) {
        return null;
    }

    public StatusCode capUpdateProgress(Int capProgressIncrement) {
        return null;
    }

    public StatusCode uploadCOP(StdVectorNativeChar bin) {
        return null;
    }

    public StatusCode uploadCAP(StdVectorNativeChar bin) {
        return null;
    }

    public StatusCode copVersion(StringType copVersion) {
        return null;
    }

    public StatusCode capVersion(StringType capVersion) {
        return null;
    }

    public StatusCode startFirmwareUpdate() {
        return null;
    }

    public StatusCode resetModuleAfterUpdate() {
        return null;
    }

    public static String getServiceTypeName() {
        return sxmapiJNI.ISMCUService_getServiceTypeName();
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

    public ISMCUService() {
    }
}
