/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapManager.java
/// @brief    AapManager.
/// @details  AapManager.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap;

import java.util.List;

import android.content.Context;
import android.view.MotionEvent;
import android.view.KeyEvent;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.MobileDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManager;

public final class AapPhoneManager extends PhoneManager {
    private static final String TAG = AapPhoneManager.class.getSimpleName();

    private AapController mAapController = null;

    public AapPhoneManager() {
        mAapController = AapController.getInstance();
    }

    /**
     * Init the Aap.
     * @param context.
     */
    @Override
    public void init(Context context) {
        super.init(context);
        mAapController.setContext(mContext);
        mAapController.init(getVehicleDataProvider(),
            getResourceManager(),
            getBluetoothController(),
            mHardKeyManager);
        registerStatusChangeListener();
    }

    @Override
    public void cancelConnect(DeviceMirrorDevice device) {
        LogUtil.info(TAG,"cancelConnect device:" + device);
        if (mAapController != null) {
            mAapController.cancelConnect(device);
        }
    }

    /**
     * Hu request show video.
     * @param linkDevice link device info.
     * @return show state.
     */
    @Override
    public int show(DeviceMirrorDevice linkDevice, DeviceMirrorConst.ShowMode showMode,
                             SurfaceData surfaceData) {
        LogUtil.info(TAG,"showVideo surface :" + surfaceData.getSurface()
            + " Width:" + surfaceData.getWidth()
            + " Height:" + surfaceData.getHeight());
        if (mAapController != null) {
            mAapController.show(linkDevice, showMode, surfaceData);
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
        LogUtil.info(TAG,"hide video is invoke~");
        if (mAapController != null) {
            mAapController.hide(linkDevice);
        }
        return 0;
    }

    /**
     * Hu send toch event.
     * @param event touch motionevnet.
     */
    @Override
    public void screenTouchEvent(MotionEvent event) {
        if (mAapController != null) {
            mAapController.screenTouchEvent(event);
        }
    }

    /**
     * Hu send  hardkey event.
     * @param event keyevent.
     */
    @Override
    public void hardKeyEvent(KeyEvent event) {

    }

    /**
     * Hu finish setup wifi channel.
     * @param wifiConnectInfo.
     */
    @Override
    public void notifiWifiChannelSetupFinish(WifiConnectInfo wifiConnectInfo,
        boolean isSuccess) {
        if (mAapController != null) {
            mAapController.notifiWifiChannelSetupFinish(wifiConnectInfo, isSuccess);
        }
    }

    /**
     * CMS call start wireless AA.
     * @param device.
     */
    @Override
    public void notifyMdWirelessAaStart(DeviceMirrorDevice device) {
        if (mAapController != null) {
            mAapController.notifyMdWirelessAaStart(device);
        }
    }

    /**
     * Update wifi AP info when it's changed.
     */
    @Override
    public void updateWifiApInfo(WifiConnectInfo wifiConnectInfo) {
        if (mAapController != null) {
            mAapController.updateWifiApInfo(wifiConnectInfo);
        }
    }

    @Override
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        LogUtil.verbose(TAG, "updateWirelessSocket socket: " + bluetoothSocket);
        if (mAapController != null) {
            mAapController.updateWirelessSocket(bluetoothSocket);
        }
    }

    @Override
    public void updateWirelessDevice(DeviceMirrorDevice linkDevice) {
        LogUtil.verbose(TAG, "updateWirelessDevice linkDevice: " + linkDevice);
        if (mAapController != null) {
            mAapController.updateWirelessDevice(linkDevice);
        }
    }

    @Override
    public void connectWirelessDelay(BluetoothSocket bluetoothSocket,
        DeviceMirrorDevice linkDevice) {
        if (mAapController != null) {
            mAapController.connectWirelessDelay(bluetoothSocket, linkDevice);
        }
    }

    @Override
    public boolean checkSupportAapWireless(BluetoothSocket bluetoothSocket,
        final DeviceMirrorDevice linkDevice) {
        if (mAapController != null) {
            return mAapController.checkSupportAapWireless(bluetoothSocket, linkDevice);
        }
        return false;
    }

    /**
      * This method is notify Bt Discovery Finished.
      *
      */
    @Override
    public void notifyBtDiscoveryFinished() {
        LogUtil.info(TAG, "notifyBtDiscoveryFinished is invoke!");
    }

    /**
      * This method is notify Bt phone state.
      *
      */
    @Override
    public void notifyPhoneCallState(boolean callstate) {
        LogUtil.info(TAG, "notifyPhoneCallState is invoke!");
        if (mAapController != null) {
            mAapController.notifyPhoneCallState(callstate);
        }
    }

    /**
      * This method is only used by Aap.
      * Notifi Android Auto the status of Aoa switch.
      *
      * @param aoaStatus StatusConst.AoaStatus value.
      */
    @Override
    public void notifyAoaSwitchResult(StatusConst.AoaStatus aoaStatus,
        DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG,"notifyAoaSwitchResult state:" + aoaStatus
            + " device: " + linkDevice);
        if (mAapController != null) {
            mAapController.notifyAoaSwitchResult(aoaStatus, linkDevice);
        }
    }

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own connection.
     *
     * @param device link device info.
     * @return connect state
     */
    @Override
    public DeviceMirrorConst.DeviceMirrorStatus connecting(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "Start connect with device:" + device);
        if (mAapController != null) {
            return mAapController.connecting(device);
        }
        return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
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
        LogUtil.verbose(TAG, "disconnecting device: " + device);
        if (mAapController != null) {
            return mAapController.disconnecting(device);
        }
        return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_AVAILABLE;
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


    /**
     * This method is only used by Aap.
     * ims Phone status change.
     *
     * @param status ims phone status.
     */
    @Override
    public void onImsPhoneCallState(BluetoothConst.BtPhoneStatus status) {
        LogUtil.verbose(TAG,"onImsPhoneCallState is invoke status:" + status);
        if (mAapController != null) {
            mAapController.onImsPhoneCallState(status);
        }
    }

    /**
     * This method is only used by Aap.
     * Bt Phone status change.
     *
     * @param status Bt phone status.
     */
    @Override
    public void onPhoneStatusChange(String address,
        BluetoothConst.BtPhoneStatus status) {
        if (mAapController != null) {
            mAapController.onPhoneStatusChange(address, status);
        }
    }

    /**
     * This method is only used by Aap.
     * Bt pair request with address and pinCode.
     *
     * @param address The phone device address.
     * @param pinCode The phone device pin code.
     */
    @Override
    public boolean onPairRequest(String address, String pinCode) {
        LogUtil.verbose(TAG,"onPairRequest is invoke address:" + address
            + " pinCode: " + pinCode);
        if (mAapController != null) {
            return mAapController.onPairRequest(address, pinCode);
        }
        return false;
    }

    /**
     * The method of getting metadata from Android Auto or CarPlay.
     *
     * @return ProjectionMediaMetadata metadata of Android Auto, CarPlay.
     */
    @Override
    public ProjectionMediaMetadata getMediaMetadata() {
        if (mAapController != null) {
            return mAapController.getMediaMetadata();
        }
        return null;
    }

    /**
     * The method of update media meta data.
     *
     */
    @Override
    public void updateMediaMetaData() {
        if (mAapController != null) {
            mAapController.updateMediaMetaData();
        }
    }

    /**
     * The method of update phone data.
     *
     */
    @Override
    public void updatePhoneDataInFull() {
    }

    /**
     * This method is only used by Aap.
     * Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    @Override
    public void onProfileChange(String address,
                                String profile, BluetoothConst.ProfileStatus status) {
        LogUtil.verbose(TAG,"onProfileChange is invoke address:" + address
            + " profile: " + profile + " ProfileStatus: " + status);
        if (mAapController != null) {
            mAapController.onProfileChange(address, profile, status);
        }
    }


    @Override
    public void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode) {
        LogUtil.verbose(TAG, "showMirrorHmi mode is :" + mode);
        if (mAapController != null) {
            mAapController.showMirrorHmi(mode);
        }
    }

    @Override
    public void next() {
        LogUtil.info(TAG, "next");
        if (mAapController != null) {
            mAapController.next();
        }
    }

    @Override
    public void previous() {
        LogUtil.info(TAG, "previous");
        if (mAapController != null) {
            mAapController.previous();
        }
    }

    @Override
    public void playOrPause() {
        LogUtil.info(TAG, "playOrPause not support");
    }

    @Override
    public int getMusicStatus() {
        LogUtil.info(TAG, "getMusicStatus");
        if (mAapController != null) {
            return mAapController.getMusicStatus();
        }
        return DeviceMirrorConst.MusicStatus
                .MUSIC_STATUS_NOT_START.ordinal();
    }

    @Override
    public void play() {
        LogUtil.info(TAG, "play");
        if (mAapController != null) {
            mAapController.play();
        }
    }

    @Override
    public void pause() {
        LogUtil.info(TAG, "pause");
        if (mAapController != null) {
            mAapController.pause();
        }
    }

    @Override
    public void onBluetoothBondStateChanged(int state, BluetoothDevice device) {
        LogUtil.info(TAG, "onBluetoothBondStateChanged state:" + state + " bt device:" + device);
        if (mAapController != null) {
            mAapController.onBluetoothBondStateChanged(state, device);
        }
    }

    @Override
    public void fastForward() {

    }

    @Override
    public void fastRewind() {

    }

    @Override
    public void stopFastForwardOrRewind() {
        LogUtil.info(TAG, "stopFastForwardOrRewind");
    }

    @Override
    public void changeShuffle() {
        LogUtil.info(TAG, "changeShuffle");
    }

    @Override
    public int getShuffleMode() {
        LogUtil.info(TAG, "getShuffleMode");
        return -1;
    }

    @Override
    public void changeRepeat() {
        LogUtil.info(TAG, "changeRepeat");
    }

    @Override
    public int getRepeatMode() {
        LogUtil.info(TAG, "getRepeatMode");
        return -1;
    }

    /**
     * notify surface destoryed.
     */
    @Override
    public void notifySurfaceDestoryed() {
        LogUtil.info(TAG, "Suface is destoryed");
        if (mAapController != null) {
            mAapController.notifySurfaceDestoryed();
        }
    }

    @Override
    public boolean getFinishBroadcastFlag() {
        boolean result = false;
        if (mAapController != null) {
            result = mAapController.getFinishBroadcastFlag();
        }
        return result;
    }

    /**
     * Register status chanage listener.
     */
    public void registerStatusChangeListener() {
        if (mAapController != null) {
            mAapController.registerStatusChangeListener(
                new AapController.StatusChangeListener() {
                    @Override
                    public void onPhoneManagerStatusChanged(DeviceMirrorDevice linkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                        DeviceMirrorConst.LinkErrorCode errorCode) {
                        AapPhoneManager.this.onPhoneManagerStatusChanged(linkDevice, linkStatus, errorCode);
                    }

                    @Override
                    public void onPhoneManagerBatteryStatusNotification(
                        int batteryLevel,int timeRemainingS, boolean batteryCritical) {
                        AapPhoneManager.this.onPhoneManagerBatteryStatusNotification(batteryLevel,
                            timeRemainingS, batteryCritical);
                    }

                    @Override
                    public void  onPhoneManagerSetupWifiAp(DeviceMirrorDevice linkDevice,
                        boolean isMdRequest) {
                        AapPhoneManager.this.onPhoneManagerSetupWifiAp(linkDevice, isMdRequest);
                    }

                    @Override
                    public void  onPhoneManagerPoorWirelessNetworkConnectivity() {
                        AapPhoneManager.this.onPhoneManagerPoorWirelessNetworkConnectivity();
                    }

                    @Override
                    public void  onPhoneManagerNotSupportAa(DeviceMirrorDevice linkDevice) {
                        AapPhoneManager.this.onPhoneManagerNotSupportAa(linkDevice);
                    }

                    @Override
                    public void onVehicleReqAoaMode(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                        .DeviceMirrorMode linkMode) {
                        AapPhoneManager.this.onVehicleReqAoaMode(linkDevice, linkMode);
                    }

                    @Override
                    public void onVehicleReqRfcommDisconnect(DeviceMirrorDevice linkDevice) {
                        AapPhoneManager.this.onVehicleReqRfcommDisconnect(linkDevice);
                    }

                    @Override
                    public void onVehicleReqResetUsb(DeviceMirrorDevice linkDevice, DeviceMirrorConst
                        .DeviceMirrorMode linkMode) {
                        AapPhoneManager.this.onVehicleReqResetUsb(linkDevice, linkMode);
                    }

                    @Override
                    public void notifiSupportAapWirelessResult(DeviceMirrorDevice linkDevice,
                        boolean support, String seriNum) {
                        AapPhoneManager.this.notifiSupportAapWirelessResult(linkDevice, support, seriNum);
                    }

                    @Override
                    public int[] getSupportedWiFiChannels(int mode) {
                        return AapPhoneManager.this.getSupportedWiFiChannels(mode);
                    }

                    @Override
                    public boolean isHuBusy() {
                        return AapPhoneManager.this.isHuBusy();
                    }

                    @Override
                    public void sentAaTbtInfo(int infoCode, String textInformation, int[] turnByTurnInformation) {
                        // notifyAaNavigationTurnByTurn(infoCode, textInformation, turnByTurnInformation);
                    }

                    @Override
                    public void notifyMdRequestWifiStart(DeviceMirrorDevice mirrorDevice, boolean isTimeout) {
                        AapPhoneManager.this.notifyMdRequestWifiStart(mirrorDevice, isTimeout);
                    }

                    public void clearAaLocalIpcMediaInfo() {
                        AapPhoneManager.this.clearLocalIpcMediaInfor();
                    }

                    public String getStartRequestReason(int deviceId) {
                        return AapPhoneManager.this.getStartRequestReason(deviceId);
                    }

                    public boolean getSensorIsAvailable(int sensorFeatureId) {
                        return AapPhoneManager.this.getSensorIsAvailable(sensorFeatureId);
                    }
                });
        }
    }
}
