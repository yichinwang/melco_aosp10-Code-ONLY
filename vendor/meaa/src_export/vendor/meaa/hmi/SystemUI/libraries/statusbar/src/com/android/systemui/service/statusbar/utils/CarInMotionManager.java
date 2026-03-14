/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.RemoteException;

import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.service.statusbar.view.utils.AudioManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.ddpopup.DDPopupServiceManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.JudgementTypeUtil;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class CarInMotionManager {

    private static final String TAG = CarInMotionManager.class.getSimpleName();
    private static EJudgmentType JUDGMENT_TYPE;
    private boolean mIsCarInMotion;

    private final JudgmentListener mCarInMotionStateChangeListener = new JudgmentListener(this);
    private DdControlServiceManager mDdControlServiceManager;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mDDCallback;

    private List<CarInMotionListener> mCarInMotionListeners = new ArrayList<>();
    private DDPopupServiceManager mDDPopupServiceManager;
    private boolean mDelayedShowPopup;
    private boolean mIsDestroyed;
    private final DDPopupServiceManager.OnDDPopupServiceReadyListener onDDPopupServiceListener =
            () -> {
                if (mDelayedShowPopup) {
                    mDelayedShowPopup = false;
                    try {
                        mDDPopupServiceManager.showDDPopup(CarInMotionManager.class.getName());
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Could not show dd popup, RemoteException");
                    }
                }
            };

    private static class LazyHolder {
        @SuppressLint("StaticFieldLeak")
        static final CarInMotionManager INSTANCE = new CarInMotionManager();
    }

    public static CarInMotionManager getInstance() {
        return CarInMotionManager.LazyHolder.INSTANCE;
    }

    private CarInMotionManager() {
        destroy();
        mIsDestroyed = false;
    }

    public void init(Context context) {
        mPlatformServicesManager = SysUiServiceProvider.getComponent(context,
                PlatformServicesManager.class);

        subscribeCarInMotionStateListener(mPlatformServicesManager);
        mDDPopupServiceManager = DDPopupServiceManager.getInstance();
        mDDPopupServiceManager.init(context);
    }

    private void subscribeCarInMotionStateListener(PlatformServicesManager platformServicesManager) {
        JUDGMENT_TYPE = JudgementTypeUtil.chooseJudgmentType();

        platformServicesManager.subscribeDriverDistractionControlService(mDDCallback = binder -> {
            GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager");
            if (mIsDestroyed) {
                GLog.d(TAG, "CarInMotionManager has been destroyed");
                return;
            }
            if (binder != null) {
                DdControlServiceManager.setBinder(binder);
                try {
                    mDdControlServiceManager = DdControlServiceManager.getInstance();
                    mDdControlServiceManager.subscribe(JUDGMENT_TYPE, mCarInMotionStateChangeListener);
                    GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager: success");
                } catch (RemoteException e) {
                    GLog.d(TAG, "Failed to subscribe to DdControlServiceManager");
                }
            }
        });
    }

    private void unsubscribeCarInMotionStateListener() {
        if (mDdControlServiceManager == null || mCarInMotionStateChangeListener == null) {
            return;
        }

        try {
            mDdControlServiceManager.unsubscribe(JUDGMENT_TYPE, mCarInMotionStateChangeListener);
            GLog.d(TAG, "Unsubscribe from DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(TAG, "Failed to unsubscribe from DdControlServiceManager");
        }
    }

    public void addCarInMotionListener(CarInMotionListener carInMotionListener) {
        mCarInMotionListeners.add(carInMotionListener);
    }

    public boolean removeCarInMotionListener(CarInMotionListener carInMotionListener) {
        return mCarInMotionListeners.remove(carInMotionListener);
    }

    private static class JudgmentListener extends IJudgmentListener.Stub {
        private WeakReference<CarInMotionManager> mRef;

        private JudgmentListener(CarInMotionManager presenter) {
            mRef = new WeakReference<>(presenter);
        }

        @Override
        public void onStateChanged(EJudgmentType eJudgmentType, ERestrictionState eRestrictionState) {
            final CarInMotionManager presenter = mRef.get();
            if (presenter == null) {
                GLog.d(TAG, "onStateChanged presenter == null");
                return;
            }
            presenter.setState(eRestrictionState == ERestrictionState.RESTRICTED);
        }
    }

    private void setState(boolean isCarInMotion) {
        if (mIsCarInMotion != isCarInMotion) {
            mIsCarInMotion = isCarInMotion;
            for (CarInMotionListener carInMotionListener: mCarInMotionListeners) {
                carInMotionListener.onStateChange(mIsCarInMotion);
            }
        }
    }

    public void destroy() {
        mIsDestroyed = true;
        mCarInMotionListeners.clear();
        unsubscribeCarInMotionStateListener();
        if (mPlatformServicesManager != null && mDDCallback != null) {
            mPlatformServicesManager.unsubscribe(mDDCallback);
            mPlatformServicesManager = null;
        }
        if (mDDPopupServiceManager != null) {
            mDDPopupServiceManager.removeDDPopupServiceReadyListener(onDDPopupServiceListener);
            mDDPopupServiceManager = null;
        }
    }

    public void showDriverDistractionPopup(Context context) {
        GLog.d(TAG, "showPopupCarInMotion() called");
        try {
            int result = mDDPopupServiceManager.showDDPopup(CarInMotionManager.class.getName());
            if (result == DDPopupServiceManager.SERVICE_NOT_READY) {
                mDelayedShowPopup = true;
                mDDPopupServiceManager.init(context);
                mDDPopupServiceManager.addDDPopupServiceReadyListener(onDDPopupServiceListener);
            } else if (result >= 0) {
                AudioManager.getInstance().playRejectionToneForced();
            }
        } catch (RemoteException w) {
            GLog.w(TAG, "Unable to showDriverDistractionPopup");
        }
    }

    public boolean isCarInMotion() {
        return mIsCarInMotion;
    }

    public interface CarInMotionListener {
        void onStateChange(boolean isInMotion);
    }
}
