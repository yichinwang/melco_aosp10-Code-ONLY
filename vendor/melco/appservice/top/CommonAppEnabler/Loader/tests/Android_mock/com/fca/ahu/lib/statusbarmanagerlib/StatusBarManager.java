/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.statusbarmanagerlib;

import com.android.systemui.service.statusbar.meaastatusbarservice.ISecondPartyAppService;

import com.fca.uconnect.managers.IStatusBarManager;
import android.widget.RemoteViews;

public final class StatusBarManager implements IStatusBarManager {

    public final static long TIME_INVALID = -1;

    private final String mVersion = "StatusBarManager v0.1";

    private final ISecondPartyAppService mService;

    public StatusBarManager(ISecondPartyAppService serviceConnection) {
        mService = serviceConnection;
    }

    public StatusBarManager(ISecondPartyAppService serviceConnection, int id) {
        mService = serviceConnection;
    }

    @Override
    public String getManagerVersion() {
        return mVersion;
    }

    @Override
    public int setDynamicContentToNotification(RemoteViews dynamicContentRv, int priority, FCAIStatusBarDynamicContent callback) {
        return -1;
    }

    @Override
    public boolean removeNotification(int id) {
        return false;
    }

    @Override
    public int addIconToStatusBarList(RemoteViews iconCfgRv, FCAIStatusBarIconCallback callback) {
        return -1;
    }

    @Override
    public boolean removeIconFromStatusBarlist(int id) {
        return false;
    }

    @Override
    public boolean registerStatusBarDynamicContentChange(FCAIStatusBarDynamicContent callBack) {
        return false;
    }

    @Override
    public boolean unregisterStatusBarDynamicContentChange(FCAIStatusBarDynamicContent callBack) {
        return false;
    }

    @Override
    public boolean registerStatusBarIconChange(FCAIStatusBarIconCallback callBack) {
        return false;
    }

    @Override
    public boolean unregisterStatusBarIconChange(FCAIStatusBarIconCallback callBack) {
        return false;
    }

}
