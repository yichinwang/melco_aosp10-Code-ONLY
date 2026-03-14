/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.meaastatusbarservice;

import android.os.RemoteException;

// IStatusBarDynamicContentListener.aidl
public interface IStatusBarDynamicContentListener {
    void onContentPressed(int id) throws RemoteException;
    void onContentShownChange(int id, boolean isShown) throws RemoteException;
}
