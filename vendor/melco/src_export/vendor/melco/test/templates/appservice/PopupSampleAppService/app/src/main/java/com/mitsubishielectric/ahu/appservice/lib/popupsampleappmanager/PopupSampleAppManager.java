/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.popupsampleappmanager;

import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.popupsampleappservice.IPopupSampleAppService;

public class PopupSampleAppManager {

    private static final String TAG = "PopupSampleAppManager";
    private static PopupSampleAppManager sInstance;
    private static IPopupSampleAppService sService;

    /**
     * This function returns an instance of PopupSampleAppManager class.
     * @return Instance of PopupSampleAppManager class.
     */
    public static synchronized PopupSampleAppManager getInstance() {
        if (sInstance == null) {
            sInstance = new PopupSampleAppManager();
        }

        return sInstance;
    }

    /**
     * This function sets IBinder of PopupSampleAppService as interface.
     * @param iBinder IBinder of PopupSampleAppService.
     */
    public static void setBinder(IBinder iBinder) {
        try {
            if (iBinder == null) {
                throw new NullPointerException("binder is null.");
            }

            sService = IPopupSampleAppService.Stub.asInterface(iBinder);
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * This function shows a sample popup.
     * @param message string for showing popup.
     * @param showPriority priority for showing popup.
     * @param displayTime display time for showing popup.
     * @throws RemoteException exception
     */
    public void popup(String message, int showPriority, int displayTime) throws RemoteException {
        if (sService == null) {
            throw new NullPointerException("sService is null.");
        }

        sService.popup(message, showPriority, displayTime);
    }
}
