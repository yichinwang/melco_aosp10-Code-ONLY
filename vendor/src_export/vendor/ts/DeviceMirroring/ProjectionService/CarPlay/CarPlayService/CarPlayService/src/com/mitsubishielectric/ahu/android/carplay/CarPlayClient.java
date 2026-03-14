package com.mitsubishielectric.ahu.android.carplay;

import java.lang.Object;
import java.io.Serializable;
import java.lang.String;

public class CarPlayClient extends Object {
    public byte[] mBluetoothMac;
    public byte[] mUsbMac;
    public byte[] mWifiMac;
    public String mName;
    public int mClientId;
    public int mType;
    private CarPlayNative mNative = null;

    /**
     * The construct of the class.
     */
    public CarPlayClient() {
        mNative = CarPlayNative.getInstance();
    }

    /**
     * Set Client ID.
     */
    public void setClientId(int clientId) {
        mClientId = clientId;
    }

    /**
     * Is Type Changed.
     */
    public boolean isTypeChanged() {
        boolean ret = false;
        return ret;
    }

    /**
     * Set Bluetooth Mac.
     */
    public void setBluetoothMac(byte[] btMac) {
        if (null != btMac) {
            mBluetoothMac = new byte[btMac.length];
            for (int i = 0; i < btMac.length; i++) {
                mBluetoothMac[i] = btMac[i];
            }
        }
    }

    /**
     * Get Bluetooth Mac.
     */
    public byte[] getBluetoothMac() {
        return mBluetoothMac;
    }

    /**
     * Is Name Changed.
     */
    public boolean isNameChanged() {
        boolean ret = false;
        return ret;
    }

    /**
     * Is Bluetooth Mac Changed.
     */
    public boolean isBluetoothMacChanged() {
        boolean ret = false;
        return ret;
    }

    /**
     * Is Usb Mac Changed.
     */
    public boolean isUsbMacChanged() {
        boolean ret = false;
        return ret;
    }

    /**
     * Is ifi Mac Changed.
     */
    public boolean isWifiMacChanged() {
        boolean ret = false;
        return ret;
    }

    /**
     * Hash Code.
     */
    @Override
    public int hashCode() {
        int ret = 0;
        return ret;
    }

    /**
     * Equals.
     */
    @Override
    public boolean equals(Object obj) {
        boolean ret = false;
        return ret;
    }

    /**
     * Start.
     */
    public int start(int clientId, boolean isConnectedByIap)
    throws java.lang.Exception {
        if (mNative != null) {
            return mNative.start(clientId, isConnectedByIap);
        } else {
            throw new Exception("mNative is null");
        }
    }

    /**
     * Stop.
     */
    public int stop() {
        if (mNative != null) {
            return mNative.stop();
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * AppLaunch.
     */
    public int appLaunch(String carplayApp, CommandCompletionCallback callback) {
        if (mNative != null) {
            return mNative.appLaunch(carplayApp, callback);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Set Rendering Surface.
     */
    public int setRenderingSurface(java.lang.Object surface, int screenType) {
        if (mNative != null) {
            return mNative.setSurface(surface, screenType);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * ShowUI.
     */
    public int showUi(int screenType, int inUrl) {
        if (mNative != null) {
            return mNative.showUi(screenType, inUrl);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * StopUI.
     */
    public int stopUi(int screenType) {
        if (mNative != null) {
            return mNative.stopUi(screenType);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * StartAuxIn.
     */
    public int startAuxIn() {
        if (mNative != null) {
            return mNative.startAuxIn();
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * StopAuxIn.
     */
    public int stopAuxIn() {
        if (mNative != null) {
            return mNative.stopAuxIn();
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * ChangeUiContext.
     */
    public int changeUiContext(int contextUrl) {
        if (mNative != null) {
            return mNative.changeUiContext(contextUrl);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Siri Launch.
     */
    public int siriLaunch(int siriAction) {
        if (mNative != null) {
            return mNative.siriLaunch(siriAction, 0);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Siri Launch by latencyMs.
     */
    public int siriLaunch(int siriAction, int latencyMs) {
        if (mNative != null) {
            return mNative.siriLaunch(siriAction, latencyMs);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Siri Launch by timestamp.
     */
    public int siriLaunch(int siriAction, long timestamp) {
        if (mNative != null) {
            return mNative.siriLaunch(siriAction, timestamp);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Set Night Mode.
     */
    public int setNightMode(boolean nightMode) {
        if (mNative != null) {
            return mNative.setNightMode(nightMode);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Set Ui Appearance Mode.
     */
    public int setUiAppearanceMode(int screenType, int uiMode, int uiSetting) {
        if (mNative != null) {
            return mNative.setUiAppearanceMode(screenType, uiMode, uiSetting);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Set Map Appearance Mode.
     */
    public int setMapAppearanceMode(int screenType, int mapMode, int mapSetting) {
        if (mNative != null) {
            return mNative.setMapAppearanceMode(screenType, mapMode, mapSetting);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    public int refreshClient() {
        int ret = 0;
        return ret;
    }

    /**
     * Send iAP2 Message.
     */
    public int sendIap2Message(byte[] iapMessage) {
        if (mNative != null) {
            return mNative.sendIapMsg(iapMessage, iapMessage.length);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * Send iAP2 Message.
     */
    public int sendIap2Message(byte[] iapMessage, int length) {
        if (mNative != null) {
            return mNative.sendIapMsg(iapMessage, length);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * updateViewArea.
     */
    public int updateViewArea(int durationMs, int viewAreaIndex) {
        if (mNative != null) {
            return mNative.updateViewArea(durationMs, viewAreaIndex);
        } else {
            return CarPlay.NOT_STARTED;
        }
    }

    /**
     * To String.
     */
    @Override
    public String toString() {
        String str = "";
        return str;
    }

    /**
     * Rsp Audio Focus Req.
     */
    public void rspAudioFocusReq(int audioType, boolean isSuccess) {
        if (mNative != null) {
            mNative.rspAudioFocusReq(audioType, isSuccess);
        }
    }

    public static final class StartInfo extends Object {
        public StartInfo() {
            mAudioChange = new AudioResource.Change();
            mScreenChange = new ScreenResource.Change();
        }
        /**
        * The construct of the class.
        */
        public StartInfo(int nightMode, int limitedUI, boolean phoneActive, boolean turnByturnActive, int speechMode,
                         AudioResource.Change mainAudioChange, ScreenResource.Change screenChange, int uiMode,
                         int mapMode, int uiSetting, int mapSetting) {
            mNightMode = nightMode;
            mLimitedUI = limitedUI;
            mPhoneActive = phoneActive;
            mTbt = turnByturnActive;
            mSpeechMode = speechMode;
            mUiMode = uiMode;
            mMapMode = mapMode;
            mUiSetting = uiSetting;
            mMapSetting = mapSetting;
            mAudioChange = new AudioResource.Change(mainAudioChange.mTransferType, mainAudioChange.mTransferPriority, mainAudioChange.mTakeConstraint, mainAudioChange.mBorrowOrUnborrowConstraint, mainAudioChange.mBorrowID);
            mScreenChange = new ScreenResource.Change(screenChange.mTransferType, screenChange.mTransferPriority, screenChange.mTakeConstraint, screenChange.mBorrowOrUnborrowConstraint, screenChange.mBorrowID);
        }
        public int mNightMode;
        public int mLimitedUI;
        public boolean mPhoneActive;
        public boolean mTbt;
        public int mSpeechMode;
        public int mUiMode;
        public int mMapMode;
        public int mUiSetting;
        public int mMapSetting;
        public AudioResource.Change mAudioChange;
        public ScreenResource.Change mScreenChange;
    }
}
