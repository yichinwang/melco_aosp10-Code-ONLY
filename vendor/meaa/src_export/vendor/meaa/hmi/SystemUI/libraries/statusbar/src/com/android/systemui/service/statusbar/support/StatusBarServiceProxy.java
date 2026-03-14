/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.support;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.drawable.Icon;
import android.os.IBinder;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.android.systemui.service.statusbar.meaastatusbarservice.IMeaaStatusBarService;
import com.android.systemui.service.statusbar.meaastatusbarservice.MeaaStatusBarService;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.Locale;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
final class StatusBarServiceProxy {

    private static final String LOG_TAG = StatusBarServiceProxy.class.getSimpleName();
    private IMeaaStatusBarService mMeaaStatusBarService;

    StatusBarServiceProxy(Context context) {
        subscribeMeaaStatusBarService(context);
    }

    private void subscribeMeaaStatusBarService(Context context) {
        GLog.d(LOG_TAG, "subscribeMeaaStatusBarService()");
        context.bindService(
                new Intent(context, MeaaStatusBarService.class), new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder service) {
                        mMeaaStatusBarService = IMeaaStatusBarService.Stub.asInterface(service);
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {
                        mMeaaStatusBarService = null;
                    }
                }, Context.BIND_FOREGROUND_SERVICE);
    }

    final void setShortcutIcon(int shortcut, Icon expandedIcon, Icon favoritesIcon, boolean isPersistent) {
        GLog.i(LOG_TAG, "setShortcutIcon=" + shortcut + ", expandedIcon=" + expandedIcon +
                ", favoritesIcon=" + favoritesIcon + ", isPersistent=" + isPersistent);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.setShortcutIcon(shortcut, expandedIcon, favoritesIcon, isPersistent);
            } catch (RemoteException ignored) {
                GLog.w(LOG_TAG, "setShortcutIcon remoteException");
            }
        } else {
            GLog.i(LOG_TAG, "setShortcutIcon mMeaaStatusBarService=null");
        }
    }

    final void setShortcutIconAvailability(int shortcut, boolean isEnabled) {
        GLog.i(LOG_TAG, "setShortcutIconAvailability=" + shortcut + ",isEnabled=" + isEnabled);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.setShortcutIconAvailability(shortcut, isEnabled);
            } catch (RemoteException ignored) {
                GLog.w(LOG_TAG, "setShortcutIconAvailability remoteException");
            }
        } else {
            GLog.i(LOG_TAG, "setShortcutIconAvailability mMeaaStatusBarService=null");
        }
    }

    final void setShortcutText(int shortcut, String text, boolean isPersistent) {
        GLog.i(LOG_TAG, "setShortcutText=" + shortcut + ",text=" + text + ",isPersistent=" + isPersistent);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.setShortcutText(shortcut, text, isPersistent);
            } catch (RemoteException ignored) {
                GLog.w(LOG_TAG, "setShortcutText remoteException");
            }
        } else {
            GLog.i(LOG_TAG, "setShortcutText mMeaaStatusBarService=null");
        }
    }

    final void addInfoAreaView(RemoteViews remoteViews, int priority, String uniqueKey) {
        GLog.i(LOG_TAG, "addInfoAreaView: remoteViews = " + remoteViews + " priority = " +
                priority + " uniqueKey " + uniqueKey + " mMeaaStatusBarService " + mMeaaStatusBarService);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.addInfoAreaView(remoteViews, priority, uniqueKey);
            } catch (RemoteException ignored) {
                GLog.w(LOG_TAG, "addInfoAreaView remoteException");
            }
        } else {
            GLog.i(LOG_TAG, "addInfoAreaView mMeaaStatusBarService=null");
        }
    }

    final void removeInfoAreaView(String uniqueKey) {
        GLog.i(LOG_TAG, "removeInfoAreaView: key = " + uniqueKey + " mMeaaStatusBarService "
                + mMeaaStatusBarService);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.removeInfoAreaView(uniqueKey);
            } catch (RemoteException ignored) {
                GLog.w(LOG_TAG, "removeInfoAreaView remoteException");
            }
        } else {
            GLog.i(LOG_TAG, "removeInfoAreaView mMeaaStatusBarService=null");
        }
    }

    final void updateOutsideTemperature(String value) {
        String logString = String.format(Locale.US, "updateOutsideTemperature(%s)",
                value);
        GLog.i(LOG_TAG, logString);
        if (mMeaaStatusBarService != null) {
            try {
                mMeaaStatusBarService.updateOutsideTemperature(value);
            } catch (RemoteException ignored) {
                GLog.w(LOG_TAG, "updateOutsideTemperature remoteException");
            }
        } else {
            GLog.i(LOG_TAG, "updateOutsideTemperature mMeaaStatusBarService=null");
        }
    }
}
