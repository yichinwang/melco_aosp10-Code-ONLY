package com.siriusxm.emma.platform.clientstatus;

public interface IClientStatus {
    boolean isReady();
    boolean isBackground();
    boolean isLowMemory();
    boolean isAudioInterruption();
    boolean isInHibernation();
    void  setListener(long nativePtr);

    class ClientStatusInfo {
        boolean isReady = false;
        boolean isBackground = false;
        boolean isLowMemory = false;
        boolean isAudioInterruption = false;
        boolean isHibernation = false;
    }
}