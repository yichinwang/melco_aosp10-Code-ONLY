/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.utils;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.navigationbar.apps.adapter.NavBarItemsAdapter;
import com.android.systemui.service.navigationbar.apps.model.NavBarItem;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;

import java.util.ArrayList;
import java.util.List;

import static com.android.systemui.service.navigationbar.apps.adapter.NavBarItemsAdapter.NOT_ANTI_THIEF_LIST;

/**
 * Created by Stepan Tarasenko (stepan.tarasenko@globallogic.com)
 */
public class LockOtaApplications {

    public static final String TAG = LockOtaApplications.class.getSimpleName();

    private Context mContext;
    private List<NavBarItem> mApps;
    private NavBarItemsAdapter mNavBarItemsAdapter;

    private Handler mHandler = new Handler(Looper.getMainLooper());

    private EISState mCurrentState = EISState.Default;

    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private IInfotainmentStateManagerService mIsmService;
    private final ISStateChangeListener mSStateModeListener = new ISStateChangeListener.Stub() {
        public void onISStateChange(EISState state) {
            mHandler.post(()-> processEIState(state));
        }
    };

    public LockOtaApplications(Context context, NavBarItemsAdapter adapter) {
        mContext = context;
        mNavBarItemsAdapter = adapter;
        subscribeISM();
    }

    public void setData(List<NavBarItem> apps){
        mApps = apps;
        resetNavBarItemsToCurrentState();
    }

    private void processEIState(EISState state) {
        GLog.d(TAG, "mSStateModeListener = " + state);
        if (mCurrentState == state) {
            return;
        }
        if (state == EISState.OtaLock) {
            updateNavBarItems(true);
        } else if (mCurrentState == EISState.OtaLock){
            updateNavBarItems(false);
        }
        mCurrentState = state;
    }

    private void updateNavBarItems(boolean isDisabledByOta) {
        List<NavBarItem> mApps = new ArrayList<>(mNavBarItemsAdapter.getData());
        for (int i = 0; i < mApps.size(); i++) {
            if (!NOT_ANTI_THIEF_LIST.contains(mApps.get(i).getId())) {
                mApps.get(i).setIsDisabledByOta(isDisabledByOta);
            }
        }
        mNavBarItemsAdapter.setData(mApps);
        mNavBarItemsAdapter.notifyDataSetChanged();
    }

    private void resetNavBarItemsToCurrentState() {
        if (mCurrentState == EISState.OtaLock) {
            updateNavBarItems(true);
        } else {
            updateNavBarItems(false);
        }
    }

    private void subscribeISM() {
        mServiceStateChangedCallback = binder -> {
            GLog.d(TAG, "subscribeISMService(): binder = " + binder);
            if (binder != null) {
                mIsmService = IInfotainmentStateManagerService.Stub.asInterface(binder);
                try {
                    processEIState(mIsmService.getSMState());
                } catch (RemoteException e) {
                    GLog.d(TAG, "Remote exception while getting SMS state");
                }
                subscribeInternalListenerToIms();
            }
        };
        mPlatformServicesManager =
                SysUiServiceProvider.getComponent(mContext, PlatformServicesManager.class);
        if (mPlatformServicesManager != null) {
            mPlatformServicesManager.subscribeISMService(mServiceStateChangedCallback);
        }
    }

    private void subscribeInternalListenerToIms() {
        GLog.d(TAG, "subscribeInternalListenerToIms");
        try {
            mIsmService.subscribeSMState(mSStateModeListener);
        } catch (RemoteException | SecurityException e) {
            GLog.w(TAG, "Unable to subscribe mSStateModeListener");
        }
    }

    public void onDestroy() {
        try {
            if (mIsmService != null){
                mIsmService.unsubscribeSMState(mSStateModeListener);
            }
            if (mPlatformServicesManager != null){
                mPlatformServicesManager.unsubscribe(mServiceStateChangedCallback);
            }
        } catch (RemoteException e) {
            GLog.d(TAG, "unsubscribeISM failed");
        }
    }
}
