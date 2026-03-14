/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver;

import android.os.IBinder;

/** Interface for monitoring FW Service restart event from ESM */
public interface IFwServiceRestartEventReceiver {

    /** Internal subscription method to be called by ESM broadcast handler */
    void onFwServiceRestarted(String serviceName, IBinder binder);
}
