/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

//IFcaPowerModeService.aidl
package com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface;

import android.os.Binder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPowerStateCallback;
import com.mitsubishielectric.ahu.appservice.fcapowermodeserviceinterface.IFCAPopupStateCallback;

public interface IFcaPowerModeService {
    /**
     * Set the pop-up type and state for cases when an app can display its own pop-up,
     * but we need to communicate with the firmware to keep the back light on.
     *
     * An app will still be responsible to delay the shutdown.
     *
     * Use-Case: PHEV to show the Charge-now pop-up. PHEV can receive the ign State,
     * and also display its own pop-up, but needs to tell the firmware to leave the light on.
     *
     * @param popupTypeID indicates the type of pop-up being displayed.
     * @param popupState of the pop-up.
     * @return boolean if the set is successful and false if not.
     */
    boolean setPopupState(int popupTypeID, int popupState) throws RemoteException;

    /**
     * Registers listening to changes to the power state.
     *
     * @param callBack for power state notifications.
     * @return boolean value to determine success
     */
    boolean registerPowerStateChange(IFCAPowerStateCallback callBack) throws RemoteException;

    /**
     * Unregisters listening to changes to the power state.
     *
     * @param callBack for power state notifications.
     * @return boolean value to determine success
     */
    boolean unregisterPowerStateChange(IFCAPowerStateCallback callBack) throws RemoteException;

    /**
     * Callback interface for power state change notifications.
     *
     * NOTE: thread handling difference, onStateChange will be synchronous,
     * and app should handle pre-shutdown activities before
     * returning the state change thread.
     */

    /**
     * Cancel Timer in callbacks
     */
    void cancelTimer() throws RemoteException;

    /**
     * Registers listening to changes to the pop-up state
     *
     * @param callBack for pop-up state notifications.
     * @return boolean value to determine success
     */
    boolean registerPopupStateChange(IFCAPopupStateCallback callBack) throws RemoteException;

    /**
     * Unregisters listening to changes to the pop-up state.
     *
     * @param callBack for pop-up state notifications.
     * @return boolean value to determine success
     */
    boolean unregisterPopupStateChange(IFCAPopupStateCallback callBack) throws RemoteException;

    public static abstract class Stub extends Binder implements IFcaPowerModeService {

    }
}
