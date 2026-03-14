package com.siriusxm.emma.generated;

import java.math.BigInteger;

public class IvsmAudioPlayStatusServiceEvent {

    private transient long swigCPtr;

    public IvsmAudioPlayStatusServiceEvent(long cPtr, boolean cMemoryOwn) {

    }

    public static long getCPtr(IvsmAudioPlayStatusServiceEvent obj) {
        return 0;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public IvsmAudioPlayStatusServiceEvent() {

    }

    public boolean isStickyEvent() {
        return true;
    }

    public BigInteger getEventId() {
        return BigInteger.valueOf(0);
    }

    public String getName() {
        return "";
    }

    public ServiceEvent.Priority getPriority() {
        return null;
    }

    public String getDescription() {
        return "";
    }

    public static int compare(ServiceEvent e) {
        return 0;
    }

    public static IvsmAudioPlayStatusEvent typeCast(ServiceEvent e) {
        return null;
    }

    public ServiceId getServiceId() {
        return null;
    }

    public AudioHapStatus getData() {
        return null;
    }

}
