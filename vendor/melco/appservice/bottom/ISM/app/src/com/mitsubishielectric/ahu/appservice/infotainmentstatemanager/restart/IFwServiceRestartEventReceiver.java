package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart;

import android.os.IBinder;

/** Interface for monitoring FW Service restart event from ESM */
public interface IFwServiceRestartEventReceiver {

    /** Internal subscription method to be called by ESM broadcast handler */
    void onFwServiceRestarted(String serviceName, IBinder binder);
}
