/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.eventnotificationlib;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationserviceinterface.IFcaEventNotificationService;

import android.content.Context;
import com.fca.uconnect.managers.IEventNotificationManager;
import java.util.ArrayList;
import java.util.Arrays;

public final class EventNotificationManager implements IEventNotificationManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "EventNotificationManager v2.3";

    private final IFcaEventNotificationService mService;

    public EventNotificationManager(IFcaEventNotificationService serviceConnection) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public boolean set(int event) {
        return true;
    }

    @Override
    public boolean remove(int event) {
        return true;
    }

    @Override
    public ArrayList<Integer> getEvents() {
        return new ArrayList<Integer>(Arrays.asList(new Integer[0]));
    }
}
