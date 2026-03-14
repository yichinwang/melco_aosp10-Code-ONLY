/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    HandleInputEvent.java
/// @brief    Handle hardkey and touch event.
/// @details  Handle hardkey and touch event.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.input;

import com.google.android.projection.protocol.InputSource;
import com.google.android.projection.proto.Protos.KeyCode;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.video.AapVideoManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.StateManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.google.android.projection.protocol.GalReceiver;

import android.content.Context;
import android.os.Vibrator;
import android.os.SystemClock;
import android.os.SystemProperties;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.View.OnTouchListener;

import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;

public final class HandleInputEvent {
    private static final String TAG = HandleInputEvent.class.getSimpleName();
    private static final int NUMBER_75 = 75;
    private static final long KEY_CALLBACK_DEBOUNCE_DELAY = 500;
    private long mLastKeyEventTime = 0;
    private static HandleInputEvent handleInputEvent;
    private GalIntegration mGal;
    private final Object mLock = new Object();
    private AapVideoManager mAapVideoManager;
    private Context mContext;
    private boolean mTouchDebugSwitcher = false;
    private boolean mIsBevMode = false;
    private int mScreenHeight = 0;
    private int mScreenWidth = 0;

    /**
     * Singleton function.
     * @return HandleInputEvent.
     */
    public static synchronized HandleInputEvent getInstance(Context context) {
        if (handleInputEvent == null) {
            handleInputEvent = new HandleInputEvent(context);
        }
        return handleInputEvent;
    }

    /**
     * Handle Input Event.
     * @param context Context.
     */
    private HandleInputEvent(Context context) {
        mContext = context;
        mGal = GalIntegration.getInstance();
        mAapVideoManager = AapVideoManager.getInstance();
        mIsBevMode = isBevMode(VehicleDataProvider.getInstance(mContext));
    }

    /**
     * Set touch debug switcher.
     * @param switcher true:open false:close.
     */
    public void setTouchDebugSwitcher(boolean switcher) {
        mTouchDebugSwitcher = switcher;
    }

    /**
     * Is 500BEV mode.
     */
    private boolean isBevMode(VehicleDataProvider vehicleDataProvider) {
        boolean isBevMode = false;
        if (vehicleDataProvider != null) {
            String vehicleMode = vehicleDataProvider.getVehicleMode();
            LogUtil.info(TAG, "isBevMode vehicleMode:" + vehicleMode);
            if (vehicleMode != null
                && (vehicleMode.equals(VehicleConst.BEV_332)
                || vehicleMode.equals(VehicleConst.TIPO_356)
                || vehicleMode.equals(VehicleConst.DUCATE_250)
                || vehicleMode.equals(VehicleConst.ARGOX_363)
                || vehicleMode.equals(VehicleConst.BUV_376))) {
                isBevMode = true;
            }
        }
        LogUtil.info(TAG, "isBevMode isBevMode:" + isBevMode
            + " vehicleDataProvider is null:" + (vehicleDataProvider == null));
        return isBevMode;
    }

    /**
     * Init key event.
     */
    public void initInputEvent() {
        String huConfiguration = SystemProperties.get(AapConfig.DEBUG_HU_CONFIGURATION, "MP_1024");
        LogUtil.info(TAG, "initInputEvent configuration:" + huConfiguration);
        if (huConfiguration.equals("MP_1024")) {
            mScreenWidth = AapConfig.MP_SCREEN_WIDTH_1024;
            mScreenHeight = AapConfig.MP_SCREEN_HEIGHT_768;
        } else if (huConfiguration.equals("TORO_1280")) {
            mScreenWidth = AapConfig.TORO_SCREEN_WIDTH_1280;
            mScreenHeight = AapConfig.TORO_SCREEN_HEIGHT_768;
        } else if (huConfiguration.equals("500BEV_1920")) {
            mScreenWidth = AapConfig.BEV_SCREEN_WIDTH_1920;
            mScreenHeight = AapConfig.BEV_SCREEN_HEIGHT_720;
        } else if (huConfiguration.equals("TORO_1200")) {
            mScreenWidth = AapConfig.TORO_1200P_SCREEN_WIDTH_1200;
            mScreenHeight = AapConfig.TORO_1200P_SCREEN_HEIGHT_1920;
        } else if (huConfiguration.equals("MP_1920")) {
            mScreenWidth = AapConfig.MP_1920P_SCREEN_WIDTH_1920;
            mScreenHeight = AapConfig.MP_1920P_SCREEN_HEIGHT_1200;
        }
        int[] commonKeys = {
            // These are the same numerically so the can be interchanged.
            KeyCode.KEYCODE_SEARCH.getNumber(),
            KeyCode.KEYCODE_MEDIA_NEXT.getNumber(),
            KeyCode.KEYCODE_MEDIA_PREVIOUS.getNumber(),
            KeyCode.KEYCODE_ROTARY_CONTROLLER.getNumber(),
            KeyCode.KEYCODE_MEDIA.getNumber(),
            KeyCode.KEYCODE_TEL.getNumber(),
            KeyCode.KEYCODE_DPAD_CENTER.getNumber(),
            KeyCode.KEYCODE_MEDIA_PLAY.getNumber(),
            KeyCode.KEYCODE_MEDIA_PAUSE.getNumber()
        };
        int[] addBackKeys = {
                KeyCode.KEYCODE_SEARCH.getNumber(),
                KeyCode.KEYCODE_MEDIA_NEXT.getNumber(),
                KeyCode.KEYCODE_MEDIA_PREVIOUS.getNumber(),
                KeyCode.KEYCODE_ROTARY_CONTROLLER.getNumber(),
                KeyCode.KEYCODE_MEDIA.getNumber(),
                KeyCode.KEYCODE_TEL.getNumber(),
                KeyCode.KEYCODE_DPAD_CENTER.getNumber(),
                KeyCode.KEYCODE_MEDIA_PLAY.getNumber(),
                KeyCode.KEYCODE_MEDIA_PAUSE.getNumber(),
                KeyCode.KEYCODE_BACK.getNumber()
        };
        int[] bevKeys = {
            KeyCode.KEYCODE_SEARCH.getNumber(),
            KeyCode.KEYCODE_MEDIA_NEXT.getNumber(),
            KeyCode.KEYCODE_MEDIA_PREVIOUS.getNumber(),
            KeyCode.KEYCODE_MEDIA.getNumber(),
            KeyCode.KEYCODE_TEL.getNumber(),
            KeyCode.KEYCODE_MEDIA_PLAY.getNumber(),
            KeyCode.KEYCODE_MEDIA_PAUSE.getNumber()
        };
        if (mIsBevMode || VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
            mGal.mainDisplayInputSource.registerKeyCodes(bevKeys);
        } else if (VehicleDataProvider.getInstance(mContext).checkIsSubscribeBackKey()) {
            mGal.mainDisplayInputSource.registerKeyCodes(addBackKeys);
        } else {
            mGal.mainDisplayInputSource.registerKeyCodes(commonKeys);
        }
        mGal.mainDisplayInputSource.registerTouchScreen(mScreenWidth, mScreenHeight,
                InputSource.TOUCHSCREEN_TYPE_CAPACITIVE);
        mGal.mainDisplay.setUpInputSourceProperties();

        /*
        mGal.mainDisplayInputSource.registerFeedbackEvents(new int[] {
            InputSource.FEEDBACK_EVENT_SELECT,
            InputSource.FEEDBACK_EVENT_DRAG_SELECT,
            InputSource.FEEDBACK_EVENT_FOCUS_CHANGE, },
                new InputSource.OnInputFeedbackListener() {
                    @Override
                    public void onInputFeedback(int event) {
                        long[] pattern = null;
                        if (event == InputSource.FEEDBACK_EVENT_SELECT) {
                            pattern = new long[] { 0, NUMBER_75 };
                        } else if (event == InputSource.FEEDBACK_EVENT_FOCUS_CHANGE) {
                            // TODO figure out how to do a low-strength buzz
                        } else if (event == InputSource.FEEDBACK_EVENT_DRAG_SELECT) {
                            pattern = new long[] { 0, NUMBER_75 };
                            // TODO figure out how to do a medium-strength buzz
                            // with a soft attack
                        }
                        if (pattern != null) {
                            Vibrator vibrator = (Vibrator) mContext.getSystemService(
                                    Context.VIBRATOR_SERVICE);
                            vibrator.vibrate(pattern, -1);
                        }
                    }
                });
        */
    }


    /**
     * handle hardkey event.
     * @param key keyCode.
     * @param value keyAction.
     * @param priority keyPriority.
     * @return false or true.
     */
    public boolean handleKeyEvent(int key, int value, int priority) {
        boolean handled = false;
        int action = translateKeyAction(value);
        LogUtil.info(TAG, "handleKeyEvent key:" + key
            + " value:" + value + " priority:" + priority
            + " mIsBevMode:" + mIsBevMode);
        if (mGal == null || mGal.mainDisplayInputSource == null || !(action == KeyEvent.ACTION_UP
                            || action == KeyEvent.ACTION_DOWN || key == EKey.TUNE_SCROLL)) {
            LogUtil.info(TAG, "handleKeyEvent is return");
            return handled;
        }
        int keyCode = KeyCode.KEYCODE_UNKNOWN.getNumber();
        switch (key) {
            case EKey.SEEK_UP:
            case EKey.RIGHT:
                if (StateManager.getInstance().getVoiceSessionState()
                    != GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                    && !StateManager.getInstance().getVrFocusState()) {
                    keyCode = KeyCode.KEYCODE_MEDIA_NEXT.getNumber();
                    handled = true;
                }
                break;
            case EKey.SEEK_DOWN:
            case EKey.LEFT:
                if (StateManager.getInstance().getVoiceSessionState()
                    != GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                    && !StateManager.getInstance().getVrFocusState()) {
                    keyCode = KeyCode.KEYCODE_MEDIA_PREVIOUS.getNumber();
                    handled = true;
                }
                break;
            case EKey.PHONE_ANSWER:
                keyCode = KeyCode.KEYCODE_SEARCH.getNumber();
                handled = true;
                break;
            case EKey.VOICE_RECOGNITION:
                keyCode = KeyCode.KEYCODE_SEARCH.getNumber();
                handled = true;
                break;
            case EKey.BROWSE_ENTER:
                if (!mIsBevMode && !VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                    keyCode = KeyCode.KEYCODE_DPAD_CENTER.getNumber();
                    handled = true;
                }
                break;
            case EKey.BACK:
                if (VehicleDataProvider.getInstance(mContext).checkIsSubscribeBackKey()) {
                    keyCode = KeyCode.KEYCODE_BACK.getNumber();
                    handled = true;
                }
                break;
            case EKey.TUNE_SCROLL:
                if (!mIsBevMode && !VehicleDataProvider.getInstance(mContext).checkIsNotSubscribeTuneScrollKey()) {
                    if (EKeyPriority.PRIORITY_FOREGROUND == priority) {
                        keyCode = KeyCode.KEYCODE_ROTARY_CONTROLLER.getNumber();
                        LogUtil.debug(TAG, "sendRelativeEvent keyCode is:"
                            + keyCode + " value:" + value);
                        mGal.mainDisplayInputSource.sendRelativeEvent(keyCode, value);
                    } else if (EKeyPriority.PRIORITY_RESIDENT == priority) {
                        long now = SystemClock.uptimeMillis();
                        if (now < (mLastKeyEventTime + KEY_CALLBACK_DEBOUNCE_DELAY)) {
                            LogUtil.info(TAG, "Ignore key:" + key
                                + " operation due to scroll in 500ms");
                            break;
                        }
                        mLastKeyEventTime = now;
                        keyCode = value > 0
                            ? KeyCode.KEYCODE_MEDIA_NEXT.getNumber()
                            : KeyCode.KEYCODE_MEDIA_PREVIOUS.getNumber();
                        LogUtil.debug(TAG, "sendKeyEvent PRIORITY_RESIDENT keyCode is:"
                            + keyCode + " value:" + value);
                        mGal.mainDisplayInputSource.sendKeyEvent(keyCode, true);
                        mGal.mainDisplayInputSource.sendKeyEvent(keyCode, false);
                    }
                    keyCode = KeyCode.KEYCODE_UNKNOWN.getNumber();
                    handled = true;
                }
                break;
            default:
                LogUtil.info(TAG, "Got unknown keyCode: " + key);
                break;
        }
        LogUtil.debug(TAG, "sendKeyEvent keyCode is:"
            + keyCode + " action:" + action);
        if (keyCode != KeyCode.KEYCODE_UNKNOWN.getNumber()) {
            mGal.mainDisplayInputSource.sendKeyEvent(keyCode, action == KeyEvent.ACTION_DOWN);
        }
        return handled;
    }

    private int translateKeyAction(int value) {
        switch (value) {
            case EKeyAction.RELEASE:
                return KeyEvent.ACTION_UP;
            case EKeyAction.PRESS:
                return KeyEvent.ACTION_DOWN;
            case EKeyAction.SHORT_PRESS:
            case EKeyAction.LONG_PRESS:
                break;
            default:
                // LogUtil.info(TAG, "Got unknown keyAction: " + value);
                break;
        }
        return value;
    }

    /**
     * Handle touch event.
     * @param event MotionEvent.
     */
    public void onTouch(MotionEvent event) {
        if (mTouchDebugSwitcher) {
            int xx = (int)event.getX();
            int yy = (int)event.getY();
            LogUtil.info(TAG, "screenTouchEvent onTouch MD x:" + xx + " y:" + yy);
        }
        synchronized (mLock) {
            if (mGal != null && mGal.mainDisplayInputSource != null) {
                // Transform event to video's coordinate system.
                if (mAapVideoManager != null && mAapVideoManager.getVideoPlayer() != null) {
                    MotionEvent ev = mAapVideoManager.getVideoPlayer().transformMotion(event);
                    if (ev != null) {
                        if (mTouchDebugSwitcher) {
                            int xx1 = (int)ev.getX();
                            int yy1 = (int)ev.getY();
                            LogUtil.info(TAG, "screenTouchEvent send to MD x:" + xx1 + " y:" + yy1);
                        }
                        mGal.mainDisplayInputSource.sendTouchEvent(ev);
                        ev.recycle();

                    }
                }
            }
        }
    }

    /**
      * Send next hardkey to Md.
      *
      * @param isDown  true: down false: up.
      */
    public void sendNextKey(boolean isDown) {
        if (mGal != null && mGal.mainDisplayInputSource != null) {
            if (StateManager.getInstance().getVoiceSessionState()
                    != GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                    && !StateManager.getInstance().getVrFocusState()) {
                LogUtil.verbose(TAG, "sendNextKey isDown :" + isDown);
                mGal.mainDisplayInputSource.sendKeyEvent(
                    KeyCode.KEYCODE_MEDIA_NEXT.getNumber(), isDown);
            }
        }
    }

    /**
      * Send Previous hardkey to Md.
      *
      * @param isDown  true: down false: up.
      */
    public void sendPreviousKey(boolean isDown) {
        if (mGal != null && mGal.mainDisplayInputSource != null) {
            if (StateManager.getInstance().getVoiceSessionState()
                    != GalReceiver.VOICE_RECOGNITION_STATE_STARTED
                    && !StateManager.getInstance().getVrFocusState()) {
                LogUtil.verbose(TAG, "sendPreviousKey isDown :" + isDown);
                mGal.mainDisplayInputSource.sendKeyEvent(
                    KeyCode.KEYCODE_MEDIA_PREVIOUS.getNumber(), isDown);
            }
        }
    }

    /**
      * Send Play hardkey to Md.
      *
      * @param isDown  true: down false: up.
      */
    public void sendPlayKey(boolean isDown) {
        int voiceSessionState = StateManager.getInstance().getVoiceSessionState();
        LogUtil.verbose(TAG, "sendPlayKey voiceSessionState :" + voiceSessionState);
        if (mGal != null && mGal.mainDisplayInputSource != null
            && voiceSessionState != GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
            LogUtil.verbose(TAG, "sendPlayKey isDown :" + isDown);
            mGal.mainDisplayInputSource.sendKeyEvent(
                KeyCode.KEYCODE_MEDIA_PLAY.getNumber(), isDown);
        }
    }

    /**
      * Send Pause hardkey to Md.
      *
      * @param isDown  true: down false: up.
      */
    public void sendPauseKey(boolean isDown) {
        int voiceSessionState = StateManager.getInstance().getVoiceSessionState();
        LogUtil.verbose(TAG, "sendPauseKey voiceSessionState :" + voiceSessionState);
        if (mGal != null && mGal.mainDisplayInputSource != null
            && voiceSessionState != GalReceiver.VOICE_RECOGNITION_STATE_STARTED) {
            LogUtil.verbose(TAG, "sendPauseKey isDown :" + isDown);
            mGal.mainDisplayInputSource.sendKeyEvent(
                KeyCode.KEYCODE_MEDIA_PAUSE.getNumber(), isDown);
        }
    }

}
