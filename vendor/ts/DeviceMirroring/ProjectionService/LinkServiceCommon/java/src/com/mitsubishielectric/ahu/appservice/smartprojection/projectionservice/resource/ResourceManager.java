/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    ResourceManager.java
/// @brief   ResourceManager.
/// @details ResourceManager.
/// @version 1.0
/// @author  fengdening
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               fengdening         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource;

import android.content.Context;
import android.os.RemoteException;
import android.os.IBinder;
import android.os.SystemClock;
import android.media.AudioAttributes;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.LinkDeviceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.alexa.AlexaManager;

import java.util.List;
import java.util.Vector;

/**
 * Projection application call ResourceManager to communicate with
 * audio system and video system.
 */
public class ResourceManager {
    private static final String TAG = ResourceManager.class.getSimpleName();
    protected Context mContext;
    private FeaturesResourceManager mFeaturesResourceManager = null;
    private VideoResourceManager mVideoResourceManager = null;
    private AlexaManager mAlexaManager;

    public static final int DUCK_AUDIO_MODE_CP = 1;
    public static final int DUCK_AUDIO_MODE_AAP = 2;
    public static final int DUCK_AUDIO_MODE_CL = 3;
    public static final int ID_ANDROIDAUTO_MEDIA = 56;
    public static final int ID_CARPLAY_MEDIA = 62;
    public static final int ID_CARLIFE_MEDIA = 98;

    private static final int RETRY_REQUEST_AUDIOFOCUS = 50;
    private static final int RETRY_MAX_TIMES = 10;

    private ResourceManager() {
        mFeaturesResourceManager = FeaturesResourceManager.getInstance();
        mVideoResourceManager = VideoResourceManager.getInstance();
        mAlexaManager = AlexaManager.getInstance();
    }

    /**
     * Register notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public synchronized void registerResourceNotify(ResourceChangeNotify notify) {
        LogUtil.debug(TAG, "Register ResourceNotify");
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.registerResourceNotify(notify);
        }

        if (mVideoResourceManager != null) {
            mVideoResourceManager.registerResourceNotify(notify);
        }
        if (mAlexaManager != null) {
            mAlexaManager.registerResourceNotify(notify);
        }
    }

    /**
     * Unregister notification for projection application.
     *
     * @param notify
     *         notification sent to projection application.
     */
    public synchronized void unregisterResourceNotify(ResourceChangeNotify notify) {
        LogUtil.debug(TAG, "Unregister ResourceNotify");
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.unregisterResourceNotify(notify);
        }

        if (mVideoResourceManager != null) {
            mVideoResourceManager.unregisterResourceNotify(notify);
        }
        if (mAlexaManager != null) {
            mAlexaManager.unregisterResourceNotify(notify);
        }
    }

    private static class ResourceManagerHolder {
        private static final ResourceManager INSTANCE = new ResourceManager();
    }

    public static final ResourceManager getInstance() {
        return ResourceManagerHolder.INSTANCE;
    }

    /**
     * Initialization function.
     *
     * @param context Context object.
     */
    public void init(Context context) {
        LogUtil.debug(TAG, "init is invoke!");
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.init(context);
        }

        if (mVideoResourceManager != null) {
            mVideoResourceManager.init(context);
        }

        if (mAlexaManager != null) {
            mAlexaManager.init(context);
        }
    }

    public void vehiclePowerModeChanged(boolean powerMode) {
        mVideoResourceManager.vehiclePowerModeChanged(powerMode);
        mFeaturesResourceManager.vehiclePowerModeChanged(powerMode);
    }

    /**
     * Bind media service.
     *
     */
    public void bindMediaService() {
        LogUtil.debug(TAG, "bind media service!");
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.bindMediaService();
        }
    }

    /**
     * Called by projection application to request screen focus.
     *
     * @param requestType  VIDEOFOCUS_REQUEST_PROJECTED; VIDEOFOCUS_REQUEST_NATIVE.
     * @return ResourceConst.VideoFocusReqResult
     */
    public synchronized ResourceConst.VideoFocusReqResult requestVideoFocus(
                ResourceConst.VideoFocusRequest requestType) {
        LogUtil.debug(TAG, "requestVideoFocus --- requestType: " + requestType);
        ResourceConst.VideoFocusReqResult result = ResourceConst
                    .VideoFocusReqResult.VIDEOFOCUS_REQUEST_GRANTED;
        if (mVideoResourceManager != null) {
            result = mVideoResourceManager.requestVideoFocus(requestType);
        }
        return result;
    }

    /**
     * Actively make top activity changed.
     */
    public synchronized void makeTopActivityChanged() {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.makeTopActivityChanged();
        }
    }

    /**
     * Called by projection application to request audio focus.
     *
     * @param requestType  type of audio focus.
     * @return int 0,failed; 1, success.
     */
    public synchronized int requestAudioFocus(
        ResourceConst.AudioFocusRequest requestType) {
        boolean isInPowerOff = isInPowerOff();
        LogUtil.debug(TAG, "requestAudioFocus --- requestType: " + requestType);
        int result
            = ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.requestAudioFocus(requestType);
        }
        LogUtil.debug(TAG, "requestAudioFocus ------ result: " + result);
        // CACDF-141846 Retry to request audio focus in case Phone call started when power off
        // It should be added when implemented with support 32k/48k
        if ((result == ResourceConst.AudioFocusReqResult.AUDIOFOCUS_REQUEST_FAILED.ordinal())
            && ((requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY)
            || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_TELEPHONY_NB)
            || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_FACETIME)
            || (requestType == ResourceConst.AudioFocusRequest.AUDIOFOCUS_CARPLAY_ALERT))) {
            int retryTime = RETRY_MAX_TIMES;
            while (isInPowerOff && retryTime > 0) {
                SystemClock.sleep(RETRY_REQUEST_AUDIOFOCUS);
                isInPowerOff = isInPowerOff();
                --retryTime;
                LogUtil.debug(TAG, "requestAudioFocus  isInPowerOff: " + isInPowerOff
                    + " retryTime:" + retryTime);
            }
            if (mFeaturesResourceManager != null) {
                result = mFeaturesResourceManager.requestAudioFocus(requestType);
            }
            LogUtil.debug(TAG, "requestAudioFocus ------ after retry result: " + result);
        }
        return result;
    }

    /**
     * Called by projection application to request last audio focus.
     *
     */
    public synchronized void requestCpLastAudio() {
        LogUtil.debug(TAG, "requestCpLastAudio");
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.requestCpLastAudio(true);
        }
    }

    /**
     * Called by CarPlay to notify system current CarPlay state.
     *
     * @param appType  phone, siri, navigation.
     * @param appState  active, none.
     * @param appValue  speech, recognizing, none.
     * @return int 0,failed; 1, success.
     */
    public synchronized int appChangedNotify(ResourceConst.AppType appType,
                ResourceConst.AppState appState, int appValue) {
        // TODO: carplay notify phone state.
        return 0;
    }

    /**
     * Get current Mute state.
     *
     */
    public int getCurrentMuteState() {
        int result = 0;
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.getCurrentMuteState();
        }
        return result;
    }

    /**
     * reset Mute on called state and last mute state.
     *
     */
    public void resetInternalMuteState() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.resetInternalMuteState();
        }
    }

    /**
     * request alexa music.
     *
     */
    public void changeAudioSource() {
        if (mAlexaManager != null) {
            mAlexaManager.changeAudioSource();
        }
    }

    /**
     * Mute on/off.
     *
     * @param muteState  Must on/off.
     */
    public void requestChangeEntertainmentMute(int muteState) {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.requestChangeEntertainmentMute(muteState);
        }
    }

    /**
     * set device mode and connect state.
     *
     * @param mode AA/CP/CL.
     * @param state  connect state.
     */
    public synchronized void setModeAndConnectState(int mode, int state) {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.setModeAndConnectState(mode, state);
        }
    }

    /**
     * Called by projection application to request MIC focus.
     *
     * @param micId  current MIC.
     * @return int 0,failed; 1, success.
     */
    public int requestMicFocus(ResourceConst.MicFocusRequest micId) {
        int result
            = ResourceConst.MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.requestMicFocus(micId);
        }
        LogUtil.debug(TAG, "audioFocusRequestResult ------ result: " + result);
        return result;
    }

    /**
     * Called by projection application to request MIC focus.
     *
     * @param micId  current MIC.
     * @return int 0,failed; 1, success.
     */
    public int requestMicFocus(ResourceConst.MicFocusRequest micId , int phoneType) {
        int result
            = ResourceConst.MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.requestMicFocus(micId , phoneType);
        }
        LogUtil.debug(TAG, "audioFocusRequestResult ------ result: " + result);
        return result;
    }

    /**
     * Show screen of projection application.
     *
     * @param isProjectionApp  flag of which app start ShowProjection.
     * @param width  width of projection screen.
     * @param height  height of projection screen.
     */
    public synchronized void showProjectionScreen(boolean isProjectionApp,
            int width, int height) {
        LogUtil.debug(TAG, "showProjectionScreen is invoke!");
        if (mVideoResourceManager != null) {
            mVideoResourceManager.showProjectionScreen(isProjectionApp, width, height);
        }
    }

    /**
     * Show screen of CarLife projection application.
     *
     * @param isProjectionApp  flag of which app start ShowProjection.
     */
    public synchronized void showCarLifeProjectionScreen(boolean isProjectionApp) {
        LogUtil.debug(TAG, "showCarLifeProjectionScreen is invoke!");
        if (mVideoResourceManager != null) {
            mVideoResourceManager.showCarLifeProjectionScreen(isProjectionApp);
        }
    }

    /**
     * Set projection screen specifications.
     *
     * @param width  width of projection screen.
     * @param height  height of projection screen.
     */
    public synchronized void setScreenSpec(int width, int height) {
        LogUtil.debug(TAG, "setScreenSpec is invoke!");
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setScreenSpec(width, height);
        }
    }

    /**
     * Duck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int duckAudio(int audioMode) {
        LogUtil.debug(TAG, "duckAudio --- start audioMode: " + audioMode);
        int result
            = ResourceConst.DuckReqResult.DUCK_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.duckAudio(audioMode);
        }
        LogUtil.debug(TAG, "duckAudio --- end result:" + result);
        return result;
    }

    /**
     * Duck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int duckAudio(int audioMode, int fadeTime,int volume) {
        LogUtil.debug(TAG, "duckAudio --- start  fadeTime:"
                + fadeTime + " volume:" + volume + " audioMode: " + audioMode);
        int result
                = ResourceConst.DuckReqResult.DUCK_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.duckAudio(audioMode, fadeTime,volume);
        }
        LogUtil.debug(TAG, "duckAudio --- end result:" + result);
        return result;
    }

    /**
     * UnDuck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int unDuckAudio(int audioMode) {
        LogUtil.debug(TAG, "unDuckAudio --- start audioMode: " + audioMode);
        int result
                = ResourceConst.DuckReqResult.DUCK_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.unDuckAudio(audioMode);
        }
        LogUtil.debug(TAG, "unDuckAudio --- end result:" + result);
        return result;
    }

    /**
     * UnDuck audio when Projection NAVI is playing with HU media audio.
     *
     * @return int success or not
     */
    public synchronized int unDuckAudio(int audioMode, int fadeTime) {
        LogUtil.debug(TAG, "unDuckAudio --- start  fadeTime:"
                + fadeTime + " audioMode: " + audioMode);
        int result
            = ResourceConst.DuckReqResult.DUCK_REQUEST_GRANTED.ordinal();
        if (mFeaturesResourceManager != null) {
            result = mFeaturesResourceManager.unDuckAudio(audioMode, fadeTime);
        }
        LogUtil.debug(TAG, "unDuckAudio --- end result:" + result);
        return result;
    }

    /**
     * Get last audio mode from AMM.
     *
     */
    public boolean checkCarPlayLastAudioMode() {
        if (mFeaturesResourceManager != null) {
            LogUtil.info(TAG, "checkCarPlayLastAudioMode");
            return mFeaturesResourceManager.checkCarPlayLastAudioMode();
        }
        return false;
    }

    /**
     * Get Audio Mic input Stream result.
     *
     */
    public boolean inputStreamCheck() {
        LogUtil.debug(TAG, "inputStreamCheck is invoke!");
        if (mFeaturesResourceManager != null) {
            return mFeaturesResourceManager.inputStreamCheck();
        }
        return false;
    }

    /**
     * Need check current audio when aa is connected.
     * if current is BTA, DMM needs request audio.
     *
     */
    public void checkAndRequestAaAudio() {
        LogUtil.debug(TAG, "checkAndRequestAaAudio is invoke!");
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.checkAndRequestAaAudio();
        }
    }

    /**
     * Set BT phone status.
     *
     * @param status  phone call status.
     */
    public void setBtPhoneStatus(BluetoothConst.BtPhoneStatus status) {
        LogUtil.debug(TAG, "setBtPhoneStatus status:" + status);
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.setBtPhoneStatus(status);
        }
    }

    /**
     * The method of regist ResourceListener.
     *
     * @param resourceListener ResourceListener object.
     */
    public synchronized void registResourceListener(ResourceListener resourceListener) {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.registResourceListener(resourceListener);
        }
    }

    /**
     * set value of could show flag.
     *
     */
    public void setCouldShowPopupFlag(boolean isCouldShowPopup) {
        LogUtil.debug(TAG, "setCouldShowPopupFlag isCouldShowPopup: "
            + isCouldShowPopup);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setCouldShowPopupFlag(isCouldShowPopup);
        }
    }

    /**
     *  Get value of could show flag.
     * @return True : could show,false:could not show
     */
    public boolean getCouldShowPopupFlag() {
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.getCouldShowPopupFlag();
        }
        return false;
    }

    /**
     * Set value of projection screen showing flag.
     *
     */
    public synchronized void setShowingFlag(boolean isShowing) {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setShowingFlag(isShowing);
        }
    }

    /**
     *  Get value of projection screen showing flag.
     * @return True : Projection screen ,false:native screen
     */
    public synchronized boolean getShowingFlag() {
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.getShowingFlag();
        }
        return false;
    }

    /**
     * get user operation popup flag.
     * @return True : user operation popup, false : not user operation popup.
     */
    public boolean isUserOperation() {
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.isUserOperation();
        }
        return false;
    }

    /**
     * Set last video mode.
     *
     */
    public synchronized void setLastVideoMode(boolean forceTrue) {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setLastVideoMode(forceTrue);
        }
    }

    /**
     * Get last video mode.
     *
     * @return last video mode.
     */
    public synchronized ResourceConst.LastVideoMode getLastVideoMode() {
        ResourceConst.LastVideoMode result
            = ResourceConst.LastVideoMode.NATIVE_MODE;
        if (mVideoResourceManager != null) {
            result = mVideoResourceManager.getLastVideoMode();
        }
        LogUtil.debug(TAG, "getLastVideoMode  result:" + result);
        return result;
    }

    /**
     * Set link device.
     *
     * @param linkDevice  current link device.
     */
    public synchronized void setLinkDevice(DeviceMirrorDevice linkDevice) {
        LogUtil.debug(TAG, "setLinkDevice --- linkDevice: " + linkDevice);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setLinkDevice(linkDevice);
        }
    }

    /**
     * Set popup data.
     *
     * @param popupData  data of popup.
     */
    public synchronized void setPopupData(PopupData popupData) {
        LogUtil.debug(TAG, "setPopupData");
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setPopupData(popupData);
        }
    }

    /**
     * Get Audio Attributes.
     *
     * @return Audio Attributes.
     */
    public synchronized AudioAttributes getAudioAttributes(
        ResourceConst.AudioId audioId) {
        if (mFeaturesResourceManager != null) {
            return mFeaturesResourceManager.getAudioAttributes(audioId);
        }
        return null;
    }

    /**
     * Show popup of projection application.
     *
     * @param linkDevice current device.
     * @return receiptNumber popup window id.
     */
    public synchronized int showPopupWindow(DeviceMirrorDevice linkDevice) {
        LogUtil.debug(TAG, "showPopupWindow --- linkDevice: " + linkDevice);
        int receiptNumber = -1;
        if (mVideoResourceManager != null) {
            receiptNumber = mVideoResourceManager.showPopupWindow(linkDevice);
        }
        LogUtil.debug(TAG, "showPopupWindow --- receiptNumber: " + receiptNumber);
        return receiptNumber;
    }

    /**
     * Show one button message.
     * @param message Popup message.
     * @return popupId.
     */
    public synchronized int showOneButtonPopup(String msgResId, String msgStr) {
        int popupId = -1 ;
        if (mVideoResourceManager != null) {
            popupId = mVideoResourceManager.showOneButtonPopup(msgResId, msgStr);
        }
        LogUtil.info(TAG,"showOneButtonPopup popupId:" + popupId + " msgResId:" + msgResId + " msgStr:" + msgStr);
        return popupId;
    }

    /**
     * Show request bt popup.
     * @param currentMode current connect mode.
     * @param hasHfpCap has hfp Capability or not.
     * @return popupId.
     */
    public synchronized int showSecandaryPopup(int currentMode, boolean hasHfpCap) {
        int popupId = -1 ;
        if (mVideoResourceManager != null) {
            popupId = mVideoResourceManager.showSecandaryPopup(currentMode, hasHfpCap);
        }
        LogUtil.info(TAG,"showSecandaryPopup");
        return popupId;
    }

    /**
     * Show secandary popup.
     * @return popupId.
     */
    public synchronized int showReqPairBtPopup() {
        int popupId = -1 ;
        if (mVideoResourceManager != null) {
            popupId = mVideoResourceManager.showReqPairBtPopup();
        }
        LogUtil.info(TAG,"showReqPairBtPopup");
        return popupId;
    }

    /**
     * Show CP FRX popup.
     * @return popupId.
     */
    public synchronized int showCpFrxPopup() {
        int popupId = -1 ;
        if (mVideoResourceManager != null) {
            popupId = mVideoResourceManager.showCpFrxPopup();
        }
        LogUtil.info(TAG,"showCpFrxPopup");
        return popupId;
    }

    /**
     *  Cancel popup of projection application.
     *
     * @param receiptNumber current popup window id.
     */
    public synchronized void cancelPopupWindow(int receiptNumber) {
        LogUtil.info(TAG, "cancelPopupWindow --- receiptNumber: " + receiptNumber);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.cancelPopupWindow(receiptNumber);
        }
    }

    /**
     * Cancle current popup window.
     */
    public synchronized void cancelCurrentPopupWindow() {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.cancelCurrentPopupWindow();
        }
    }

    /**
     * The phone call state changed event will be notified to IMS.
     */
    public void phoneCallStateChanged(ResourceConst.PhoneStatus phoneCallState) {
        LogUtil.debug(TAG, "phoneCallStateChanged phoneCallState: " + phoneCallState);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.phoneCallStateChanged(phoneCallState);
        }
    }


    /**
     * The phone display state changed event will be notified to IMS.
     */
    public void phoneDisplayStateChanged(ResourceConst.PhoneDisplayStatus phoneDisplayState) {
        LogUtil.debug(TAG, "PhoneDisplayStateChanged phoneDisplayState: " + phoneDisplayState);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.phoneDisplayStateChanged(phoneDisplayState);
        }
    }

    /**
     * Start home activity.
     */
    public synchronized void startHomeActivity() {
        LogUtil.debug(TAG, "startHomeActivity ");
        if (mVideoResourceManager != null) {
            mVideoResourceManager.startHomeActivity();
        }
    }

    /**
     * Start CarPlay home activity.
     */
    public synchronized void startCarPlayHomeActivity() {
        LogUtil.debug(TAG, "startCarPlayHomeActivity ");
        if (mVideoResourceManager != null) {
            mVideoResourceManager.startCarPlayHomeActivity();
        }
    }

    /**
     * The siri display state changed event will be notified to IMS.
     */
    public void setDeviceMirroringRunning(boolean isRunning) {
        LogUtil.debug(TAG, "setDeviceMirroringRunning isRunning: " + isRunning);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setDeviceMirroringRunning(isRunning);
        }
    }

    /**
     * Get the camera rear state.
     */
    public boolean isInCameraRear() {
        LogUtil.debug(TAG, "isInCameraRear is invoke! ");
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.isInCameraRear();
        }
        return false;
    }

    /**
     * Get the screen off state.
     */
    public boolean isInScreenOff() {
        LogUtil.debug(TAG, "isInScreenOff is invoke! ");
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.isInScreenOff();
        }
        return false;
    }

    /**
     * Get the power off state.
     */
    public boolean isInPowerOff() {
        LogUtil.debug(TAG, "isInPowerOff is invoke! ");
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.isInPowerOff();
        }
        return false;
    }

    /**
     * Get string from CommonResourceManager.
     */
    public String getCommonString(String index) {
        LogUtil.debug(TAG, "getCommonString!");
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.getCommonString(index);
        }
        return null;
    }

    /**
     * Set the flag to start check screen changed.
     *
     * @param isStartCheck true: start.
     */
    public void setStartCheckScreenChange(boolean isStartCheck) {
        LogUtil.debug(TAG, "setStartCheckScreenChange isStartCheck:" + isStartCheck);
        if (mVideoResourceManager != null) {
            mVideoResourceManager.setStartCheckScreenChange(isStartCheck);
        }
    }

    /**
     * get the flag of screen changed.
     *
     */
    public boolean getScreenChangeState() {
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.getScreenChangeState();
        }
        return false;
    }

    /**
     * Get last audio focus state.
     *
     * @return boolean  true yes, false no.
     */
    public boolean getLastAudioFocusState() {
        if (mFeaturesResourceManager != null) {
            if (mFeaturesResourceManager.getLastAudioFocusState(ID_ANDROIDAUTO_MEDIA)
                || mFeaturesResourceManager.getLastAudioFocusState(ID_CARPLAY_MEDIA)
                || mFeaturesResourceManager.getLastAudioFocusState(ID_CARLIFE_MEDIA)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get last audio focus state.
     *
     * @param mode DeviceMirrorConst.DeviceMirrorMode.
     * @return boolean  true yes, false no.
     */
    public boolean getLastAudioFocusState(int mode) {
        if (mFeaturesResourceManager != null) {
            if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY.toNumber()) {
                return mFeaturesResourceManager.getLastAudioFocusState(ID_CARPLAY_MEDIA);
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                return mFeaturesResourceManager.getLastAudioFocusState(ID_ANDROIDAUTO_MEDIA);
            } else if (mode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                return mFeaturesResourceManager.getLastAudioFocusState(ID_CARLIFE_MEDIA);
            }
        }
        return false;
    }

    /**
     * judge audio source focus state change.
     *
     * @return boolean  true yes, false no.
     */
    public boolean isAudioSourceStateChange() {
        if (mFeaturesResourceManager != null) {
            if (mFeaturesResourceManager.isAudioSourceStateChange()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get AA last audio focus state.
     *
     * @return boolean  true yes, false no.
     */
    public boolean getAaLastAudioFocusState() {
        if (mFeaturesResourceManager != null) {
            if (mFeaturesResourceManager.getLastAudioFocusState(ID_ANDROIDAUTO_MEDIA)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Blocking some keys for AA VR session.
     */
    public void blockKeysDuringAaVr() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.blockKeysDuringAaVr();
        }
    }

    /**
     * Unblocking some keys for AA VR session.
     */
    public void unblockKeysDuringAaVr() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.unblockKeysDuringAaVr();
        }
    }

    /**
     * Get CP last audio focus state.
     *
     * @return boolean  true yes, false no.
     */
    public boolean getCpLastAudioFocusState() {
        if (mFeaturesResourceManager != null) {
            if (mFeaturesResourceManager.getLastAudioFocusState(ID_CARPLAY_MEDIA)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Get CL last audio focus state.
     *
     * @return boolean  true yes, false no.
     */
    public boolean getClLastAudioFocusState() {
        if (mFeaturesResourceManager != null) {
            if (mFeaturesResourceManager.getLastAudioFocusState(ID_CARLIFE_MEDIA)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Show a blank popup, which has only 1dp size.
     */
    public int showBlankPopup() {
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.showBlankPopup();
        } else {
            return -1;
        }
    }

    /**
     * Cancel Interrupt.
     */
    public void cancelInterrupt() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.cancelInterrupt();
        }
    }

    /**
     * Bind InfotainmentStateService.
     */
    public void bindImsService() {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.bindImsService();
        }
    }

    /**
     * invoke audio signal service stop.
     */
    public void audioSignalServiceStop() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.audioSignalProcessServiceStop();
        }
    }

    /**
     * play reject tone.
     */
    public void playConfirmationTone() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.playConfirmationTone();
        }
    }

    /**
     * invoke AA EC NR processing.
     */
    public void callAaEcNrProcessing() {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.callAaEcNrProcessing();
        }
    }

    /**
     * invoke AA EC NR processing.
     */
    public boolean getSignalStartState() {
        if (mFeaturesResourceManager != null) {
            return mFeaturesResourceManager.getSignalStartState();
        }
        return false;
    }

    /**
     * setLast audio notify.
     */
    public void setLastAudioNotify(LastAudioNotify lastAudioNotify) {
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.setLastAudioNotify(lastAudioNotify);
        }
    }

    /**
     * Deinit.
     */
    public void deinit() {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.deinit();
        }
        if (mFeaturesResourceManager != null) {
            mFeaturesResourceManager.deinit();
        }
        if (mAlexaManager != null) {
            mAlexaManager.deinit();
        }
    }

    /**
     * reset popup service binder.
     *
     * @param binder IBinder object.
     */
    public void reSetPopupbinder(IBinder binder) {
        if (mVideoResourceManager != null) {
            mVideoResourceManager.reSetPopupbinder(binder);
        }
    }

    /**
     * Returns if is projection activity show.
     */
    public boolean isProjectionActivity() {
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.isProjectionActivity();
        } else {
            return false;
        }
    }

    /**
     * get current top screen.
     */
    public String getCurTopScreen() {
        LogUtil.debug(TAG, "getCurTopScreen!");
        if (mVideoResourceManager != null) {
            return mVideoResourceManager.getCurTopScreen();
        }
        return null;
    }
}
