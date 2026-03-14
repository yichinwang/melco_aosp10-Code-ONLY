/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;

/**
 * IPopupManagerAdapter serves to encapsulate platform specific PopupManager for
 * IAbnormalStatusNotificationProcessorListener classes for unit testing needs
 */
public interface IPopupManagerAdapter {

    /**
     * Copy from PopupManager.
     *
     * @see com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager#show(ExtPopupReqInfo,
     *     ExtPopupNotificationListener)
     *     <p>Show.
     * @param popupReqInfo info
     * @param listener listener
     * @return number
     * @throws RemoteException remote exception
     */
    int show(ExtPopupReqInfo popupReqInfo, ExtPopupNotificationListener listener)
            throws RemoteException;

    /**
     * Copy from PopupManager.
     *
     * @see com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager#cancel(int, boolean)
     * @param receiptNumber The receipt number which is issued when the popup is first requested to
     *     be shown.
     * @param needReply Necessity of result notification of cancel procedure.
     * @return Return true if the request is accepted, Return false if the request is not accepted.
     * @throws RemoteException Service connection error.
     */
    boolean cancel(int receiptNumber, boolean needReply) throws RemoteException;
}
