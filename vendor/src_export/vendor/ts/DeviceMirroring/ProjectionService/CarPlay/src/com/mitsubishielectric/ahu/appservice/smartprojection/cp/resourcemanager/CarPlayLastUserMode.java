/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayLastUserMode.java
/// @brief    CarPlayLastUserMode.
/// @details  CarPlayLastUserMode.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager;

import android.content.Context;
import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.ScreenResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.AudioResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CarPlayStartInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.FileDescriptor;


/**
 * LastUserMode module of CarPlay.
 */

public class CarPlayLastUserMode {

    private static final String TAG = "CarPlayLastUserMode";

    static CarPlayLastUserMode sCarPlayLastUserMode = null;

    private CarPlayResourceManager mResouceManager = null;
    private CarPlayManager mManager = null;

    public static final int LAST_USER_MODE_STATE_IDLE     = -1;
    public static final int LAST_USER_MODE_STATE_DISABLED = 0;
    public static final int LAST_USER_MODE_STATE_ENABLED  = 1;

    private int mScreenLastUserModeState;
    private int mAudioLastUserModeState;
    private int mLastUserMode;

    private static final int SHIFT_FOUR = 4;
    private static final int SHIFT_HIGH_MASK = 0xF0;
    private static final int SHIFT_LOW_MASK = 0x0F;
    private static final int WR_FILE_BUF_SIZE = 10;
    private static final int SCREEN_MODE_FLAG = 0x10;
    private static final int AUDIO_MODE_FLAG = 0x01;

    private boolean mBeforeConnected = false;

    /**
     * CACDF-35419 incorretly set audio last user mode for first connect cp.
     * The first connect cp state need be recorded for audio process.
     * Record if first register device.
     */
    private boolean mIsFirstRegisterDev = false;

    /**
     * The context object.
     */
    private Context mContext;
    private SharedPreferences mSharedPreferences;

    /**
     * construct of the class.
     */
    public CarPlayLastUserMode(CarPlayResourceManager resourceManager, CarPlayManager manager) {

        mResouceManager = resourceManager;
        mManager = manager;
        sCarPlayLastUserMode = this;
    }

    /**
     * initialize SharedPreferences.
     */
    public void initLastMode(Context context) {
        mContext = context;
        mSharedPreferences = mContext.getSharedPreferences("cpLastUserMode", Context.MODE_PRIVATE);
        mLastUserMode = readLastUserMode();

        mScreenLastUserModeState = (mLastUserMode & SHIFT_HIGH_MASK) >> SHIFT_FOUR;

        if (mManager.checkCarPlayLastAudioMode()) {
            mAudioLastUserModeState = LAST_USER_MODE_STATE_ENABLED;
        } else {
            mAudioLastUserModeState = LAST_USER_MODE_STATE_DISABLED;
        }

        LogUtil.info(TAG, "CarPlayLastUserMode Construct"
            + " mScreenLastUserModeState = " + mScreenLastUserModeState
            + " mAudioLastUserModeState = " + mAudioLastUserModeState
            + " mLastUserMode = " + mLastUserMode);
    }

    /**
     * Obtain an instance of the CarPlayLastUserMode class.
     * This is the generic method to get an instance of the class. The first instance should be
     * retrieved using the getInstance method.
     */
    public static CarPlayLastUserMode getInstance() {
        if (sCarPlayLastUserMode == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayLastUserMode before constructor was called.");
        }
        return sCarPlayLastUserMode;
    }

    /**
     * Called when HU acc off.
     */
    public void systemAccOff() {
        // todo
    }

    /**
     * Called when HU acc on.
     */
    public void systemAccOn(int screenLastOn, int audioLastOn) {
        // todo
    }

    public void initLocalLastAudioSource(ResourceConst.AudioId audioId){

        if (audioId == ResourceConst.AudioId.PROJECTION_CARPLAY_MEDIA) {
            mAudioLastUserModeState = LAST_USER_MODE_STATE_ENABLED;
        } else {
            mAudioLastUserModeState = LAST_USER_MODE_STATE_DISABLED;
        }

        LogUtil.info(TAG, "initLocalLastAudioSource mAudioLastUserModeState = "
            + mAudioLastUserModeState);
    }

    /**
     * Called by AudioResourceManager and ScreenResourceManager when carplay start connecting.
     */
    public int getLastUserModeState(CpConst.CarPlayResource resourceType) {
        boolean isFirstDev = mManager.checkIsFirstConnCp();

        LogUtil.info(TAG, "getLastUserModeActive isFirstDev = " + isFirstDev);

        // CACDF-35419, for audio of first connect cp, only return enable.
        if (isFirstDev && (CpConst.CarPlayResource.CARPLAY_RESOURCE_AUDIO == resourceType)) {
            LogUtil.info(TAG, "for audio of first dev, only return enable");
            return LAST_USER_MODE_STATE_ENABLED;
        }

        if (isFirstDev) {
            // for first device, launch screen and audio.
            // if current is borrow state, launched after borrow stopped.
            setLastUserMode(resourceType);
            return LAST_USER_MODE_STATE_ENABLED;
        } else {
            // for known device, refer to last user mode.
            // the last user mode means main transfer,
            // if now is borrow, refer to previous main transfer.

            if (CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN == resourceType) {
                LogUtil.info(TAG, "getLastUserModeActive"
                    + " mScreenLastUserModeState = " + mScreenLastUserModeState);

                return mScreenLastUserModeState;
            } else {
                LogUtil.info(TAG, "getLastUserModeActive"
                    + " mAudioLastUserModeState = " + mAudioLastUserModeState);

                return mAudioLastUserModeState;
            }

        }

    }

    /**
     * Called by CarPlayWifiConnect when connecting triggerred by pressing icon.
     */
    public void setLastUserMode(CpConst.CarPlayResource resourceType) {
        LogUtil.info(TAG, "setLastUserMode"
            + " resourceType = " + resourceType);

        if (CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN == resourceType) {

            mScreenLastUserModeState = LAST_USER_MODE_STATE_ENABLED;

            mLastUserMode = mLastUserMode | SCREEN_MODE_FLAG;
            writeLastUserMode(mLastUserMode);
        } else {

            mAudioLastUserModeState = LAST_USER_MODE_STATE_ENABLED;
        }
    }

    /**
     * Called by AudioResourceManager and ScreenResourceManager when resource changed.
     */
    public void clearLastUserMode(CpConst.CarPlayResource resourceType) {
        LogUtil.info(TAG, "clearLastUserMode"
            + " resourceType = " + resourceType);

        if (CpConst.CarPlayResource.CARPLAY_RESOURCE_SCREEN == resourceType) {

            mScreenLastUserModeState = LAST_USER_MODE_STATE_DISABLED;

            mLastUserMode = mLastUserMode & SHIFT_LOW_MASK;
            writeLastUserMode(mLastUserMode);
        } else {

            mAudioLastUserModeState = LAST_USER_MODE_STATE_DISABLED;
        }
    }

    /**
     * CACDF-35419 incorretly set audio last user mode for first connect cp.
     * The first connect cp state need be recorded for audio process.
     * carplay connecting started.
     */
    public void carPlayConnectStarting(DeviceMirrorDevice dev) {
        mIsFirstRegisterDev = mManager.checkIsFirstConnectCp(dev);

        LogUtil.info(TAG, "carPlayConnectStarting mIsFirstRegisterDev = "
            + mIsFirstRegisterDev);
    }

    /**
     * CACDF-35419 incorretly set audio last user mode for first connect cp.
     * The first connect cp state need be recorded for audio process.
     * check if is first connect cp.
     */
    public boolean checkIsFirstConnCp() {
        LogUtil.info(TAG, "checkIsFirstConnCp mIsFirstRegisterDev = "
            + mIsFirstRegisterDev);

        return mIsFirstRegisterDev;
    }

    /**
     * Record known device when carplay connected.
     */
    public void carPlayConnected() {
        LogUtil.info(TAG, "carPlayConnected");

        mManager.saveConnCpValue();
    }


    /**
     * Record last user mode when carplay main screen displayed.
     */
    public void carPlayDisPlayed() {
        LogUtil.info(TAG, "carPlayDisPlayed");

        mLastUserMode = mLastUserMode
            | (LAST_USER_MODE_STATE_ENABLED << SHIFT_FOUR);

        mScreenLastUserModeState = LAST_USER_MODE_STATE_ENABLED;

        writeLastUserMode(mLastUserMode);
    }


    /**
     * Record last user mode when carplay main audio play.
     */
    public void carPlayMainAudioPlayed() {
        LogUtil.info(TAG, "carPlayMainAudioPlayed");
        mAudioLastUserModeState = LAST_USER_MODE_STATE_ENABLED;
    }

    /**
     * Record last user mode when carplay disconnected.
     */
    public void carPlayDisconnected() {
        LogUtil.info(TAG, "carPlayDisconnected mLastUserMode " + mLastUserMode);

        mIsFirstRegisterDev = false;

        writeLastUserMode(mLastUserMode);
    }

    /**
     * Write last user mode state to file.
     */
    public void writeLastUserMode(int mode) {
        LogUtil.info(TAG, "writeLastUserMode mode = " + mode);
        SharedPreferences.Editor edit = mSharedPreferences.edit();
        edit.putInt("mode", mode);
        edit.apply();
    }

    /**
     * Read last user mode state to file.
     */
    public int readLastUserMode() {
        int mode = 0;
        if (mSharedPreferences != null) {
            mode = mSharedPreferences.getInt("mode", 0);
            LogUtil.info(TAG, "readLastUserMode lastUserMode = " + mode);
        }
        return mode;
    }

}

