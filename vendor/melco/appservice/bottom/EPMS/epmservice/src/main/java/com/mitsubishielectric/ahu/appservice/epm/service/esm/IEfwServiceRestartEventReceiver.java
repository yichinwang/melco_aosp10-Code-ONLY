package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import android.os.IBinder;

/** Interface for monitoring FW Service restart event from ESM */
public interface IEfwServiceRestartEventReceiver {

    /** Internal subscription method to be called by ESM broadcast handler */
    void onEfwServiceRestarted(String serviceName, IBinder binder);
}
