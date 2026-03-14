/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// IFcaEventNotificationService.aidl
package com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

public interface IFcaEventNotificationService {

    /**
     * Set the event for the current profile.
     *
     * @param EVENT
     * @return true if request was successful, false if the request failed.
     * @throws PropertyNotSupported if this method is not available.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_WRITE_LOW
     */
    boolean set(int event) throws RemoteException;

    /**
     * Remove the event for the current profile.
     *
     * @param EVENT
     * @return true if request was successful, false if the request failed.
     * @throws PropertyNotSupported if this method is not available.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_WRITE_LOW
     */
    boolean remove(int event) throws RemoteException;

    /**
     * Gets the list of events associated with the current profile.
     *
     * @return an array of events. If there are no events then null is returned.
     *
     * @throws PropertyNotSupported if this method is not available.
     * @RequiresPermission com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_EVENT_READ_LOW
     */
    int[] getEvents() throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaEventNotificationService {

    }
}
