/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.esm;

import android.os.IBinder;


/**
 * {@link IEsmConnectionListener} serve for notifying about connection to
 * {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager} service
 */
public interface IEsmConnectionListener {
    /**
     * When connect to
     * {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}.
     * For example: initializing {@link ExtServiceManagerAdapter}
     *
     * @param esmBinder Binder of
     * {@link com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager}
     */
    void onEsmConnected(IBinder esmBinder);
}
