/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.os.IBinder;
import android.widget.RemoteViews;
import com.android.systemui.service.statusbar.meaastatusbarservice.IStatusBarShortcutListener;
import com.android.systemui.service.statusbar.meaastatusbarservice.IStatusBarDynamicContentListener;

import android.os.RemoteException;

import com.android.systemui.service.statusbar.meaastatusbarservice.ILinkToDeathObject;

// IMeaaStatusBarService.aidl
public interface ISecondPartyAppService {

    int registerNewClient(ILinkToDeathObject o) throws RemoteException;
    int setDynamicContent(RemoteViews dynamicContentRv, int priority, int connectionId) throws RemoteException;
    boolean removeNotification(int id, int connectionId) throws RemoteException;
    int addIconToStatusBarList(RemoteViews iconCfgRv, int connectionId) throws RemoteException;
    boolean removeIconFromStatusBarList(int id, int connectionId) throws RemoteException;
    boolean registerStatusBarDynamicContentListener(IStatusBarDynamicContentListener l, int connectionId) throws RemoteException;
    boolean unregisterStatusBarDynamicContentListener(IStatusBarDynamicContentListener l, int connectionId) throws RemoteException;
    boolean registerStatusBarIconListener(IStatusBarShortcutListener l, int connectionId) throws RemoteException;
    boolean unregisterStatusBarIconListener(IStatusBarShortcutListener l, int connectionId) throws RemoteException;

    public static class Stub implements ISecondPartyAppService {
        static int i = 0;
        public int registerNewClient(ILinkToDeathObject o) throws RemoteException {
            if(i++ == 0){
                return 0;
            }
            else {
                throw new RemoteException();
            }
        }
        public int setDynamicContent(RemoteViews dynamicContentRv, int priority, int connectionId) { return 0; }
        public boolean removeNotification(int id, int connectionId) { return false; }
        public int addIconToStatusBarList(RemoteViews iconCfgRv, int connectionId) { return 0; }
        public boolean removeIconFromStatusBarList(int id, int connectionId) {return false; }
        public boolean registerStatusBarDynamicContentListener(IStatusBarDynamicContentListener l, int connectionId) { return false; }
        public boolean unregisterStatusBarDynamicContentListener(IStatusBarDynamicContentListener l, int connectionId) { return false; }
        public boolean registerStatusBarIconListener(IStatusBarShortcutListener l, int connectionId) { return false; }
        public boolean unregisterStatusBarIconListener(IStatusBarShortcutListener l, int connectionId) { return false; }

        public static Object asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            } else {
                return new ISecondPartyAppService.Stub();
            }
        }
    }
}
