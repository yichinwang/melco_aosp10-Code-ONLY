/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.common.ddpopup;

import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.ddpopup.IDDPopupService;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Taras Butkevych (taras.butkevych@globallogic.com)
 */

public class DDPopupServiceManager {
    private static final String TAG = DDPopupServiceManager.class.getSimpleName();
    private static final String HMI_SERVICE_PACKAGE
            = "com.mitsubishielectric.ahu.hmi";
    private static final String DD_SERVICE_CLASS_NAME
            = "com.mitsubishielectric.ahu.hmi.ddpopup.DDPopupService";
    public static final int INVALID_RECEIPT = -1;
    public static final int SERVICE_NOT_READY = -2;
    private final Set<WeakReference<OnDDPopupServiceReadyListener>> mDDPopupServiceListeners =
            Collections.synchronizedSet(new HashSet<>());
    private AtomicBoolean mIsDDPopupServiceReady = new AtomicBoolean(false);
    private IDDPopupService mIDDIddPopupService;
    private Context mContext;
    private ServiceConnection mAppStsManagerConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder service) {
            GLog.d(TAG, "Service has successfully connected ");
            mIDDIddPopupService = IDDPopupService.Stub.asInterface(service);
            mIsDDPopupServiceReady.set(true);
            mDDPopupServiceListeners.forEach(onReadyListener -> {
                        if (onReadyListener.get() != null) {
                            onReadyListener.get().onReady();
                        }
                    }
            );
        }

        public void onServiceDisconnected(ComponentName className) {
            GLog.d(TAG, "Service has unexpectedly disconnected");
            mIsDDPopupServiceReady.set(false);
            mIDDIddPopupService = null;
        }

        @Override
        public void onBindingDied(ComponentName name) {
            GLog.d(TAG, "Service binding died.");
            mIsDDPopupServiceReady.set(false);
            subscribeDDPopupService();
        }
    };

    private DDPopupServiceManager() {
    }

    public static DDPopupServiceManager getInstance() {
        return DDPopupServiceManager.InstanceHolder.sInstance;
    }

    public void init(Context context) {
        if (mIsDDPopupServiceReady.get()) {
            return;
        }
        mContext = context;
        subscribeDDPopupService();
    }

    public void addDDPopupServiceReadyListener(DDPopupServiceManager.OnDDPopupServiceReadyListener listener) {
        mDDPopupServiceListeners.add(new WeakReference(listener));
        if (mIsDDPopupServiceReady.get()) {
            listener.onReady();
        }
    }

    public void removeDDPopupServiceReadyListener(OnDDPopupServiceReadyListener listener) {
        GLog.d(TAG, "removeDDPopupServiceReadyListener: listener = " + listener);
        if (listener == null) return;
        for (Iterator<WeakReference<OnDDPopupServiceReadyListener>> iterator
             = mDDPopupServiceListeners.iterator(); iterator.hasNext(); ) {
            WeakReference<OnDDPopupServiceReadyListener> weakRef = iterator.next();
            if (weakRef.get() == null) {
                iterator.remove();
                continue;
            }
            if (weakRef.get() == listener) {
                iterator.remove();
            }
        }
    }

    public int showDDPopup(String source) throws RemoteException {
        if (mIDDIddPopupService != null) {
            return mIDDIddPopupService.showDDPopup(source);
        } else {
            return SERVICE_NOT_READY;
        }
    }

    private void subscribeDDPopupService() {
        GLog.d(TAG, "Subscribing DDPopupService. mContext: " + mContext);
        if (mContext != null) {
            Intent bindIntent = new Intent();
            bindIntent.setClassName(HMI_SERVICE_PACKAGE, DD_SERVICE_CLASS_NAME);
            boolean serviceStatus = mContext.bindService(bindIntent, mAppStsManagerConnection,
                    Context.BIND_AUTO_CREATE);
            if (!serviceStatus) {
                GLog.d(TAG, "subscribeDDPopupService service status: " + serviceStatus);
            }
        }
    }

    private static class InstanceHolder {
        @SuppressLint("StaticFieldLeak")
        static final DDPopupServiceManager sInstance = new DDPopupServiceManager();
    }

    public interface OnDDPopupServiceReadyListener {
        void onReady();
    }
}
