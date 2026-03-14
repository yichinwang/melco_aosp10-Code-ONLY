/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.domain.common;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.common.appsdisabler.TBMAppsStatusHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.ILauncherServiceInterface;
import com.mitsubishielectric.ahu.launcher.lib.common.IOnAccountInitializedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.IPagesUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.IShortcutUpdatesListener;
import com.mitsubishielectric.ahu.launcher.lib.common.IWidgetUpdatedListener;
import com.mitsubishielectric.ahu.launcher.lib.common.ITBMAppsStatusUpdatedListener;

import java.util.HashSet;
import java.util.Set;


/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LauncherServiceProxy {
    private final static String PACKAGE_NAME = "com.mitsubishielectric.ahu.launcher.service";
    private final static String CLASS_NAME = "com.mitsubishielectric.ahu.launcher.service.LauncherService";
    public static final String INTENT_EXTRA_LAUNCHER_SERVICE_CALL =
            "INTENT_EXTRA_LAUNCHER_SERVICE_CALL";
    private static final String TAG = LauncherServiceProxy.class.getSimpleName();
    private final Context mContext;
    private ILauncherServiceInterface mServiceInterface;
    private Set<IShortcutUpdatesListener> mShortcutUpdatesListeners;
    private Set<IOnAccountInitializedListener> mAccountInitializedListeners;
    private Set<IWidgetUpdatedListener> mWidgetUpdatedListeners;
    private Set<ITBMAppsStatusUpdatedListener> mTBMAppsStatusUpdatedListeners;
    private Set<IPagesUpdatedListener> mPagesUpdatedListeners;


    public LauncherServiceProxy(Context context) {
        GLog.d(TAG, "LauncherServiceProxy()");
        mContext = context;
    }

    public void init() {
        GLog.d(TAG, "init()");
        mShortcutUpdatesListeners = new HashSet<>();
        mAccountInitializedListeners = new HashSet<>();
        mWidgetUpdatedListeners = new HashSet<>();
        mTBMAppsStatusUpdatedListeners = new HashSet<>();
        mPagesUpdatedListeners = new HashSet<>();
        ServiceConnection mServiceConnection = new ServiceConnection() {

            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                GLog.d(TAG, "onServiceConnected()");
                mServiceInterface = ILauncherServiceInterface.Stub.asInterface(service);
                mShortcutUpdatesListeners.forEach(
                        listener -> registerOnShortcutUpdatesListenerInternal(listener));
                mAccountInitializedListeners.forEach(
                        listener -> registerOnAccountInitializedListenerInternal(listener));
                mWidgetUpdatedListeners.forEach(
                        listener -> registerOnWidgetUpdatedListenerInternal(listener));
                mTBMAppsStatusUpdatedListeners.forEach(
                        listener -> registerOnTBMAppsStatusUpdatedListenerInternal(listener)
                );
                mPagesUpdatedListeners.forEach(
                        listener -> registerOnPagesUpdatedListenerInternal(listener));
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                GLog.d(TAG, "onServiceDisconnected()");
                mServiceInterface = null;
            }
        };

        Intent intent = new Intent();
        intent.setAction(INTENT_EXTRA_LAUNCHER_SERVICE_CALL);
        intent.setClassName(PACKAGE_NAME, CLASS_NAME);
        mContext.bindService(intent, mServiceConnection, Context.BIND_AUTO_CREATE);
    }

    public void removeShortcutIdFromSystem(int id) {
        GLog.d(TAG, "removeShortcutIdFromSystem(); id = " + id + ", service = "
                + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.removeShortcutIdFromSystem(id);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while removing the shortcut id");
            }
        }
    }

    public RemoteViews getShortcutRemoteView(int id) {
        GLog.d(TAG, "getShortcutRemoteView(); id = " + id + ", service = " + mServiceInterface);
        RemoteViews views = null;
        if (mServiceInterface != null) {
            try {
                views = mServiceInterface.getShortcutRemoteView(id);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while getting the shortcut remote view");
            }
        }
        return views;
    }

    public int recoverShortcut(ComponentName componentName, Bundle bundle, RemoteViews remoteViews) {
        GLog.d(TAG, "recoverShortcut(); componentName = " + componentName + ", bundle = "
                + bundle.toString() + ", remoteViews = " + remoteViews + ", service = " + mServiceInterface);
        int id = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (mServiceInterface != null) {
            try {
                id = mServiceInterface.recoverShortcut(componentName, bundle, remoteViews);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while recovering a shortcut");
            }
        }
        return id;
    }

    public void registerOnShortcutUpdatesListener(IShortcutUpdatesListener l) {
        GLog.d(TAG, "registerOnShortcutUpdatesListener(); listener = " + l);
        mShortcutUpdatesListeners.add(l);
        registerOnShortcutUpdatesListenerInternal(l);
    }

    private void registerOnShortcutUpdatesListenerInternal(IShortcutUpdatesListener l) {
        GLog.d(TAG, "registerOnShortcutUpdatesListenerInternal(); listener = " + l
                + ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.registerOnShortcutUpdatesListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while registering a shortcut updates listener");
            }
        }
    }

    public void unregisterOnShortcutUpdatesListener(IShortcutUpdatesListener l) {
        GLog.d(TAG, "unregisterOnShortcutUpdatesListener(); listener = " + l + ", service = "
                + mServiceInterface);
        mShortcutUpdatesListeners.remove(l);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.unregisterOnShortcutUpdatesListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while unregistering a shortcut updates listener");
            }
        }
    }

    public int allocateIdAndBindShortcut(ComponentName componentName, Bundle bundle) {
        GLog.d(TAG, "allocateIdAndBindShortcut(); componentName = " + componentName +
                ", bundle = " + bundle + ", service = " + mServiceInterface);
        int id = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (mServiceInterface != null) {
            try {
                id = mServiceInterface.allocateIdAndBindShortcut(componentName, bundle);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while allocating and binding a new id");
            }
        }
        return id;
    }

    public void registerOnAccountInitializedListener(IOnAccountInitializedListener l) {
        GLog.d(TAG, "registerOnAccountInitializedListener(); listener = " + l);
        if (!mAccountInitializedListeners.add(l)) {
            GLog.d(TAG, "The listener is already registered. Skip");
            return;
        }
        registerOnAccountInitializedListenerInternal(l);
    }

    private void registerOnAccountInitializedListenerInternal(IOnAccountInitializedListener l) {
        GLog.d(TAG, "registerOnAccountInitializedListenerInternal(); listener = " + l
                + ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.registerOnAccountInitializedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while registering account initialized listener");
            }
        }
    }

    public void unregisterOnAccountInitializedListener(IOnAccountInitializedListener l) {
        GLog.d(TAG, "unregisterOnAccountInitializedListener(); listener = " + l
                + ", service = " + mServiceInterface);
        mAccountInitializedListeners.remove(l);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.unregisterOnAccountInitializedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while unregistering account initialized listener");
            }
        }
    }

    public int allocateIdAndBindWidget(ComponentName componentName, Bundle bundle) {
        GLog.d(TAG, "allocateIdAndBindWidget(); componentName = " + componentName
                + ", bundle = " + bundle + ", service = " + mServiceInterface);
        int id = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (mServiceInterface != null) {
            try {
                id = mServiceInterface.allocateIdAndBindWidget(componentName, bundle);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while allocating and binding a new id");
            }
        }
        return id;
    }

    public void registerOnWidgetUpdatedListener(IWidgetUpdatedListener l) {
        GLog.d(TAG, "registerOnWidgetUpdatedListener(); listener = " + l);
        mWidgetUpdatedListeners.add(l);
        registerOnWidgetUpdatedListenerInternal(l);
    }

    private void registerOnWidgetUpdatedListenerInternal(IWidgetUpdatedListener l) {
        GLog.d(TAG, "registerOnWidgetUpdatedListenerInternal(); listener = " + l
                + ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.registerOnWidgetUpdatedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while registering a widget updated listener");
            }
        }
    }

    public void unregisterOnWidgetUpdatedListener(IWidgetUpdatedListener l) {
        GLog.d(TAG, "unregisterOnWidgetUpdatedListener(); listener = " + l + ", service = "
                + mServiceInterface);
        mWidgetUpdatedListeners.remove(l);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.unregisterOnWidgetUpdatedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while unregistering a widget updated listener");
            }
        }
    }

    public int registerOnTBMAppsStatusUpdatedListener(ITBMAppsStatusUpdatedListener l) {
        mTBMAppsStatusUpdatedListeners.add(l);
        return registerOnTBMAppsStatusUpdatedListenerInternal(l);
    }

    private int registerOnTBMAppsStatusUpdatedListenerInternal(ITBMAppsStatusUpdatedListener l) {
        GLog.d(TAG, "registerOnTBMAppsStatusUpdatedListener(); listener = " + l
                + ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                return mServiceInterface.registerOnTBMAppsStatusUpdatedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while registering a tbm apps status updated listener");
            }
        }
        return TBMAppsStatusHelper.APP_CODE_AVAILABLE;
    }

    public void unregisterOnTBMAppsStatusUpdatedListener(ITBMAppsStatusUpdatedListener l) {
        GLog.d(TAG, "unregisterOnTBMAppsStatusUpdatedListener(); listener = " + l + ", service = "
                + mServiceInterface);
        mTBMAppsStatusUpdatedListeners.remove(l);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.unregisterOnTBMAppsStatusUpdatedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while unregistering a tbm apps status updated listener");
            }
        }
    }

    public void removeWidgetIdFromSystem(int id) {
        GLog.d(TAG, "removeWidgetIdFromSystem(); id = " + id + ", service = "
                + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.removeWidgetIdFromSystem(id);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while removing the widget id");
            }
        }
    }

    public void registerOnPagesUpdatedListener(IPagesUpdatedListener l) {
        GLog.d(TAG, "registerOnPagesUpdatedListener(); listener = " + l);
        if (!mPagesUpdatedListeners.add(l)) {
            GLog.d(TAG, "The listener is already registered. Skip");
            return;
        }
        registerOnPagesUpdatedListenerInternal(l);
    }

    private void registerOnPagesUpdatedListenerInternal(IPagesUpdatedListener l) {
        GLog.d(TAG, "registerOnPagesUpdatedListenerInternal(); listener = " + l
                + ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.registerOnPagesUpdatedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while registering pages updated listener");
            }
        }
    }

    public void unregisterOnPagesUpdatedListener(IPagesUpdatedListener l) {
        GLog.d(TAG, "unregisterOnPagesUpdatedListener(); listener = " + l + ", service = "
                + mServiceInterface);
        mPagesUpdatedListeners.remove(l);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.unregisterOnPagesUpdatedListener(l);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while unregistering pages updated listener");
            }
        }
    }

    public void savePages(String pages) {
        GLog.d(TAG, "savePages(); pages = " + pages + ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.savePages(pages);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while saving pages");
            }
        }
    }

    public void setLastModeSkippedPackage(String packageName) {
        GLog.d(TAG, "setLastModeSkippedPackage(); packageName = " + packageName +
                ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.setLastModeSkippedPackage(packageName);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while skipping top package name change");
            }
        }
    }

    public void updateShortcutBundle(int id, Bundle bundle) {
        GLog.d(TAG, "updateShortcutBundle(); id = " + id + ", bundle = " + bundle +
                ", service = " + mServiceInterface);
        if (mServiceInterface != null) {
            try {
                mServiceInterface.updateShortcutBundle(id, bundle);
            } catch (RemoteException e) {
                GLog.d(TAG, "Error occurred while unpdating shortcut bundle");
            }
        }
    }
}
