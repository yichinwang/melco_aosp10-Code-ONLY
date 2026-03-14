/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.eventnotificationlib;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface.IFcaEventNotificationService;

import com.fca.uconnect.managers.IEventNotificationManager;
import com.fca.uconnect.PropertyNotSupported;

import java.util.Set;
import java.util.HashSet;
import java.util.ArrayList;
import java.util.Arrays;

public final class EventNotificationManager implements IEventNotificationManager {

    private final IFcaEventNotificationService mService;

    public EventNotificationManager(IFcaEventNotificationService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return version;
    }

    @Override
    public boolean set(int event) throws PropertyNotSupported {
        boolean result = false;
        try {
            result = mService.set(event);
        } catch (RemoteException e) {
        }
        return result;
    }

    @Override
    public boolean remove(int event) throws PropertyNotSupported  {
        boolean result = false;
        try {
            result = mService.remove(event);
        } catch (RemoteException e) {
        }
        return result;
    }

    @Override
    public ArrayList<Integer> getEvents() throws PropertyNotSupported  {
        Integer[] events = new Integer[0];
        try {
            int[] intEvents = mService.getEvents();
            if (intEvents != null) {
                events = Arrays.stream(intEvents).boxed().toArray(Integer[]::new);
            }
        } catch (RemoteException e) {
        }
        return new ArrayList<Integer>(Arrays.asList(events));
    }
}
