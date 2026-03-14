/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.os.RemoteException;

// IStatusBarShortcutListener.aidl
public interface IStatusBarShortcutListener {
    void onIconPressed(int id) throws RemoteException;
    void onIconShownChange(int id, boolean isShown) throws RemoteException;
}
