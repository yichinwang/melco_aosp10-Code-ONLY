/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayNaviVrManager.java
/// @brief    CarPlayNaviVrManager.
/// @details  CarPlayNaviVrManager.
/// @version 1.0
/// @author  liliangpeng
/// @date    2020-09-24
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-09-24               Liliangpeng     Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;

import android.content.Context;

import java.util.Timer;
import java.util.TimerTask;

import com.mitsubishielectric.ahu.android.carplay.CarPlay;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CpStackConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

public class CarPlayNaviVrManager {

    private static final String TAG = "CarPlayNaviVrManager";
    private static CarPlayNaviVrManager mCarPlayNaviVrManager;
    private AudioResourceManager mAudioResourceManager = null;
    private Context mContext = null;


    private boolean mIsNativeVrStarted = false;
    private ResourceConst.AudioId mStartedAudioId = ResourceConst.AudioId.NO_APP;

    private boolean mIsVrTimerFlag = false;
    private Timer mVrWaitEndTimer = new Timer();
    private TimerTask mVrWaitEndTask;
    private static final int VR_START_WAIT_TIME = 500;

    /**
     * Construct of the class.
     */
    public CarPlayNaviVrManager(AudioResourceManager audiomanager) {
        mAudioResourceManager = audiomanager;
        mCarPlayNaviVrManager = this;
    }

    /**
     * Using to start init navi vr.
     */
    public void initNaviVr(Context context) {
        mContext = context;
    }

    /**
     *  Obtain an instance of the CarPlayNaviVrManager class.
     *  This is the generic method to get an instance of the class. The first instance should be
     *  retrieved using the getInstanceWithContext method.
     */
    public static CarPlayNaviVrManager getInstance() {
        if (mCarPlayNaviVrManager == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a handler before constructor was called.");
        }
        return mCarPlayNaviVrManager;
    }

    /**
     * notify native vr status.
     */
    public void notifyNativeVrStatus(boolean nativeVrStatus, ResourceConst.AudioId causeAudioId) {
        LogUtil.info(TAG, "notifyNativeVrStatus nativeVrStatus " + nativeVrStatus);
        mIsNativeVrStarted = nativeVrStatus;
        if (mIsNativeVrStarted) {
            mStartedAudioId = causeAudioId;
        } else {
            mStartedAudioId = ResourceConst.AudioId.NO_APP;
        }
    }

    /**
     * when hw key pickup status by vcpu.
     * short press : send SIRI_PREWARM-->SIRI_BTNUP   launch navi vr
     * long press: send SIRI_PREWARM-->SIRI_BTNDOWN-->SIRI_BTNUP launch siri
     * send SIRI_BITDOWN --> SIRI_BITUP also launch siri
     */
    public void onPickUpHwKeyChanged(boolean pressed) {
        boolean isSiriStarted = mAudioResourceManager.getAudioFocusManager()
                .getCpAppStateManager().isVrState();
        boolean isPhoneCallActive = mAudioResourceManager
                .getAudioFocusManager().getCpAppStateManager().getPhoneCallActive();
        LogUtil.info(TAG, "callActive  " + isPhoneCallActive
                + " isSiriStarted " + isSiriStarted + " mIsNativeVrStarted " + mIsNativeVrStarted);

        // ignore short press and long press during native vr.
        // because short press launch siri will interrupt the native vr.
        if (mIsNativeVrStarted) {
            return;
        }

        // press can terminate the siri during phone call or siri
        if (isPhoneCallActive || isSiriStarted) {
            if (pressed == true) {
                CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNDOWN);
            } else {
                CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNUP);
            }
            return;
        }

        if (pressed == true) {
            stopVrStartTimer();
            startVrStartTimer();
            CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_PREWARM);
        } else {
            stopVrStartTimer();
            CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNUP);
        }
    }

    /**
     * when hw key voice recognition status by vcpu.
     * short press : send SIRI_PREWARM-->SIRI_BTNUP   launch navi vr
     * long press: send SIRI_PREWARM-->SIRI_BTNDOWN-->SIRI_BTNUP launch siri
     * send SIRI_BITDOWN --> SIRI_BITUP also launch siri
     */
    public void onVrHwKeyChanged(boolean pressed) {
        boolean isSiriStarted = mAudioResourceManager.getAudioFocusManager()
            .getCpAppStateManager().isVrState();
        boolean isPhoneCallActive = mAudioResourceManager
            .getAudioFocusManager().getCpAppStateManager().getPhoneCallActive();

        LogUtil.info(TAG, "callActive  " + isPhoneCallActive
            + " isSiriStarted " + isSiriStarted + " mIsNativeVrStarted " + mIsNativeVrStarted);

        // ignore short press and long press during native vr.
        // because short press launch siri will interrupt the native vr.
        if (mIsNativeVrStarted) {
            return;
        }

        // press can terminate the siri during phone call or siri
        if (isPhoneCallActive || isSiriStarted) {
            if (pressed == true) {
                CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNDOWN);
            } else {
                CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNUP);
            }
            return;
        }

        if (pressed == true) {
            stopVrStartTimer();
            startVrStartTimer();
            CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_PREWARM);
        } else {
            stopVrStartTimer();
            CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNUP);
        }
    }

    private void startVrStartTimer() {
        LogUtil.info(TAG, "startVrStartTimer");
        onVrWaitHandler();
        mIsVrTimerFlag = true;
        mVrWaitEndTimer.schedule(mVrWaitEndTask, VR_START_WAIT_TIME);
    }

    private void stopVrStartTimer() {
        LogUtil.info(TAG, "stopVrStartTimer");

        if (mVrWaitEndTask != null && mIsVrTimerFlag == true) {
            mVrWaitEndTask.cancel();
        }
        mIsVrTimerFlag = false;
    }

    private void onVrWaitHandler() {
        mVrWaitEndTask = new TimerTask() {
            @Override
            public void run() {
                LogUtil.info(TAG, "onVrWaitHandler");
                stopVrStartTimer();
                CarPlayStack.getInstance().siriLaunch(CarPlay.SIRI_BTNDOWN);
            }
        };
    }

    /**
     * notify carplay phone alert state.
     */
    public void notifyCpPhoneStatus(boolean phoneStatus) {
        if (checkIsHasNativeVr()) {
            LogUtil.info(TAG, "notifyCpPhoneStatus phoneStatus:" + phoneStatus);
            String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
            LogUtil.info(TAG, "vehicleMode" + vehicleMode);
            if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DJ)
                    || vehicleMode.equals(VehicleConst.D2)
                    || vehicleMode.equals(VehicleConst.DD)
                    || vehicleMode.equals(VehicleConst.DP)
                    || vehicleMode.equals(VehicleConst.DF)
                    || vehicleMode.equals(VehicleConst.DT))) {
                int isUniqueCoreSteeringWheel
                        = VehicleDataProvider.getInstance(mContext)
                        .getUniqueCoreSteeringWheelStatus();
                if (phoneStatus == true) {
                    if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                        mAudioResourceManager.subscribePhoneAnswerKey();
                    }
                } else {
                    if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                        mAudioResourceManager.unsubscribePhoneAnswerKey();
                    }
                }
                return;
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.DT25)) {
                if (phoneStatus) {
                    mAudioResourceManager.subscribePhoneAnswerKey();
                } else {
                    mAudioResourceManager.unsubscribePhoneAnswerKey();
                }
                return;
            }
            if (phoneStatus == true) {
                mAudioResourceManager.subscribeCarPlayVrKey();
            } else {
                mAudioResourceManager.unsubscribeCarPlayVrKey();
            }
        }
    }

    /**
     * notify carplay siri state.
     */
    public void notifyCpSiriStatus(boolean siriStatus) {
        if (checkIsHasNativeVr()) {
            LogUtil.info(TAG, "notifyCpSiriStatus siriStatus:" + siriStatus);
            String vehicleMode = VehicleDataProvider.getInstance(mContext).getVehicleMode();
            LogUtil.info(TAG, "vehicleMode" + vehicleMode);
            if ((vehicleMode != null) && (vehicleMode.equals(VehicleConst.DJ)
                    || vehicleMode.equals(VehicleConst.D2)
                    || vehicleMode.equals(VehicleConst.DD)
                    || vehicleMode.equals(VehicleConst.DP)
                    || vehicleMode.equals(VehicleConst.DF)
                    || vehicleMode.equals(VehicleConst.DT)
                    || vehicleMode.equals(VehicleConst.RU))) {
                int isUniqueCoreSteeringWheel
                        = VehicleDataProvider.getInstance(mContext)
                        .getUniqueCoreSteeringWheelStatus();
                if (siriStatus == true) {
                    if (vehicleMode.equals(VehicleConst.RU)) {
                        mAudioResourceManager.subscribeVoiceKey();
                    } else if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                        mAudioResourceManager.subscribeVoiceKey();
                    } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                        mAudioResourceManager.subscribePhoneAnswerKey();
                    }
                } else {
                    if (vehicleMode.equals(VehicleConst.RU)) {
                        mAudioResourceManager.unsubscribeVoiceKey();
                    } else if (isUniqueCoreSteeringWheel == VehicleConst.ABSENT) {
                        mAudioResourceManager.unsubscribeVoiceKey();
                    } else if (isUniqueCoreSteeringWheel == VehicleConst.PRESENT) {
                        mAudioResourceManager.unsubscribePhoneAnswerKey();
                    }
                }
                return;
            } else if ((vehicleMode != null) && vehicleMode.equals(VehicleConst.DT25)) {
                if (siriStatus) {
                    mAudioResourceManager.subscribePhoneAnswerKey();
                } else {
                    mAudioResourceManager.unsubscribePhoneAnswerKey();
                }
                return;
            }
            if (siriStatus == true) {
                mAudioResourceManager.subscribeCarPlayVrKey();
            } else {
                mAudioResourceManager.unsubscribeCarPlayVrKey();
            }
        }
    }

    /**
     * check support native vr or not.
     */
    public boolean checkIsHasNativeVr() {
        boolean isHasNativeVr = isHasNativeNaviVr();
        LogUtil.info(TAG, "checkIsHasNativeVr isHasNativeVr: " + isHasNativeVr);
        return isHasNativeVr;
    }

    /**
     * check native vr started or not.
     */
    public boolean getNativeVrStatus() {
        LogUtil.info(TAG, "getNativeVrStatus mIsNativeVrStarted: " + mIsNativeVrStarted);
        return mIsNativeVrStarted;
    }


    /**
     * check native vr TomTom started or not.
     */
    public boolean getTomTomStatus() {
        LogUtil.info(TAG, "getTomTomStatus mIsNativeVrStarted: " + mIsNativeVrStarted);
        return mIsNativeVrStarted && (mStartedAudioId == ResourceConst.AudioId.NATIVE_TOMTOM_VR);
    }

    /**
     * Is Has Native Navi vr.
     */
    private boolean isHasNativeNaviVr() {
        // CACDF-90831 for whether the device supports native navi vr, we only judge
        // the value of "PROXI:NAVI_Presence"
        boolean isHasNativeVr = false;
        VehicleDataProvider vehicleDataProvider = VehicleDataProvider.getInstance(mContext);
        if (vehicleDataProvider != null) {
            // CACDF-76152 add check for the presence of VR,
            // if PROXI:NAVI_Presence is "1=Present", then the native VR is effective.
            isHasNativeVr = vehicleDataProvider.isNativeVrPresent();
            LogUtil.info(TAG, "isHasNativeNaviVr isHasNativeNaviPresent:" + isHasNativeVr);
        }
        return isHasNativeVr;
    }
}
