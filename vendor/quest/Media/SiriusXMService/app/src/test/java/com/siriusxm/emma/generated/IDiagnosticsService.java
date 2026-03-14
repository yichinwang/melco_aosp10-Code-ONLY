package com.siriusxm.emma.generated;

public class IDiagnosticsService extends IService {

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

    public StatusCode getSatDiagnostics(SatDiagnostics diagnostics) {
        return null;
    }

    public StatusCode getIpDiagnostics(IpDiagnostics diagnostics) {
        return null;
    }

    public StatusCode getLineupDiagnostics(Diagnostics.LineupDiagnostics lineupDiagnostics) {
        return null;
    }

    public StatusCode dismissFault() {
        return null;
    }

    public StatusCode dismissQueuedFaults() {
        return null;
    }

    public StatusCode enableFactoryDefaultShutdown() {
        return null;
    }

    public StatusCode enableWatchdog() {
        return null;
    }

    public static String getServiceTypeName() {
        return sxmapiJNI.IDiagnosticsService_getServiceTypeName();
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

    public IDiagnosticsService() {
    }

}
