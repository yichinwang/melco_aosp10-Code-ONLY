/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaSecureTimeManager.aidl
package com.mitsubishielectric.ahu.appservice.fcasecuretimeserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

public interface IFcaSecureTimeService {

    /**
     * Get the current time in milliseconds.
     *
     * Provides a date and time that is not modifiable through customer facing interfaces. This class
     * provides constant time. The time is based on a time service and is sync'ed with the system time clock. If the
     * time service is not available the system time is used.
     *
     * @return the difference, measured in milliseconds, between the current time and midnight, January 1, 1970 UTC.
     *
     */
    long getTimeMilli() throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaSecureTimeService {

    }
}
