/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import android.os.IBinder;

/**
 * IEsmRestartSubscriber serve for notifying about {@link
 * com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager} restart
 */
public interface IEsmRestartSubscriber {

    /**
     * Notify about {@link ExtendedServiceManagerAdapter} restart
     *
     * @param esmBinder new Binder of {@link
     *     com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}
     */
    void onEsmRestart(IBinder esmBinder);
}
