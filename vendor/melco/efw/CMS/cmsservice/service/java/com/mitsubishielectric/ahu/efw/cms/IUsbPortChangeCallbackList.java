/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.cms;

import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

public interface IUsbPortChangeCallbackList {

    /**
     * Register {@link IUsbPortChangeCallback} for notifying it about changes on Usb Ports.
     *
     * @param callback of {@link IUsbPortChangeCallback}
     * @return boolean results of method work.
     */
    boolean registerUsbPortChangeCallback(@NonNull IUsbPortChangeCallback callback);

    /**
     * Unregister {@link IUsbPortChangeCallback} from listening about changes on Usb Ports.
     *
     * @param callback of {@link IUsbPortChangeCallback}
     * @return boolean results of method work.
     */
    boolean unregisterUsbPortChangeCallback(@NonNull IUsbPortChangeCallback callback);

    /**
     * Used to reduce duplicated code
     *
     * @param c Callable object
     */
    void broadcast(@NonNull Consumer c);

    interface Consumer {
        void accept(@NonNull IUsbPortChangeCallback l) throws RemoteException;
    }
}
