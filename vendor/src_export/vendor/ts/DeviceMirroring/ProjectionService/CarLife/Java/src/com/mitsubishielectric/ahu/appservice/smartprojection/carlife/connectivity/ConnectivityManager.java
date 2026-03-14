///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ConnectivityManager.java
/// @brief   The connectivity utils of CarLife.
/// @details The connectivity utils of CarLife.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-10
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-10                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity;

import android.hardware.usb.UsbDevice;
import android.content.Context;
import android.view.Surface;
import android.view.MotionEvent;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeAudioRsAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeMicAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeHardkeyAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeVehicleDataAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.LocationInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyAction;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.CarLifeManager.CarLifeManagerListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.CarLifeManager.CarLifeConnectListener;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;

/**
 * ConnectivityManager communicate with CarLifePhoneManager.
 */
public class ConnectivityManager {
    private boolean isAndroidConnected = false;
    private static final String TAG = "ConnectivityManager";
    private static ConnectivityManager connectivityManager;

    private int mVrState = 0;
    private boolean mIsVrRunningInScreenOff = false;
    private BluetoothConst.BtPhoneStatus mPhoneStatus = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
    private static final int KEYCODE_VR_START = 0x00000021;// enter VR screen
    private static final int KEYCODE_VR_STOP = 0x00000022;// exit VR screen
    private static final int KEYCODE_MEDIA_START = 0x0000001F;
    private static final int KEYCODE_MEDIA_STOP = 0x00000020;
    private static final int KEYCODE_MEDIA_NEXT_MD = 0x00000010;//play next
    private static final int KEYCODE_MEDIA_PREVIOUS_MD = 0x0000000F;//play previous

    private static final int KEYCODE_OK = 0x00000014;//confirm
    private static final int KEYCODE_SELECTOR_NEXT = 0x00000006;//next focus
    private static final int KEYCODE_SELECTOR_PREVIOUS = 0x00000007;//previous focus

    private static final int CARLIFE_PHONE_MODULE_ID = 1;
    private static final int CARLIFE_NAVI_MODULE_ID = 2;
    private static final int CARLIFE_MUSIC_MODULE_ID = 3;
    private static final int CARLIFE_VR_MODULE_ID = 4;
    private static final int CARLIFE_CONNECT_MODULE_ID = 5;
    private static final int CARLIFE_MIC_MODULE_ID = 6;

    //navi status
    private static final int NAVI_STATUS_STOP = 0 ;
    private static final int NAVI_STATUS_START = 1;
    //music state
    private static final int MUSIC_STATUS_PAUSE = 0 ;
    private static final int MUSIC_STATUS_PLAY = 1;
    // vr state
    private static final int VR_STATUS_RECORD_IDLE = 0;
    private static final int VR_STATUS_RECORD_RUNNING = 1;
    private static final int VR_STATUS_NOT_SUPPORT = 2;

    private static final int MUTE_STATE_OFF = 0;

    private static CarLifeCallback carlifeCallback;

    private int mWidth = -1;
    private int mHeight = -1;
    //  Device Handle
    private int mDeviceHandle = -1 ;
    private boolean mIsMute = false;

    public interface CarLifeCallback {
        void onConnectSuccess();

        void onConnectFailure(int errorCode);

        void onConnectException(int exception);

        void onDisconnect();

        void onMdBtAddress(String mdBtAddr);

        void onAppGoBackground();

        void onAppGoForeground();

        void clearCarLifeLocalIpcMediaInfo();
    }

    public void setCarLifeCallback(CarLifeCallback callback) {
        carlifeCallback = callback;
    }

    //  getDeviceHandle
    public int getDeviceHandle() {
        return mDeviceHandle;
    }

    //  setDeviceHandle
    public void setDeviceHandle(int deviceHandle) {
        mDeviceHandle = deviceHandle;
    }

    private ProgressCallback mProgressCallback;

    public interface ProgressCallback {
        void progress(int progress);
    }

    private ConnectivityManager() {
        connectivityManager = this;
    }

    private static boolean isInNavigation = false;
    private static boolean isPlayingMusic = false;
    private static boolean isVrLongPress = false;

    public static final int LAUNCH_MODE_NORMAL = 0;
    public static final int LAUNCH_MODE_MAP = 1;
    public static final int LAUNCH_MODE_MUSIC = 2;

    private static ResourceManager mResourceManager;

    /**
     * Has Carlife media focus.
     * @return the hasMediaFocus
     */
    public static boolean hasMediaFocus() {
        return CarLifeAudioRsAdapter.getInstance().hasMediaFocus();
    }

    /**
     * is in navigation.
     * @return the isInNavigation
     */
    public static boolean isInNavigation() {
        return isInNavigation;
    }

    public void setProgressCallback(ProgressCallback progressCallback) {
        mProgressCallback = progressCallback;
    }

    public void clearCarLifeLocalIpcMediaInfo() {
        LogUtil.info(TAG, "clearCarLifeLocalIpcMediaInfo");
        carlifeCallback.clearCarLifeLocalIpcMediaInfo();
    }

    /**
     * get ConnectivityManager instance.
     *
     * @return ConnectivityManager instance.
     */
    public static synchronized ConnectivityManager getInstance() {
        if (connectivityManager == null) {
            connectivityManager = new ConnectivityManager();
        }
        return connectivityManager;
    }

    /**
     * start CarLife for android.
     *
     *@param context context
     *@param usbDevice linked usb device
     */
    public void startCarLife(Context context, UsbDevice usbDevice) {
        LogUtil.info(TAG, "startCarLife_Android");
        CarLifeAndroid.getInstance().start(context, usbDevice);
        isAndroidConnected = true;
    }

    /**
     * start CarLife for iPhone.
     *
     *@param context context
     */
    public boolean startCarLife(Context context) {
        LogUtil.info(TAG, "startCarLife_iPhone");
        CarLifeiPhone.getInstance().setDeviceHandle(mDeviceHandle);
        return CarLifeiPhone.getInstance().start();
    }

    /**
     * stop CarLife.
     */
    public void stopCarLife() {
        LogUtil.info(TAG, "stopCarLife");
        if (isAndroidConnected) {
            CarLifeAndroid.getInstance().stop();
            isAndroidConnected = false;
        } else {
            CarLifeiPhone.getInstance().stop();
        }

        CarLifeManager.getInstance().disconnect();
        CarLifeAudioRsAdapter.getInstance().unInit();
        CarLifeMicAdapter.getInstance().unInit();
        CarLifeHardkeyAdapter.getInstance().unInit();
        CarLifeVehicleDataAdapter.getInstance().unInit();
        mVrState = VR_STATUS_RECORD_IDLE;
        isInNavigation = false;
        isPlayingMusic = false;
        isVrLongPress = false;
        mIsVrRunningInScreenOff = false;
    }

    /**
     * show CarLife.
     * @param surface surface handler
     * @param width surface width
     * @param height surface height
     */
    public void show(Surface surface, int width, int height) {
        LogUtil.info(TAG, "show");
        mWidth = width;
        mHeight = height;
        CarLifeManager.getInstance().videoShow(surface, width, height);
    }

    /**
     * hide CarLife.
     */
    public void hide() {
        LogUtil.info(TAG, "hide");
        CarLifeManager.getInstance().videoHide();
    }

    /**
     * send touch event to CarLife server.
     * @param event touch event
     */
    public void screenTouchEvent(MotionEvent event) {
        LogUtil.info(TAG, "screenTouchEvent");
        int action = event.getAction();
        int touchX = (int)event.getX();
        int touchY = (int)event.getY();

        CarLifeManager.getInstance().sendTouchEvent(action, touchX, touchY);
    }

    /**
     * init CarLife.
     * @param resourceManager resourceManager
     * @param hardKeyManager hardKeyManager
     * @param vehicleDataProvider vehicleDataProvider
     */
    public void init(ResourceManager resourceManager,
                     HardKeyManager hardKeyManager,
                     VehicleDataProvider vehicleDataProvider) {
        LogUtil.info(TAG, "init");
        CarLifeAudioRsAdapter.getInstance().init(resourceManager);
        CarLifeMicAdapter.getInstance().init(resourceManager);
        CarLifeHardkeyAdapter.getInstance().init(hardKeyManager);
        CarLifeVehicleDataAdapter.getInstance().init(vehicleDataProvider);
        CarLifeManager.getInstance().setCuid(vehicleDataProvider.getSerialNumber());
        String manufacturer = vehicleDataProvider.getHuMake();
        String model = vehicleDataProvider.getHuMode();
        String release = vehicleDataProvider.getHuSoftwareVersion();
        CarLifeManager.getInstance().setHuInfo(manufacturer, model, release);
        mResourceManager = resourceManager;
        registerListener();
    }

    /**
     * send key event to MD.
     * @param keyCode   key code
     */
    public void sendKeyEvent(int keyCode) {
        if ((keyCode == KEYCODE_MEDIA_START || keyCode == KEYCODE_MEDIA_STOP
            || keyCode == KEYCODE_MEDIA_NEXT_MD || keyCode == KEYCODE_MEDIA_PREVIOUS_MD)
            && mVrState == VR_STATUS_RECORD_RUNNING) {
            LogUtil.info(TAG, "Skip sendKeyEvent when VR is running.");
            return;
        }
        CarLifeManager.getInstance().sendKeyEvent(keyCode);
    }

    /**
     * process hard key.
     * @param key key code
     * @param value key value
     * @param priority key priority
     */
    public void hardkeyHandler(int key, int value, int priority) {
        switch (key) {
            case EKey.SEEK_UP:
            case EKey.RIGHT:
                LogUtil.info(TAG, "EKey.SEEK_UP");
                if (value == EKeyAction.RELEASE) {
                    if (mVrState != VR_STATUS_RECORD_RUNNING) {
                        CarLifeManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_NEXT_MD);
                    } else {
                        LogUtil.info(TAG, "VR is running,skip send next key.");
                    }
                }
                break;
            case EKey.SEEK_DOWN:
            case EKey.LEFT:
                LogUtil.info(TAG, "EKey.SEEK_DOWN");
                if (value == EKeyAction.RELEASE) {
                    if (mVrState != VR_STATUS_RECORD_RUNNING) {
                        CarLifeManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_PREVIOUS_MD);
                    } else {
                        LogUtil.info(TAG, "VR is running,skip send previous key.");
                    }
                }
                break;
            case EKey.PHONE_ANSWER:
                LogUtil.info(TAG, "EKey.PHONE_ANSWER isVrLongPress:" + isVrLongPress);
                if (mResourceManager != null) {
                    if (!mResourceManager.isInCameraRear()) {
                        if (value == EKeyAction.LONG_PRESS) {
                            if (mVrState == VR_STATUS_RECORD_IDLE) {
                                LogUtil.info(TAG, "PHONE_ANSWER VR_STATUS_RECORD_IDLE");
                                isVrLongPress = true;
                                mResourceManager.showCarLifeProjectionScreen(true);
                                CarLifeManager.getInstance().sendKeyEvent(KEYCODE_VR_START);
                            }
                        } else if (value == EKeyAction.RELEASE) {
                            if (isVrLongPress) {
                                isVrLongPress = false;
                            } else {
                                if (mVrState == VR_STATUS_RECORD_RUNNING) {
                                    LogUtil.info(TAG, "PHONE_ANSWER VR_STATUS_RECORD_RUNNING");
                                    CarLifeManager.getInstance().sendKeyEvent(KEYCODE_VR_STOP);
                                }
                            }
                        }
                    } else {
                        LogUtil.info(TAG, "EKey.PHONE_ANSWER in camera do not handle");
                    }
                }
                break;
            case EKey.VOICE_RECOGNITION:
                LogUtil.info(TAG, "EKey.VOICE_RECOGNITION");
                if (mResourceManager != null) {
                    if (!mResourceManager.isInCameraRear()) {
                        if (value == EKeyAction.RELEASE) {
                            if (mVrState == VR_STATUS_RECORD_IDLE) {
                                LogUtil.info(TAG, "VR_STATUS_RECORD_IDLE");
                                mResourceManager.showCarLifeProjectionScreen(true);
                                CarLifeManager.getInstance().sendKeyEvent(KEYCODE_VR_START);
                            } else if (mVrState == VR_STATUS_RECORD_RUNNING) {
                                LogUtil.info(TAG, "VR_STATUS_RECORD_RUNNING");
                                CarLifeManager.getInstance().sendKeyEvent(KEYCODE_VR_STOP);
                            } else {
                                LogUtil.info(TAG, "unhandle mVrState" + mVrState);
                            }
                        }
                    } else {
                        LogUtil.info(TAG, "EKey.VOICE_RECOGNITION in camera do not handle");
                    }
                }
                break;
            case EKey.TUNE_SCROLL:
                LogUtil.info(TAG, "EKey.TUNE_SCROLL");
                if (EKeyPriority.PRIORITY_FOREGROUND == priority) {
                    // switch controller focus
                    if (value > 0) {
                        CarLifeManager.getInstance().sendKeyEvent(KEYCODE_SELECTOR_NEXT);
                    } else {
                        CarLifeManager.getInstance().sendKeyEvent(KEYCODE_SELECTOR_PREVIOUS);
                    }
                } else if (EKeyPriority.PRIORITY_RESIDENT == priority) {
                    // switch media
                    if (value > 0) {
                        CarLifeManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_NEXT_MD);
                    } else {
                        CarLifeManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_PREVIOUS_MD);
                    }
                } else {
                    LogUtil.info(TAG, "Got unhandle EKeyPriority" + priority);
                }
                break;
            case EKey.BROWSE_ENTER:
                LogUtil.info(TAG, "EKey.BROWSE_ENTER");
                if (value == EKeyAction.RELEASE) {
                    CarLifeManager.getInstance().sendKeyEvent(KEYCODE_OK);
                }
                break;
            //TODO BackKey
            default:
                LogUtil.info(TAG, "Got ignore keyCode: " + key);
                break;
        }
    }

    private void registerListener() {
        LogUtil.info(TAG, "registerListener function is called!");
        CarLifeManager.getInstance().setCarLifeManagerListener(new CarLifeManagerListener() {

            @Override
            public void onVideoInitDone() {

            }

            @Override
            public void onTelState(int state) {

            }

            @Override
            public void onModuleStateChanged(int module, int state) {
                LogUtil.info(TAG, "onModuleStateChanged module " + module + " state" + state
                    + " mIsMute:" + mIsMute);
                if (module == CARLIFE_MUSIC_MODULE_ID) {
                    if (state == MUSIC_STATUS_PLAY) {
                        isPlayingMusic = true;
                        if (mIsMute) {
                            if (mResourceManager != null) {
                                LogUtil.debug(TAG, "PCM music start play, request to unmute");
                                mResourceManager.resetInternalMuteState();
                                mResourceManager.requestChangeEntertainmentMute(MUTE_STATE_OFF);
                            }
                        }
                    } else if (state == MUSIC_STATUS_PAUSE) {
                        isPlayingMusic = false;
                    } else {
                        LogUtil.info(TAG, "error music status " + state);
                    }
                } else if (module == CARLIFE_NAVI_MODULE_ID) {
                    if (state == NAVI_STATUS_START) {
                        isInNavigation = true;
                    } else if (state == NAVI_STATUS_STOP) {
                        isInNavigation = false;
                    } else {
                        LogUtil.info(TAG, "error navi status " + state);
                    }
                } else if (module == CARLIFE_VR_MODULE_ID) {
                    if (state == VR_STATUS_RECORD_IDLE) {
                        mVrState = VR_STATUS_RECORD_IDLE;
                        if (mResourceManager != null) {
                            if (mIsVrRunningInScreenOff) {
                                mIsVrRunningInScreenOff = false;
                                LogUtil.debug(TAG, "onModuleStateChanged VR end in screenoff ");
                                mResourceManager.setDeviceMirroringRunning(false);
                            }
                        }
                    } else if (state == VR_STATUS_RECORD_RUNNING) {
                        mVrState = VR_STATUS_RECORD_RUNNING;
                        if (mResourceManager != null) {
                            if (mResourceManager.isInScreenOff()) {
                                LogUtil.debug(TAG, "onModuleStateChanged VR start in screenoff ");
                                mIsVrRunningInScreenOff = true;
                                mResourceManager.setDeviceMirroringRunning(true);
                            }
                        }
                    } else {
                        LogUtil.info(TAG, "error vr status " + state);
                    }
                } else {
                    LogUtil.info(TAG, "get unhandle module " + module + " state" + state);
                }
            }

            @Override
            public void onGoToDesktop() {
                LogUtil.info(TAG, "onGoToDesktop called");
                mResourceManager.requestVideoFocus(ResourceConst.VideoFocusRequest
                                                    .VIDEOFOCUS_REQUEST_NATIVE);
            }

            @Override
            public void onAppGoForeground() {
                carlifeCallback.onAppGoForeground();
            }

            @Override
            public void onAppGoBackground() {
                carlifeCallback.onAppGoBackground();
            }

            @Override
            public void onBtIdentifyResultInd(int status, String address) {
            }

            @Override
            public void onVideoDataCached() {
                LogUtil.debug(TAG, "onVideoDataCached");
                mResourceManager.requestVideoFocus(ResourceConst.VideoFocusRequest
                                                    .VIDEOFOCUS_REQUEST_VIDEO_DATA);
            }
        });

        CarLifeManager.getInstance().setConnectListener(new CarLifeConnectListener() {

            @Override
            public void onConnectSuccess() {
                LogUtil.info(TAG, "onConnectSuccess ");
                carlifeCallback.onConnectSuccess();
            }

            @Override
            public void onConnectFailure(int code) {
                LogUtil.info(TAG, "onConnectFailure " + code);
                stopCarLife();
                carlifeCallback.onConnectFailure(code);
            }

            @Override
            public void onConnectException(int code) {
                LogUtil.info(TAG, "onConnectException " + code);
                stopCarLife();
                carlifeCallback.onConnectException(code);
            }

            @Override
            public void onDisconnect() {

            }

            @Override
            public void onMdBtAddress(String mdBtAddr) {
                LogUtil.info(TAG, "onMdBtAddress mdBtAddr " + mdBtAddr);
                carlifeCallback.onMdBtAddress(mdBtAddr);
            }
        });
    }

    /**
     * sendVehicleGear.
     * @param gear gear info
     */
    public void sendVehicleGear(int gear) {
        CarLifeManager.getInstance().sendVehicleGear(gear);
    }

    /**
     * sendVehicleGps.
     *
     * @param locationInfo locationInfo
     */
    public void sendVehicleGps(LocationInfo locationInfo) {
        CarLifeManager.getInstance().sendVehicleGps(locationInfo);
    }

    /**
     * sendVehicleVelocity.
     * @param velocity velocity
     */
    public void sendVehicleVelocity(int velocity) {
        CarLifeManager.getInstance().sendVehicleVelocity(velocity);
    }

    /**
     * sendVehicleAcceleration.
     * @param accelerationX Horizontal-direction acceleration
     * @param accelerationY Horizontally vertical acceleration
     * @param accelerationZ Spatially vertical acceleration
     */
    public void sendVehicleAcceleration(
        float accelerationX,
        float accelerationY,
        float accelerationZ
    ) {
        CarLifeManager.getInstance().sendVehicleAcceleration(
            accelerationX,
            accelerationY,
            accelerationZ);
    }

    /**
     * sendVehicleGyroscope.
     * @param gyroType SINGLE_AXIS_GYRO = 1,THREE_AXIS_GYRO = 2;
     * @param gyroX
        The angle between the projection and the north direction of the HU in
        Y-axis horizontal plane
     * @param gyroY gyroY
     * @param gyroZ gyroZ
     */
    public void sendVehicleGyroscope(
        int gyroType,
        float gyroX,
        float gyroY,
        float gyroZ
    ) {
        CarLifeManager.getInstance().sendVehicleGyroscope(
            gyroType,
            gyroX,
            gyroY,
            gyroZ
        );
    }

    public void lunchMode(int mode) {
        CarLifeManager.getInstance().launchMode(mode);
    }

    public void audioFocusChange(int type, int focusChange) {
        CarLifeManager.getInstance().audioFocusChange(type, focusChange);
    }

    public void sendModuleControl(int moduleId, int statusId) {
        CarLifeManager.getInstance().sendModuleControl(moduleId, statusId);
    }

    /**
     * launch phone carlife app to foreground.
     */
    public void cmdGoToForeground() {
        if (isAndroidConnected) {
            CarLifeManager.getInstance().cmdGoToForeground();
        } else {
            CarLifeiPhone.getInstance().launchIosCarlife();
        }
    }

    /**
     * Bt Phone status change.
     *
     * @param address Bt phone address.
     * @param status Bt phone status.
     */
    public void onPhoneStatusChange(String address,
        BluetoothConst.BtPhoneStatus status) {
        LogUtil.info(TAG,"onPhoneStatusChange status is:" + status + " mVrState is:" + mVrState);
        mPhoneStatus = status;
        if (mVrState == VR_STATUS_RECORD_RUNNING
             && status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
            sendModuleControl(CARLIFE_VR_MODULE_ID, VR_STATUS_RECORD_IDLE);
        } else {
            LogUtil.info(TAG,"onPhoneStatusChange VR is idle do not send module control");
        }
    }

    /**
     * Get BT phone status.
     * @return BT phone status.
     */
    public BluetoothConst.BtPhoneStatus getPhoneStatus() {
        LogUtil.info(TAG, "getPhoneStatus mPhoneStatus is " + mPhoneStatus);
        return mPhoneStatus;
    }

    /**
     * Notify disconnect error code.
     *
     * @param errorCode error code.
     */
    public void notifyDisconnectErrorCode(StatusConst.ConnectErrorCode errorCode) {
        LogUtil.info(TAG,"notifyDisconnectErrorCode errorCode is:" + errorCode);
        CarLifeManager.getInstance().notifyDisconnectErrorCode(errorCode);
    }

    /**
     * set HU mute state.
     *
     * @param isMute Mute or not.
     */
    public void setMuteState(boolean isMute) {
        LogUtil.info(TAG,"setMuteState isMute:" + isMute);
        mIsMute = isMute;
    }
}
