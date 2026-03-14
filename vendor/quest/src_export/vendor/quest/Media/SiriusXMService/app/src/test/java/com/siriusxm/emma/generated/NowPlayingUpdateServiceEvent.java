package com.siriusxm.emma.generated;

import java.math.BigInteger;

public class NowPlayingUpdateServiceEvent {

    public NowPlayingUpdateServiceEvent(long cPtr, boolean cMemoryOwn) {

    }

    public static long getCPtr(NowPlayingUpdateServiceEvent obj) {
        return 0;
    }

    protected void finalize() {
        this.delete();
    }

    public synchronized void delete() {

    }

    public NowPlayingUpdateServiceEvent() {

    }

    public boolean isStickyEvent() {
        return false;
    }

    public BigInteger getEventId() {
        return BigInteger.valueOf(1);
    }

    public String getName() {
        return "";
    }

    public ServiceEvent.Priority getPriority() {
        return null;
    }

    public String getDescription() {
        return null;
    }

    public static int compare(ServiceEvent e) {
        return 0;
    }

    public static NowPlayingUpdate typeCast(ServiceEvent e) {
        return null;
    }

    public ServiceId getServiceId() {
        return null;
    }

    public Object getData() {
        return null;
    }
}
