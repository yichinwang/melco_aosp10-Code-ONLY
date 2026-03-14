package com.siriusxm.emma.generated;

public class IConversionService extends IService{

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

    public StatusCode getPublicEncryptionKey(SecureStringWrapper key, Int scdpkIndex) {
        return null;
    }

    public StatusCode getFirstPageAsync(SecureStringWrapper encryptSessionKey, Int scdpkIndex, ConversionPage page) {
        return null;
    }

    public StatusCode getNextPageAsync(ConversionPage page, ConversionPage newPage) {
        return null;
    }

    public StatusCode canSubscribe(Bool canSubscribe) {
        return null;
    }

    public StatusCode canManage(Bool canManage) {
        return null;
    }

    public StatusCode getConversionConfiguration(ConversionConfigurationType configurationType) {
        return null;
    }

    public StatusCode setConversionConfiguration(ConversionConfigurationType configurationType) {
        return null;
    }

    public StatusCode getSupportConfigAsync(SupportConfig supportConfig) {
        return null;
    }

    public StatusCode getURLConfigAsync(URLConfig urlConfig) {
        return null;
    }

    public static String getServiceTypeName() {
        return null;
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

    public IConversionService() {
    }

}
