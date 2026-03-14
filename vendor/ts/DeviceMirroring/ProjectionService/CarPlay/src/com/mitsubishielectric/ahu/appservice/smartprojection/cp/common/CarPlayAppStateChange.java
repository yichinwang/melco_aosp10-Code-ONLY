/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayAppStateChange.java
/// @brief    CarPlayAppStateChange.
/// @details  CarPlayAppStateChange.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.common;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.resourcemanager.CarPlayResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect.CarPlayConnect;


/**
 * AppStateChange module of CarPlay.
 */

public class CarPlayAppStateChange {

    private static final String TAG = "CarPlayAppStateChange";

    private static final int BT_PROFILE_MASK_HFP  = 0x01;
    private static final int BT_PROFILE_MASK_A2DP = 0x08;


    private static final int BT_PROFILE_PROCESS_IDLE      = 0;
    private static final int BT_PROFILE_PROCESS_STARTING  = 1;
    private static final int BT_PROFILE_PROCESS_STARTED   = 2;
    private static final int BT_PROFILE_PROCESS_COMPLETED = 3;


    private boolean mBackCamereActive;
    private boolean mTurnByturnActive;
    private boolean mSpeechMode;
    private boolean mBtPhoneActive;

    private boolean mBtAudioActive;

    private DeviceMirrorConst.DeviceMirrorType mConnectType
        = DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_NULL;

    private static CarPlayAppStateChange sCarPlayAppStateChange = null;

    private CarPlayResourceManager mResourceManager;
    private CarPlayManager mManager;


    // This bt addr is gained from bt audio module.
    // Meaning device's bt addr of current btAudio.
    private String mBtAudioAddr = null;

    // This bt addr is gained from bt phone module.
    // Meaning device's bt addr of current btPhone.
    private String mBtPhoneAddr = null;

    // This bt addr is gained from connecting cmd.
    // Meaning iPhone's bt addr of connecting.
    // The addr is null for wired carplay which bt is never paired.
    private String mBtCarPlayAddr = null;

    // This bt addr is gained through DEVICE_TRANSPORTIDENTIFIER.
    // Meaning iphone bt addr.(In some case, the event not gained).
    private String mIphoneBtAddr = null;

    private boolean mNeedReleasePhoneFocus = false;

    /**
     *  Construct of the class.
     */
    public CarPlayAppStateChange(CarPlayManager manager,
        CarPlayResourceManager resourceManager) {
        sCarPlayAppStateChange = this;

        mManager = manager;
        mResourceManager = resourceManager;
    }

    /**
     *  Obtain an instance of the CarPlayAppStateChange class.
     */
    public static CarPlayAppStateChange getInstance() {
        if (sCarPlayAppStateChange == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayAppStateChange before construct was called.");
        }
        return sCarPlayAppStateChange;
    }

    public String getDeviceBtAddress() {
        return mIphoneBtAddr;
    }

    /**
     * This method is only used by Aap.
     * Bt Phone status change.
     *
     * @param status Bt phone status.
     */
    public void onPhoneStatusChange(String address,
                BluetoothConst.BtPhoneStatus status) {
        LogUtil.info(TAG, "onPhoneStatusChange" + " status= " + status);

        if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
            mBtPhoneActive = true;
            mBtPhoneAddr = address;
        } else if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
            LogUtil.info(TAG, "mNeedReleasePhoneFocus = " + mNeedReleasePhoneFocus);
            mBtPhoneActive = false;
            mBtPhoneAddr = null;

            if (mNeedReleasePhoneFocus) {
                mNeedReleasePhoneFocus = false;
                CarPlayStack.getInstance().nativeBtPhoneStopped();
            }
        }
    }

    /**
     * This method is only used by Aap.
     * Bt Phone status change.
     *
     * @param isStarting if connecting starting.
     */
    public void clearLocalFlag(boolean isStarting) {
        LogUtil.info(TAG, "clearLocalFlag isStarting = " + isStarting);
        if (isStarting) {
            mNeedReleasePhoneFocus = false;
        } else {
            mBtPhoneActive = false;
            mBtPhoneAddr = null;
        }
    }

    /**
     * This method is used to notify Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    public void onProfileChange(String address,
                                String profile, BluetoothConst.ProfileStatus status) {
        LogUtil.info(TAG, "onProfileChange" + " address = " + address);
        LogUtil.info(TAG, " profile = " + profile + " status= " + status
            + " mBtAudioAddr = " + mBtAudioAddr);

        if ((address != null) && (profile == BluetoothConst.BT_A2DP_PROFILE_STR)) {
            if (status == BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED) {
                mBtAudioAddr = address;
            } else if (status == BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED) {
                if (address.equals(mBtAudioAddr)) {
                    mBtAudioAddr = null;
                }
            }
        }

        // CACDF-28620.
        // if hfp connected after wired cp connected, DMM will disconnect it.
        if ((profile == BluetoothConst.BT_HFP_PROFILE_STR)
            && (status == BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED)) {
            if (mManager.isUsbConnected()) {
                if ((address != null) && (mIphoneBtAddr != null)
                    && address.toUpperCase().equals(mIphoneBtAddr.toUpperCase())) {
                    mManager.disconnectHfpProfiles(address);
                }
            }
        }
    }

    /**
     *  Called by Common Resource Manager.
     */
    public void appStateChangedTo(ResourceConst.AppType appType,
                ResourceConst.AppState appState, int appValue) {
        LogUtil.info(TAG, "appStateChangedTo"
            + " appType = " + appType
            + " appState = " + appState
            + " appValue= " + appValue);

        if (appType == ResourceConst.AppType.REAR_CAMERA) {
            if (appState == ResourceConst.AppState.APP_ON) {
                mBackCamereActive = true;
                // mManager.hide(null);
            } else {
                mBackCamereActive = false;
            }
            mResourceManager.backCameraStatusChangedTo(appState);
        }

        if (appType == ResourceConst.AppType.NATIVE_BTA) {
            if (appState == ResourceConst.AppState.APP_ON) {
                mBtAudioActive = true;
            } else {
                mBtAudioActive = false;
            }
        }
    }

    /**
     * Bluetooth mac addr of iPhone updated during CarPlay connecting.
     * Through DEVICE_TRANSPORTIDENTIFIER event.
     */
    public void iphoneBtAddrUpdated(String btAddr) {
        LogUtil.info(TAG, "iphoneBtAddrUpdated" + " btAddr = " + btAddr
            + " currentType = " + mConnectType);

        // only process the event for wired carplay.
        if (mConnectType != DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE) {
            return;
        }

        mIphoneBtAddr = btAddr;

        if ((mBtAudioAddr != null)
            && (mIphoneBtAddr != null)
            && mBtAudioAddr.toUpperCase().equals(mIphoneBtAddr.toUpperCase())
            && mBtAudioActive) {
            LogUtil.info(TAG, "iphoneBtAddrUpdated wired the device bta is actived");
            // CACAQ=9254
            // if bta is actived.
            // disconnect other hfp profiles except self.
            mManager.disconnectHfpProfilesExceptSelf(mIphoneBtAddr.toUpperCase());
            return;
        }

        if ((mBtPhoneAddr != null)
            && (mIphoneBtAddr != null)
            && mBtPhoneAddr.toUpperCase().equals(mIphoneBtAddr.toUpperCase())
            && mBtPhoneActive) {
            LogUtil.info(TAG, "getBtPhoneActive wired the device bt phone actived");

            return;
        }

        LogUtil.info(TAG, "iphoneBtAddrUpdated wired the device nothing profiles connected");
        mManager.disconnectAllHfpProfiles();
    }

    /**
     *  This cmd is from connecting cmd.
     */
    public void btCarPlayAddrUpdated(DeviceMirrorConst.DeviceMirrorType connectType,
        String btAddr) {
        LogUtil.info(TAG, "btCarPlayAddrUpdated connectType = " + connectType
            + " btAddr = " + btAddr);

        mConnectType = connectType;

        mBtCarPlayAddr = btAddr;
    }

    /**
     *  check if the device's bta active before CarPlay connecting.
     */
    public boolean getBtAudioActive() {
        if (mConnectType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE) {
            LogUtil.info(TAG, "getBtAudioActive wired mBtAudioActive = " + mBtAudioActive
                + " mBtAudioAddr = " + mBtAudioAddr
                + " mBtCarPlayAddr = " + mBtCarPlayAddr
                + " mIphoneBtAddr = " + mIphoneBtAddr);
            if (mBtCarPlayAddr != null) {
                if ((mBtAudioAddr != null)
                    && mBtAudioAddr.toUpperCase().equals(mBtCarPlayAddr.toUpperCase())
                    && mBtAudioActive) {
                    LogUtil.info(TAG, "getBtAudioActive wired the device bta is actived");

                    return true;
                }
            } else {
                if ((mBtAudioAddr != null)
                    && (mIphoneBtAddr != null)
                    && mBtAudioAddr.toUpperCase().equals(mIphoneBtAddr.toUpperCase())
                    && mBtAudioActive) {
                    LogUtil.info(TAG, "getBtAudioActive wired the device bta is actived");

                    return true;
                }
            }
        } else if (mConnectType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS) {
            LogUtil.info(TAG, "getBtAudioActive wireless mBtAudioActive = " + mBtAudioActive
                + " mBtAudioAddr = " + mBtAudioAddr
                + " mBtCarPlayAddr = " + mBtCarPlayAddr);
            if ((mBtAudioAddr != null)
                && (mBtCarPlayAddr != null)
                && mBtAudioAddr.toUpperCase().equals(mBtCarPlayAddr.toUpperCase())
                && mBtAudioActive) {
                LogUtil.info(TAG, "getBtAudioActive wireless the device bta is actived");

                return true;
            }
        }
        return false;
    }

    /**
     *  check if the device's bt phone active before CarPlay connecting.
     */
    public boolean getBtPhoneActive() {
        if (mConnectType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE) {
            LogUtil.info(TAG, "getBtPhoneActive wired mBtPhoneActive = " + mBtPhoneActive
                + " mBtPhoneAddr = " + mBtPhoneAddr
                + " mBtCarPlayAddr = " + mBtCarPlayAddr
                + " mIphoneBtAddr = " + mIphoneBtAddr);
            if (mBtCarPlayAddr != null) {
                if ((mBtPhoneAddr != null)
                    && mBtPhoneAddr.toUpperCase().equals(mBtCarPlayAddr.toUpperCase())
                    && mBtPhoneActive) {
                    LogUtil.info(TAG, "getBtPhoneActive wired the device bt phone is actived");
                    mNeedReleasePhoneFocus = true;

                    return true;
                }
            } else {
                if ((mBtPhoneAddr != null)
                    && (mIphoneBtAddr != null)
                    && mBtPhoneAddr.toUpperCase().equals(mIphoneBtAddr.toUpperCase())
                    && mBtPhoneActive) {
                    LogUtil.info(TAG, "getBtPhoneActive wired the device bt phone actived");
                    mNeedReleasePhoneFocus = true;

                    return true;
                }
            }
        } else if (mConnectType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRELESS) {
            LogUtil.info(TAG, "getBtPhoneActive wireless mBtPhoneActive = " + mBtPhoneActive
                + " mBtPhoneAddr = " + mBtPhoneAddr
                + " mBtCarPlayAddr = " + mBtCarPlayAddr);
            if ((mBtPhoneAddr != null)
                && (mBtCarPlayAddr != null)
                && mBtPhoneAddr.toUpperCase().equals(mBtCarPlayAddr.toUpperCase())
                && mBtPhoneActive) {
                LogUtil.info(TAG, "getBtPhoneActive wireless the device bta is actived");
                mNeedReleasePhoneFocus = true;

                return true;
            }
        }

        return false;
    }

}
