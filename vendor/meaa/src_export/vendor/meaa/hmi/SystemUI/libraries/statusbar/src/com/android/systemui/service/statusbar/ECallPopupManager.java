/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import androidx.annotation.NonNull;

import com.android.systemui.SysUiServiceProvider;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallErrorStatusListener;


/**
 * Created by Vladyslav Naminas <vladyslav.naminas@globallogic.com> on 01/02/21.
 */

public final class ECallPopupManager {
    private static final String TAG = ECallPopupManager.class.getSimpleName();

    private static ECallPopupManager sInstance;
    private static ECallPopupManagerListener mECallPopupManagerListener;

    private Context mContext;
    private IInfotainmentStateManagerService mIsmService;
    private PlatformServicesManager mPlatformServicesManager;

    public static ECallPopupManager getInstance() {
        if (sInstance == null) {
            sInstance = new ECallPopupManager();
        }
        return sInstance;
    }

    public void init(@NonNull Context context) {
        mContext = context;
        initPlatformServicesManager();
    }

    private void initPlatformServicesManager() {
        GLog.i(TAG, "initPlatformServicesManager()");
        mPlatformServicesManager = SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class);
        GLog.i(TAG, "subscribeISMService()");
        mPlatformServicesManager.subscribeISMService(mStateChangedCallback);
    }

    public void onDestroy() {
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.unsubscribe(mStateChangedCallback);
        }
        mPlatformServicesManager = null;
        mIsmService = null;
        mECallPopupManagerListener = null;
    }

    private final PlatformServicesManager.ServiceStateChangedCallback mStateChangedCallback =
            new PlatformServicesManager.ServiceStateChangedCallback() {
                @Override
                public void onServiceStateChanged(IBinder binder) {
                    if (binder != null) {
                        mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                        GLog.d(TAG, "ISM Service connected");
                        try {
                            mIsmService.subscribeECallErrorStatus(mIECallErrorStatusListener);
                        } catch (RemoteException e) {
                            GLog.w(TAG, "Request to ISM failed");
                        }
                    } else {
                        mIsmService = null;
                        GLog.d(TAG, "ISM Service disconnected");
                    }
                }
            };

    private static IECallErrorStatusListener mIECallErrorStatusListener = new IECallErrorStatusListener.Stub() {
        @Override
        public void onECallErrorStatusChanged(EECallErrorStatus eeCallErrorStatus) throws RemoteException {
            GLog.d(TAG, "ECall Error Status = " + eeCallErrorStatus.name());
            if (mECallPopupManagerListener != null) {
                if (eeCallErrorStatus == EECallErrorStatus.ON) {
                    GLog.d(TAG, "Call ECall Error onPopupShowed()");
                    mECallPopupManagerListener.onPopupShowed();
                } else {
                    GLog.d(TAG, "Call ECall Error onPopupClosed()");
                    mECallPopupManagerListener.onPopupClosed();
                }
            }
        }
    };

    public void setECallPopupManagerListener(ECallPopupManager.ECallPopupManagerListener eCallPopupManagerListener) {
        mECallPopupManagerListener = eCallPopupManagerListener;
    }

    interface ECallPopupManagerListener {
        void onPopupShowed();

        void onPopupClosed();
    }
}
