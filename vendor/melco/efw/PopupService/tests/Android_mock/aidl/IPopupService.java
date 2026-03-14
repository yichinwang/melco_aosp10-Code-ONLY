/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.popupservice;

import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.IPopupObserver;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupStatus;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.app.Service;
import android.content.Intent;

public abstract class IPopupService extends Service implements IBinder {

    abstract int showExt(ExtPopupReqInfo popupReqInfo, IPopupNotificationListener listener) throws RemoteException;
    abstract boolean cancel(int receiptNumber, boolean needReply) throws RemoteException;
    abstract boolean update(int receiptNumber, boolean operationEnabled, Bundle displayStrings, Bundle displayImages) throws RemoteException;
    abstract boolean updateExt(int receiptNumber, ExtPopupUpdateInfo popupUpdateInfo) throws RemoteException;
    abstract boolean addObserver(IPopupObserver observer) throws RemoteException;
    abstract boolean removeObserver(IPopupObserver observer) throws RemoteException;
    abstract PopupStatus[] getStackInfo() throws RemoteException;
    abstract boolean isChecked(int resourceId) throws RemoteException;

    public static IPopupService asInterface(IBinder binder) {
        return null;
    }

    public static class Stub extends IPopupService {

        public static IPopupService TEST_asInterface_ret = null;
        public static int TEST_showExt_displayStatus = 0;

        public static IPopupService asInterface(IBinder binder) {
            return TEST_asInterface_ret;
        }

        @Override
        public int showExt(ExtPopupReqInfo popupReqInfo, IPopupNotificationListener listener) throws RemoteException {

            try {
                listener.onStateChanged(TEST_showExt_displayStatus, 0, 0);
                listener.onListViewGetView(TEST_showExt_displayStatus, 0, 0);
                listener.onSeekBarProgressChanged(TEST_showExt_displayStatus, 0, 0);
            } catch (Exception e) {

            }
            return 0;
        }

        @Override
        public boolean cancel(int receiptNumber, boolean needReply) throws RemoteException {
            return false;
        }

        @Override
        public boolean update(int receiptNumber, boolean operationEnabled, Bundle displayStrings, Bundle displayImages)
                throws RemoteException {
            return false;
        }

        @Override
        public boolean updateExt(int receiptNumber, ExtPopupUpdateInfo popupUpdateInfo) throws RemoteException {
            return false;
        }

        @Override
        public boolean addObserver(IPopupObserver observer) throws RemoteException {
            return false;
        }

        @Override
        public boolean removeObserver(IPopupObserver observer) throws RemoteException {
            return false;
        }

        @Override
        public PopupStatus[] getStackInfo() throws RemoteException {
            return null;
        }

        @Override
        public boolean isChecked(int resourceId) throws RemoteException {
            return false;
        }

        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }

        public void linkToDeath(DeathRecipient recipient, int flags)
            throws RemoteException {

        }

        public boolean unlinkToDeath(DeathRecipient recipient, int flags) {
            return false;
        }
    }
}