package com.siriusxm.emma.generated;

public class ServiceManager {
    private transient long swigCPtr;
    protected transient boolean swigCMemOwn;

    public ServiceManager(long cPtr, boolean cMemoryOwn) {
    }

    public static long getCPtr(ServiceManager obj) {
        return 0L;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public ServiceManager() {

    }

    public LibraryVersion getVersionInfo() {
        return null;
    }

    public ServiceStatus initialize() {
        return null;
    }

    public ServiceStatus uninitialize() {
        return null;
    }

    public ServiceStatus startServiceManager() {
        return null;
    }

    public ServiceStatus stopServiceManager() {
        return null;
    }

    public ServiceStatus getServiceManagerState(ServiceManagerStateType state) {
        return null;
    }

    public ServiceStatus addServiceManagerListener(IServiceManagerListener listener) {
        return null;
    }

    public ServiceStatus removeServiceManagerListener(IServiceManagerListener listener) {
        return null;
    }

    public ServiceStatus isServiceRegistered(String serviceName, Bool isRegistered) {
        return null;
    }

    public ServiceStatus findServiceByName(String serviceName, IService service) {
        return null;
    }

    public ServiceStatus getServiceInfoDirectory(StdServiceInfoList serviceInfos) {
        return null;
    }

    public ServiceStatus getServiceInfoByInterface(String interfaceName, StdServiceInfoList serviceInfos) {
        return null;
    }

    public ServiceStatus isServiceInterfaceRegistered(String interfaceName, Bool isRegistered) {
        return null;
    }

    public ServiceStatus sleep() {
        return null;
    }

    public ServiceStatus wakeup() {
        return null;
    }

    public ServiceStatus getUserDataService(IUserDataService service) {
        return null;
    }

    public ServiceStatus getAnalyticsService(IAnalyticsService service) {
        return null;
    }

    public ServiceStatus getDiagnosticsService(IDiagnosticsService service) {
        return null;
    }

    public ServiceStatus getAudioPlayerService(IAudioPlayerService service) {
        return null;
    }

    public ServiceStatus getConversionService(IConversionService service) {
        return null;
    }

    public ServiceStatus getSportsService(ISportsService service) {
        return null;
    }

    public ServiceStatus getSatSystemService(ISatSystemService service) {
        return null;
    }

    public ServiceStatus getSMCUService(ISMCUService service) {
        return null;
    }

    public ServiceStatus getSearchService(ISearchService service) {
        return null;
    }

    public ServiceStatus getVoiceSearchService(IVoiceSearchService service) {
        return null;
    }

    public ServiceStatus getCEService(ICEService service) {
        return null;
    }
}
