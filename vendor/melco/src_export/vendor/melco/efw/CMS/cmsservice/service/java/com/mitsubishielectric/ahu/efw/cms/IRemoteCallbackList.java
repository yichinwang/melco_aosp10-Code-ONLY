package com.mitsubishielectric.ahu.efw.cms;

import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

public interface IRemoteCallbackList {

    /**
     * Register {@link IConnectionManagementServiceListener} for notifying it about system events
     * and devices states.
     *
     * @param listener of {@link IConnectionManagementService}
     */
    void registerListener(@NonNull IConnectionManagementServiceListener listener);

    /**
     * Unregister {@link IConnectionManagementServiceListener} from listening
     * ConnectionManagementService.
     *
     * @param listener of {@link IConnectionManagementService} which already was registered before.
     */
    void unregisterListener(@NonNull IConnectionManagementServiceListener listener);

    /**
     * Used to reduce duplicated code
     *
     * @param c Callable object
     */
    void broadcast(@NonNull Consumer c);

    /** Get amount of registered listeners */
    int getRegisteredCallbackCount();

    /** Drop all listeners and stop sending notifications */
    void kill();

    interface Consumer {
        void accept(@NonNull IConnectionManagementServiceListener l) throws RemoteException;
    }
}
