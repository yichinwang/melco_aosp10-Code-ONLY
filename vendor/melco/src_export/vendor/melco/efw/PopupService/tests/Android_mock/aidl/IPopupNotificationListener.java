/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import android.os.RemoteException;
import android.os.IBinder;

public abstract class IPopupNotificationListener {

    public static IBinder TEST_asBinder_ret = null;

    public abstract void onStateChanged(int displayStatus, int extInfo, int receiptNumber) throws RemoteException;
    public abstract PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) throws RemoteException;
    public abstract void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) throws RemoteException;
    public static  IBinder asBinder() {
        return TEST_asBinder_ret;
    }

    public static class Stub extends IPopupNotificationListener {

        public static PopupListItemViewInfo TEST_onListViewGetView_ret = null;

        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) throws RemoteException {

        }

        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) throws RemoteException {
            return TEST_onListViewGetView_ret;
        }

        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) throws RemoteException {

        }
    }
}