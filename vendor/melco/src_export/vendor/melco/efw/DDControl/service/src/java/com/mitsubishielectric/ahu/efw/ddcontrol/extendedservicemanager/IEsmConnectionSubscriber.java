/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import android.os.IBinder;

/**
 * IEsmConnectionSubscriber serve for notifying about connection to {@link
 * com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager} service
 */
public interface IEsmConnectionSubscriber {

    /**
     * When connect to {@link
     * com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}. For example:
     * initializing {@link ExtendedServiceManagerAdapter}
     *
     * @param esmBinder Binder of {@link
     *     com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}
     */
    void onEsmConnection(IBinder esmBinder);
}
