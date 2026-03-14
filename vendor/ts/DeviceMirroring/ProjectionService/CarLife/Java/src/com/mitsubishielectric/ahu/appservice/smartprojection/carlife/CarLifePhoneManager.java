///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifePhoneManager.java
/// @brief   The manager of CarLife.
/// @details The manager of CarLife.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-10
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-10                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife;

import android.content.Context;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.os.SystemClock;
import android.bluetooth.BluetoothAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ConnectivityManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ConnectivityManager.CarLifeCallback;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.ProgressAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.MediaInfoAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.CarLifeAudioRsAdapter;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.Constant;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;

/**
 * The Manager of CarLifePhone.
 */
public class CarLifePhoneManager extends PhoneManager {

    private static final String TAG = "CarLifePhoneManager";
    private static DeviceMirrorConst.DeviceMirrorStatus mLinkStatus
        = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT;
    private static DeviceMirrorDevice mDevice = null;

    private static final int CONNECT_PROGRESS_10 = 10;
    private static final int CONNECT_PROGRESS_30 = 30;
    private static final int CONNECT_PROGRESS_40 = 40;
    private static final int CONNECT_PROGRESS_50 = 50;
    private static final int CONNECT_PROGRESS_60 = 60;

    //these code is for native media player
    private static final int KEYCODE_MEDIA_START = 0x0000001F;
    private static final int KEYCODE_MEDIA_STOP = 0x00000020;
    private static final int KEYCODE_MEDIA_NEXT_MD = 0x00000010;
    private static final int KEYCODE_MEDIA_PREVIOUS_MD = 0x0000000F;
    private static final long KEY_CALLBACK_DEBOUNCE_DELAY = 1000;
    private static final String MD_DEFAULT_BT_ADDRESS = "02:00:00:00:00:00";
    private long mLastKeyEventTime = 0;
    private boolean mIsRecIap2Init = false;
    private boolean mIsBackGround = false;
    private BluetoothController mBluetoothController = null;

    /**
     * The apple device id.
     */
    private static final int APPLE_DEVICE_ID = 0x05ac;

    @Override
    public void init(Context context) {
        super.init(context);
        LogUtil.info(TAG,"init");
        mBluetoothController = getBluetoothController();
        ProgressAdapter.getInstance().init(this);
    }

    /**
    * Init the CarLife.
    */
    public void initCarLife() {
        LogUtil.info(TAG, "initCarLife");
        mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE;
        ConnectivityManager.getInstance().init(getResourceManager(),
                                               mHardKeyManager,
                                               getVehicleDataProvider());
        ConnectivityManager.getInstance().setCarLifeCallback(new CarLifeCallback() {

            @Override
            public void onAppGoBackground() {
                LogUtil.info(TAG,"onAppGoBackground mIsBackGround: " + mIsBackGround);
                mIsBackGround = true;
                onAppBackgroundChanged();
            }

            @Override
            public void onAppGoForeground() {
                LogUtil.info(TAG,"onAppGoForeground mIsBackGround: " + mIsBackGround);
                if (mIsBackGround) {
                    mIsBackGround = false;
                    onAppForegroundChanged();
                }
            }

            @Override
            public void onConnectSuccess() {
                LogUtil.info(TAG, "onConnectSuccess ");
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
                onPhoneManagerStatusChanged(mDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED,
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                if (ResourceManager.getInstance().getClLastAudioFocusState()) {
                    LogUtil.debug(TAG, "Carlife connect success update metadata");
                    updateCarlifeMediaMetaData();
                }
            }

            @Override
            public void onConnectFailure(int errorCode) {
                LogUtil.info(TAG, "onConnectFailure ");
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                if (errorCode == Constant.PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5) {
                    onPhoneManagerStatusChanged(mDevice,
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                            DeviceMirrorConst.LinkErrorCode.PROTOCOL_NEGOTIATION_LOWER_THAN_ANDROID_5);
                } else {
                    onPhoneManagerStatusChanged(mDevice,
                            DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                            DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                }
                if (mDevice != null) {
                    int deviceId = mDevice.getUsbDevice().getVendorId();
                    if (deviceId == APPLE_DEVICE_ID) {
                        LogUtil.info(TAG, "onConnectException:onVehicleReqCloseIap2");
                        mDevice.setDeviceHandle(getDeviceHandle());
                        onVehicleReqCloseIap2(mDevice, DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE);
                    }
                }
                mDevice = null;
            }

            @Override
            public void onConnectException(int exception) {
                LogUtil.info(TAG, "onConnectException " + exception);
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR;
                MediaInfoAdapter.getInstance().clearMediaStateAndMetaData();
                onPhoneManagerStatusChanged(mDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_ERROR,
                        DeviceMirrorConst.LinkErrorCode.ERROR_VIDEO_DATA_TIMEOUT);
                if (mDevice != null) {
                    int deviceId = mDevice.getUsbDevice().getVendorId();
                    if (deviceId == APPLE_DEVICE_ID) {
                        LogUtil.info(TAG, "onConnectException:onVehicleReqCloseIap2");
                        mDevice.setDeviceHandle(getDeviceHandle());
                        onVehicleReqCloseIap2(mDevice, DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE);
                    }
                }
                mDevice = null;
            }

            @Override
            public void onDisconnect() {

            }

            @Override
            public void onMdBtAddress(String mdBtAddr) {
                LogUtil.info(TAG, "onMdBtAddress mdBtAddr " + mdBtAddr);
                new Thread() {
                    public void run() {
                        LogUtil.info(TAG, "onMdBtAddress thread mdBtAddr " + mdBtAddr);
                        boolean isVaildBtAddress = false;
                        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
                        if (mdBtAddr != null) {
                            isVaildBtAddress = bluetoothAdapter.checkBluetoothAddress(mdBtAddr.toUpperCase());
                            LogUtil.info(TAG, "onMdBtAddress isVaildBtAddress " + isVaildBtAddress);
                            if (mBluetoothController != null
                                    && !mdBtAddr.equals(MD_DEFAULT_BT_ADDRESS)
                                    && isVaildBtAddress) {
                                try {
                                    String deviceName =
                                        bluetoothAdapter.getRemoteDevice(mdBtAddr.toUpperCase()).getName();
                                    LogUtil.info(TAG,"onMdBtAddress deviceName:" + deviceName);
                                    mBluetoothController.onMergeDevice(deviceName, mdBtAddr);
                                } catch (IllegalArgumentException exception) {
                                    LogUtil.warning(TAG, "onMdBtAddress IllegalArgumentException");
                                }
                            }
                        }
                        String btAddr;
                        if (mDevice != null) {
                            btAddr = getBluetoothMacByDeviceId(mDevice.getDeviceId());
                        } else {
                            btAddr = null;
                            LogUtil.info(TAG, "onMdBtAddress mDevice is null");
                        }
                        LogUtil.info(TAG, "onMdBtAddress getBluetoothMacByDeviceId btAddr " + btAddr);
                        if (btAddr != null) {
                            disconnectBtDevicesByQuery(
                                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber(),
                                btAddr,
                                BluetoothController.DISCONNECT_BT_TYPE_A2DP);
                            return;
                        } else {
                            LogUtil.info(TAG, "onMdBtAddress getBluetoothMacByDeviceId btAddr is invalid!");
                        }

                        if (mdBtAddr != null && !mdBtAddr.equals(MD_DEFAULT_BT_ADDRESS) && isVaildBtAddress) {
                            disconnectBtDevicesByQuery(
                                DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE.toNumber(),
                                mdBtAddr.toUpperCase(),
                                BluetoothController.DISCONNECT_BT_TYPE_A2DP);
                        } else {
                            LogUtil.info(TAG, "onMdBtAddress mdBtAddr is invalid!");
                        }
                    }
                }.start();
            }

            @Override
            public void clearCarLifeLocalIpcMediaInfo() {
                clearLocalIpcMediaInfor();
            }
        });

    }

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own connection.
     *
     * @param device link device info.
     * @return connect state
     */
    @Override
    public DeviceMirrorConst.DeviceMirrorStatus connecting(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "connecting device:" + device + "mLinkStatus:" + mLinkStatus);
        mIsBackGround = false;
        if (mLinkStatus != DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING) {
            mIsRecIap2Init = false;
            ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_10);
            LogUtil.info(TAG, "start connecting type:" + device.getLinkType());
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
            mDevice = device;
            onPhoneManagerStatusChanged(device, mLinkStatus,
                                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType
                    .DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
                initCarLife();
                ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_30);
                int deviceId = device.getUsbDevice().getVendorId();
                LogUtil.info(TAG, "connecting deviceId " + deviceId);
                if (deviceId == APPLE_DEVICE_ID) {
                    LogUtil.info(TAG, "connecting onVehicleReqSetupIap2 Start");
                    onVehicleReqSetupIap2(device,
                        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE, false);
                    LogUtil.info(TAG, "connecting onVehicleReqSetupIap2 end");
                } else {
                    LogUtil.info(TAG, "connecting onVehicleReqAoaMode Start");
                    onVehicleReqAoaMode(device,
                        DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE);
                    LogUtil.info(TAG, "connecting onVehicleReqAoaMode end");
                }
                ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_40);

            }
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATING;
        } else {
            LogUtil.info(TAG, "mLinkStatus is LINK_STATUS_ACTIVATING");
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
        }
    }

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own disconnect.
     *
     * @param device link device info.
     * @return connect state
     */
    @Override
    public DeviceMirrorConst.DeviceMirrorStatus disconnecting(DeviceMirrorDevice device,
            StatusConst.ConnectErrorCode connectErrorCode) {
        LogUtil.verbose(TAG, "Start disconnect device info:" + device + "connectErrorCode:" + connectErrorCode);
        mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING;
        mDevice = null;
        ConnectivityManager.getInstance().notifyDisconnectErrorCode(connectErrorCode);
        MediaInfoAdapter.getInstance().clearMediaStateAndMetaData();
        ConnectivityManager.getInstance().stopCarLife();
        int deviceId = device.getUsbDevice().getVendorId();
        if (deviceId == APPLE_DEVICE_ID) {
            LogUtil.info(TAG, "onVehicleReqCloseIap2");
            device.setDeviceHandle(getDeviceHandle());
            onVehicleReqCloseIap2(device, DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE);
        }

        DeviceMirrorConst.DeviceMirrorStatus status = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT;
        if (connectErrorCode == StatusConst.ConnectErrorCode.AOA_TIMEOUT_WITH_USB
            || connectErrorCode == StatusConst.ConnectErrorCode.WIRE_CONNECT_TIMEOUT) {
            status = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
        } else {
            status = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
            mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
        }
        onPhoneManagerStatusChanged(device, status, DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
        return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE;
    }

    /**
      * This method is used by CarLife.
      * Notifi CarLife the status of Aoa switch.
      *
      * @param aoaStatus StatusConst.AoaStatus value.
      * @param linkDevice link device info.
      */
    @Override
    public void notifyAoaSwitchResult(StatusConst.AoaStatus aoaStatus,
                                    DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "notifyAoaSwitchResult"
                     + " aoaStatus:" + aoaStatus
                     + " linkDevice:" + linkDevice);
        if (linkDevice == null) {
            LogUtil.error(TAG, "notifyAoaSwitchResult linkDevice is null");
            return;
        }
        if (aoaStatus == StatusConst.AoaStatus.AOA_STATUS_SUCCESS) {
            ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_50);
            int linkType = linkDevice.getLinkType();
            LogUtil.info(TAG, "notifyAoaSwitchResult linkType:" + linkType);
            if (linkType == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE.ordinal()) {
                LogUtil.info(TAG, "begin read from wire android linkDevice");
                ConnectivityManager.getInstance().startCarLife(mContext,
                        linkDevice.getUsbDevice());
                // notifyConnectResult(DEVICE_CONNECTED_SUCCESS);
            } else {
                LogUtil.info(TAG, "linkType is not DEVICE_MIRROR_TYPE_WIRE");
            }
        } else {
            LogUtil.info(TAG, "AOA change failed aoaStatus:" + aoaStatus);
        }
    }

    /**
     * Bt Phone status change.
     *
     * @param address Bt phone address.
     * @param status Bt phone status.
     */
    @Override
    public void onPhoneStatusChange(String address,
        BluetoothConst.BtPhoneStatus status) {
        ConnectivityManager.getInstance().onPhoneStatusChange(address, status);
    }

    /**
     * Hu request show video.
     * @param linkDevice link device info.
     * @return show state.
     */
    @Override
    public int show(DeviceMirrorDevice linkDevice, DeviceMirrorConst.ShowMode showMode,
                    SurfaceData surfaceData) {
        LogUtil.info(TAG, "showVideo surface :" + surfaceData.getSurface()
                     + " Width:" + surfaceData.getWidth()
                     + " Height:" + surfaceData.getHeight()
                     + " mLinkStatus:" + mLinkStatus);
        if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED) {
            ConnectivityManager.getInstance().show(surfaceData.getSurface(),
                                                surfaceData.getWidth(),
                                                surfaceData.getHeight());
        } else {
            LogUtil.info(TAG, "Do not show case not connected");
        }
        return 0;
    }

    /**
     * Hu request hide video.
     * @param linkDevice link device info.
     * @return hide state.
     */
    @Override
    public int hide(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "hide:" + linkDevice);
        ConnectivityManager.getInstance().hide();
        return 0;
    }

    /**
     * notify surface destoryed.
     */
    @Override
    public void notifySurfaceDestoryed() {
        LogUtil.info(TAG, "Suface is destoryed");
        ConnectivityManager.getInstance().hide();
    }

    @Override
    public void screenTouchEvent(MotionEvent event) {
        //ad for tst
        // int touchX = (int)event.getX();
        // int touchY = (int)event.getY();
        // if(touchX > 1180 && touchY < 100){
        //     LogUtil.info(TAG, "tst code in screenTouchEvent " + touchX + " " + touchY);
        //     // next();
        //     // previous();
        //     // play();
        //     // pause();
        //     ProjectionMediaMetadata metadata = getMediaMetadata();
        //     if(metadata == null){
        //         LogUtil.info(TAG, "metadata == null");
        //     }else{
        //         LogUtil.info(TAG, "getSong " + metadata.getSong());
        //         LogUtil.info(TAG, "getAlbum " + metadata.getAlbum());
        //         LogUtil.info(TAG, "getArtist " + metadata.getArtist());
        //         LogUtil.info(TAG, "getDurationSeconds " + metadata.getDurationSeconds());
        //         LogUtil.info(TAG, "getArtworkPath " + metadata.getArtworkPath());
        //         if (metadata.getAlbumArt() == null) {
        //             LogUtil.info(TAG, "getAlbumArt() is null");
        //         } else {
        //             LogUtil.info(TAG, "getAlbumArt().length " + metadata.getAlbumArt().length);
        //         }
        //         LogUtil.info(TAG, "getComposer " + metadata.getComposer());
        //         LogUtil.info(TAG, "getGenrel " + metadata.getGenrel());
        //         LogUtil.info(TAG, "getYear " + metadata.getYear());
        //         LogUtil.info(TAG, "getTrackNumber " + metadata.getTrackNumber());
        //         LogUtil.info(TAG, "getTotalTracks " + metadata.getTotalTracks());
        //         LogUtil.info(TAG, "getShuffleMode " + metadata.getShuffleMode());
        //         LogUtil.info(TAG, "getRepeatMode " + metadata.getRepeatMode());
        //     }
        // }
        //ad end
        ConnectivityManager.getInstance().screenTouchEvent(event);
    }

    @Override
    public void hardKeyEvent(KeyEvent event) {

    }

    @Override
    public void notifyIap2Result(int transportMode, int event, int result) {
        LogUtil.info(TAG, "notifyIap2Result "
                        + " transportMode:" + transportMode
                        + " event:" + event
                        + " result:" + result);
        if (IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_INIT_STATUS == event
                && IpodIapConst.IapInitStatus.IAP_INIT_OK == result) {
            if (mIsRecIap2Init) {
                LogUtil.info(TAG, "notifyIap2Result already call startCarlife!");
                return;
            }
            mIsRecIap2Init = true;
            ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_60);
            LogUtil.info(TAG, "begin read from wire iPhone linkDevice");
            ConnectivityManager.getInstance().setDeviceHandle(getDeviceHandle());
            boolean started = ConnectivityManager.getInstance().startCarLife(mContext);
            LogUtil.info(TAG, "started is " + started);
            if (started) {
                // notifyConnectResult(DEVICE_CONNECTED_SUCCESS);
            } else {
                mLinkStatus = DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
                onVehicleReqCloseIap2(mDevice, DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE);
                onPhoneManagerStatusChanged(mDevice,
                                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                                    DeviceMirrorConst.LinkErrorCode.ERROR_LAUNCH_CARLIFE_APP_FAILURE);
                mDevice = null;
            }
        } else {
            LogUtil.info(TAG, "notifyIap2Result result is " + result
                        + " event is " + event + " do nothing");
        }

    }

    @Override
    public void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode) {
        LogUtil.verbose(TAG, "showMirrorHmi mode is :" + mode + "mLinkStatus is " + mLinkStatus);
        if (mLinkStatus == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED) {
            boolean isInNavigation = ConnectivityManager.getInstance().isInNavigation();
            boolean hasMediaFocus = ConnectivityManager.getInstance().hasMediaFocus();
            LogUtil.info(TAG, "isInNavigation " + isInNavigation + " hasMediaFocus " + hasMediaFocus);
            if (isInNavigation == false && hasMediaFocus == false) {
                ConnectivityManager.getInstance().lunchMode(ConnectivityManager.LAUNCH_MODE_NORMAL);
                LogUtil.info(TAG, "LAUNCH_MODE_NORMAL");
            } else if (hasMediaFocus == true) {
                ConnectivityManager.getInstance().lunchMode(ConnectivityManager.LAUNCH_MODE_MUSIC);
                LogUtil.info(TAG, "LAUNCH_MODE_MUSIC");
            } else if (isInNavigation == true && hasMediaFocus == false) {
                ConnectivityManager.getInstance().lunchMode(ConnectivityManager.LAUNCH_MODE_MAP);
                LogUtil.info(TAG, "LAUNCH_MODE_MAP");
            }
        }
    }

    /**
     * The method of getting metadata from Android Auto or CarPlay.
     *
     * @return ProjectionMediaMetadata metadata of Android Auto, CarPlay.
     */
    @Override
    public ProjectionMediaMetadata getMediaMetadata() {
        // LogUtil.info(TAG, "getMediaMetadata");
        return MediaInfoAdapter.getInstance().getMediaMetadata();
    }

    /**
     * The method of update media meta data.
     *
     */
    @Override
    public void updateMediaMetaData() {
        LogUtil.info(TAG, "updateMediaMetaData");
        updateCarlifeMediaMetaData();
    }

    /**
     * The method of update phone data.
     *
     */
    @Override
    public void updatePhoneDataInFull() {
    }

    @Override
    public void playOrPause() {
        LogUtil.info(TAG, "playOrPause not support");
    }

    @Override
    public void play() {
        LogUtil.info(TAG, "play");
        ConnectivityManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_START);
    }

    @Override
    public void pause() {
        LogUtil.info(TAG, "pause");
        ConnectivityManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_STOP);
    }

    @Override
    public void next() {
        long now = SystemClock.uptimeMillis();
        if (now < (mLastKeyEventTime + KEY_CALLBACK_DEBOUNCE_DELAY)) {
            LogUtil.info(TAG, "Ignore operation due to sendNextKey in 1000ms");
            return;
        }
        mLastKeyEventTime = now;
        LogUtil.info(TAG, "next");
        ConnectivityManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_NEXT_MD);
    }

    @Override
    public void previous() {
        long now = SystemClock.uptimeMillis();
        if (now < (mLastKeyEventTime + KEY_CALLBACK_DEBOUNCE_DELAY)) {
            LogUtil.info(TAG, "Ignore operation due to sendPreviousKey in 1000ms");
            return;
        }
        mLastKeyEventTime = now;
        LogUtil.info(TAG, "previous");
        ConnectivityManager.getInstance().sendKeyEvent(KEYCODE_MEDIA_PREVIOUS_MD);
    }

    @Override
    public int getMusicStatus() {
        int musicStatus = DeviceMirrorConst.MusicStatus.MUSIC_STATUS_NOT_START.ordinal();
        musicStatus = MediaInfoAdapter.getInstance().getMediaPlayStatus();
        LogUtil.info(TAG, "getMusicStatus musicStatus : " + musicStatus);
        return musicStatus;
    }


    /**
     * Get CarPlay Connect Type.
     *
     * @return current carplay connect type.
     */
    @Override
    public int getCarPlayConnectType() {
        return DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_NULL
            .ordinal();
    }
    
    @Override
    public void fastForward() {
        LogUtil.info(TAG, "fastForward not support");
    }

    @Override
    public void fastRewind() {
        LogUtil.info(TAG, "fastRewind not support");
    }

    @Override
    public void changeShuffle() {
        LogUtil.info(TAG, "changeShuffle not support");
    }

    @Override
    public void changeRepeat() {
        LogUtil.info(TAG, "changeRepeat not support");
    }

    public void updateProgress(int progress) {
        notifyCarLifeProgressChange(progress);
    }

    /**
     * getShuffleMode.
     */
    @Override
    public int getShuffleMode() {
        LogUtil.info(TAG, "getShuffleMode not support");
        return -1;
    }

    /**
     * getRepeatMode.
     */
    @Override
    public int getRepeatMode() {
        LogUtil.info(TAG, "getRepeatMode not support");
        return -1;
    }

    /**
     * stopFastForwardOrRewind. Using to stop ff and fr.
     */
    @Override
    public void stopFastForwardOrRewind() {
        LogUtil.info(TAG, "stopFastForwardOrRewind not support");
    }

    /**
     * Callback when the roleSwitch failed.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchFailed(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onRoleSwitchFailed ");
        notifyConnectResult(DEVICE_CONNECTED_FAIL);
    }

    /**
     * The method of update media meta data.
     *
     */
    public void updateCarlifeMediaMetaData() {
        LogUtil.info(TAG, "updateCarlifeMediaMetaData!");
        CarLifeAudioRsAdapter.getInstance().updateCarlifeMediaMetaData();
    }

    /**
     * send cmd app go to foreground.
     */
    @Override
    public void launchApp() {
        ConnectivityManager.getInstance().cmdGoToForeground();
    }
}
