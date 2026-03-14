///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PhoneManager.java
/// @brief   The abstract class for Android Auto and CarPlay.
/// @details The abstract class for Android Auto and CarPlay which will extend it.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;


import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.MotionEvent;
import android.net.wifi.WifiConfiguration;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.SurfaceData;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.RecentListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.FavoriteListItem;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.SubDisplayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.hardkey.HardKeyManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt.DecryptKeyManager;
import com.mitsubishielectric.ahu.efw.lib.cms.BluetoothOobInfo;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneStatus;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.PhoneData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.CallListItem;

import java.util.List;
import java.util.Vector;

/**
 * The abstract class for Android Auto and CarPlay
 * which will extend it.
 */
public abstract class PhoneManager {

    /**
     * Device connection result : success.
     */
    protected static final int DEVICE_CONNECTED_SUCCESS = 0;
    /**
     * Device connection result : fail.
     */
    protected static final int DEVICE_CONNECTED_FAIL = 1;

    /**
     * TAG.
     */
    private static final String TAG = "PhoneManager";

    /**
     * The context object.
     */
    protected Context mContext;
    /**
     * The list of PhoneManagerListener.
     */
    private List<PhoneManagerListener> mPhoneManagerListenerList;
    /**
     * The list of VehicleController.
     */
    private List<VehicleController> mVehicleControllerList;

    /**
     * Link Device.
     */
    protected DeviceMirrorDevice mLinkDevice = null;

    /**
     * The device is currently connected.(If and only if there is only one at most.)
     */
    protected DeviceMirrorDevice mCurLinkDevice = null;

    /**
     * ResourceManager : communicate with audio system and video system.
     */
    private ResourceManager mResourceManager = null;

    /**
     * ExternalKeyProvider : communicate with external input key.
     */
    protected HardKeyManager mHardKeyManager = null;

    /**
     * Device Handle.
     */
    protected int mDeviceHandle = -1 ;

    /**
     * DecryptKeyManager : decrypt key for AA.
     */
    protected DecryptKeyManager mDecryptKeyManager = null;

    /**
     * The init method.
     *
     * @param context Context object.
     */
    public void init(Context context) {
        this.mContext = context;
        LogUtil.info(TAG, "init context:" + mContext);
        mPhoneManagerListenerList = new Vector<PhoneManagerListener>();
        mVehicleControllerList = new Vector<VehicleController>();
    }

    /**
     * Create instance of member variables.
     */
    public void createParamInstance(Context context) {
        this.mContext = context;
        mDecryptKeyManager = DecryptKeyManager.getInstance(context);
        mResourceManager = ResourceManager.getInstance();
        mHardKeyManager = HardKeyManager.getInstance(context);
        getVehicleDataProvider();
    }

    /**
     * The deinit method.
     *
     */
    public void deInit() {

    }

    /**
     * The method of add PhoneManagerListener.
     *
     * @param phoneManagerListener The listener will be added.
     */
    public void addPhoneManagerListener(PhoneManagerListener phoneManagerListener) {
        if (mPhoneManagerListenerList != null && phoneManagerListener != null) {
            mPhoneManagerListenerList.add(phoneManagerListener);
        }
    }

    /**
     * The method of remove PhoneManagerListener.
     *
     * @param phoneManagerListener The listener will be removed.
     */
    public void removePhoneManagerListener(PhoneManagerListener phoneManagerListener) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()
                && phoneManagerListener != null && mPhoneManagerListenerList
                .contains(phoneManagerListener)) {
            mPhoneManagerListenerList.remove(phoneManagerListener);
        }
    }

    /**
     * The method of device status changed.
     *
     * @param linkDevice The device which is status changed.
     * @param linkStatus The link status of device.
     */
    protected void onPhoneManagerStatusChanged(DeviceMirrorDevice linkDevice,
                                               DeviceMirrorConst.DeviceMirrorStatus linkStatus,
                                               DeviceMirrorConst.LinkErrorCode errorCode) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.onStatusChanged(linkDevice, linkStatus, errorCode);
                }
            }
        }
    }

    /**
     * The method of device setup wifi ap.
     *
     */
    protected void onPhoneManagerSetupWifiAp(DeviceMirrorDevice linkDevice,
        boolean isMdRequest) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.nofityCreateWifiAp(linkDevice, isMdRequest);
                }
            }
        }
    }

    /**
     * The callback of battery level change.
     *
     * @param batteryLevel Battery level.
     * @param timeRemainingS Time Remainings/
     * @param batteryCritical Battery critical.
     */
    protected void onPhoneManagerBatteryStatusNotification(
            int batteryLevel,int timeRemainingS, boolean batteryCritical) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.onBatteryStatusNotification(
                            batteryLevel, timeRemainingS,batteryCritical);
                }
            }
        }
    }

    /**
     * The poor wirless network callback.
     */
    protected void onPhoneManagerPoorWirelessNetworkConnectivity() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.onPoorWirelessNetworkConnectivity();
                }
            }
        }
    }

    /**
     * The device is not support aa.
     */
    protected void onPhoneManagerNotSupportAa(DeviceMirrorDevice linkDevice) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.onNotSupportAa(linkDevice);
                }
            }
        }
    }

    /**
     * Aap notifi LinkController whether support Android Auto wireless.
     *
     * @param linkDevice The remote device.
     * @param support true: support ,false:not support.
     * @param seriNum  usb seriNum.
     */
    protected void notifiSupportAapWirelessResult(DeviceMirrorDevice linkDevice, boolean support,
                                                  String seriNum) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifySupportAapWireless(linkDevice, support, seriNum);
                }
            }
        }
    }

    /**
     * The method of add Vehicle controller.
     *
     * @param vehicleController The listener will be added.
     */
    public void addVehileControllerListener(VehicleController vehicleController) {
        LogUtil.info(TAG, "addVehileControllerListener :" + vehicleController
                + " | mVehicleControllerList:" + mVehicleControllerList);
        if (mVehicleControllerList != null && vehicleController != null) {
            mVehicleControllerList.add(vehicleController);
        }
    }

    /**
     * The method of remove Vehicle controller.
     *
     * @param vehicleController The listener will be removed.
     */
    public void removeVehileControllerListener(VehicleController vehicleController) {
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()
                && vehicleController != null
                && mVehicleControllerList.contains(vehicleController)) {
            mVehicleControllerList.remove(vehicleController);
        }
    }

    /**
     * The request of switch AOA mode.
     *
     * @param linkDevice The device will be switch AOA mode.
     * @param linkMode   The mode of connection.
     */
    protected void onVehicleReqAoaMode(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode) {
        LogUtil.info("aoa", "onVehicleReqAoaMode1: " + mVehicleControllerList);
        if (mVehicleControllerList != null) {
            LogUtil.info("aoa", "onVehicleReqAoaMode2: " + mVehicleControllerList.isEmpty());
        }
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()) {
            LogUtil.info("aoa", "onVehicleReqAoaMode:" + mVehicleControllerList.size());
            for (VehicleController vehicleController : mVehicleControllerList) {
                if (vehicleController != null) {
                    vehicleController.reqAoaMode(linkDevice, linkMode);
                }
            }
        }
    }

    /**
     * The request of setup IAP2.
     *
     * @param linkDevice The device will be setup IAP2.
     * @param linkMode   The mode of connection.
     */
    protected boolean onVehicleReqSetupIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode, boolean isAutoReConnect) {
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()) {
            for (VehicleController vehicleController : mVehicleControllerList) {
                if (vehicleController != null) {
                    return vehicleController.reqSetupIap2(linkDevice, linkMode, isAutoReConnect);
                }
            }
        }
        return false;
    }

    /**
     * set Usb device handle.
     * @param usbHandle device handle.
     */
    public void setUsbInitHandle(int usbHandle) {
    }

    /**
     * getInitHandle.
     * @param transportMode transport mode.
     */
    public int getInitHandle(int transportMode) {
        return 0;
    }

    /**
     * The request of close IAP2.
     *
     * @param linkDevice The device will be closed IAP2.
     * @param linkMode   The mode of connection.
     */
    protected void onVehicleReqCloseIap2(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode) {
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()) {
            for (VehicleController vehicleController : mVehicleControllerList) {
                if (vehicleController != null) {
                    vehicleController.reqCloseIap2(linkDevice, linkMode);
                }
            }
        }
    }

    /**
     * The request of reset usb device.
     *
     * @param linkDevice The device which will be reset.
     * @param linkMode   The mode of connection.
     */
    protected void onVehicleReqResetUsb(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode) {
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()) {
            for (VehicleController vehicleController : mVehicleControllerList) {
                if (vehicleController != null) {
                    vehicleController.reqResetUsb(linkDevice, linkMode);
                }
            }
        }
    }

    /**
     * The request of reset usb device.
     *
     * @param linkDevice The device which will be reset.
     * @param linkMode   The mode of connection.
     */
    protected void onVehicleRoleUsbToHost(DeviceMirrorDevice linkDevice, DeviceMirrorConst
            .DeviceMirrorMode linkMode) {
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()) {
            for (VehicleController vehicleController : mVehicleControllerList) {
                if (vehicleController != null) {
                    vehicleController.reqRoleUsbToHost(linkDevice, linkMode);
                }
            }
        }
    }

    /**
     * The request of connect hfp.
     *
     * @param linkDevice The device which connected.
     */
    protected void onVehicleReqRfcommDisconnect(DeviceMirrorDevice linkDevice) {
        if (mVehicleControllerList != null && !mVehicleControllerList.isEmpty()) {
            for (VehicleController vehicleController : mVehicleControllerList) {
                if (vehicleController != null) {
                    vehicleController.reqRfcommDisconnect(linkDevice);
                }
            }
        }
    }

    /**
     * PhoneManager cancelconnect operation.
     *
     * @param device the connected device.
     */
    public void cancelConnect(DeviceMirrorDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "cancelConnect device is null !");
            return;
        }
    }

    /**
     * PhoneManager connect operation.
     *
     * @param device the connected device.
     * @return connect state
     */
    public int connect(DeviceMirrorDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "connect device is null !");
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_INIT.ordinal();
        }
        /*
        if (mLinkDevice != null) {
            LogUtil.error(TAG, "There is already a connecting device. mLinkDevice : "
                    + mLinkDevice.toString());
            return LinkConst.LinkStatus.LINK_STATUS_CONNECT_FAILED.ordinal();
        }
        */
        LogUtil.info(TAG, "connect device : " + device.toString());
        // Save the connected device.
        mLinkDevice = device;
        // to Connectiong : CarLife, CarPlay, and AndroidAuto implement their own connection.
        // methods.
        DeviceMirrorConst.DeviceMirrorStatus linkState = connecting(device);
        LogUtil.info(TAG, "connecting linkState : " + linkState);

        // Returns the connection state of the device,
        // returns DEVICE_LINK_STATE_STARTING before the connection is complete.
        return linkState.ordinal();
    }

    /**
     * PhoneManager connect operation ,to connect wireless Aap.
     *
     * @param bluetoothSocket The remote socket.
     * @param linkDevice      The remote device.
     * @return connect state.
     */
    public int connect(BluetoothSocket bluetoothSocket, DeviceMirrorDevice linkDevice) {
        int state = 0;
        return state;
    }


    /**
     * PhoneManager disconnect operation.
     *
     * @param device the connected device.
     * @return connect state
     */
    public int disConnect(DeviceMirrorDevice device, StatusConst.ConnectErrorCode connectErrorCode) {

        // mLinkDevice or device is null, Do nothing.
        if (device == null) {
            LogUtil.error(TAG, "disconnect device is null ! ");
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal();
        }

        // to Disconnectiong : CarLife, CarPlay, and AndroidAuto implement their own disconnect.
        final DeviceMirrorConst.DeviceMirrorStatus state = disconnecting(device, connectErrorCode);

        // Due to the smooth switching, the disconnected device may not be the currently
        // connected device, so you cannot directly set mCurLinkDevice to null.
        if (device.equals(mCurLinkDevice)) {
            mCurLinkDevice = null;
        }
        LogUtil.info(TAG, "disconnecting linkState : " + state);
        if (state == DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED) {
            // When an abnormality occurs in the disconnection, the master service is
            // notified to disconnect the hardware device to ensure that the connection is
            // actually disconnected.
            LogUtil.error(TAG, "disconnect error ! ");
            onPhoneManagerStatusChanged(mLinkDevice,
                    DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                    DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
            mLinkDevice = null;
            return DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED.ordinal();
        } else {
            mLinkDevice = null;
            LogUtil.info(TAG, "disconnecting success !");
        }
        return state.ordinal();
    }

    /**
     * PhoneManager disconnect operation ,to disconnect wireless Aap.
     *
     * @param bluetoothSocket The remote socket.
     * @param linkDevice      The remote device.
     * @return Disconnect state.
     */
    public int disConnect(BluetoothSocket bluetoothSocket, DeviceMirrorDevice linkDevice) {
        int state = 0;
        return state;
    }

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own connection.
     *
     * @param device linkDevice
     * @return connect state
     */
    protected abstract DeviceMirrorConst.DeviceMirrorStatus connecting(DeviceMirrorDevice device);

    /**
     * CarLife, CarPlay, and AndroidAuto implement their own disconnect.
     *
     * @param device linkDevice
     * @return connect state
     */
    protected abstract DeviceMirrorConst.DeviceMirrorStatus disconnecting(DeviceMirrorDevice
                                                                                  device,
                                                                          StatusConst.ConnectErrorCode
                                                                                  connectErrorCode);

    /**
     * The method of show video.
     *
     * @param linkDevice  The device of show projection .
     * @param showMode    Show Mode ,refer to LinkConst.ShowMode.
     * @param surfaceData The SurfaceData object.
     * @return true: shown success, false:shown fail.
     */
    public abstract int show(DeviceMirrorDevice linkDevice, DeviceMirrorConst.ShowMode showMode,
                             SurfaceData surfaceData);

    /**
     * The method of hide video.
     *
     * @param linkDevice The device of hide projection .
     * @return true: hiden success, false:hiden fail.
     */
    public abstract int hide(DeviceMirrorDevice linkDevice);

    /**
     * The method of set TouchEvent for Android Auto ,CarPlay.
     *
     * @param event MotionEvent object.
     */
    public abstract void screenTouchEvent(MotionEvent event);

    /**
     * The method of set hardKeyEvent for Android Auto ,CarPlay.
     *
     * @param event KeyEvent object
     */
    public abstract void hardKeyEvent(KeyEvent event);

    /**
     * The method of getting metadata from Android Auto or CarPlay.
     *
     * @return ProjectionMediaMetadata metadata of Android Auto ,CarPlay.
     */
    public abstract ProjectionMediaMetadata getMediaMetadata();

    /**
     * The method of update metadata from Android Auto or CarPlay.
     */
    public abstract void updateMediaMetaData();

    /**
     * The method of update phone from CarPlay.
     */
    public abstract void updatePhoneDataInFull();

    /**
     * The class of BluetoothController.
     *
     * @return BluetoothController object.
     */
    public BluetoothController getBluetoothController() {
        return BluetoothController.getInstance();
    }

    /**
     * The class of ResourceManager.
     *
     * @return ResourceManager object.
     */
    public ResourceManager getResourceManager() {
        return ResourceManager.getInstance();
    }

    /**
     * The class of DecryptKeyManager.
     *
     * @return DecryptKeyManager object.
     */
    public DecryptKeyManager getDecryptKeyManager() {
        return mDecryptKeyManager;
    }

    /**
     * The class of VehicleDataProvider.
     *
     * @return VehicleDataProvider object.
     */
    public VehicleDataProvider getVehicleDataProvider() {
        return VehicleDataProvider.getInstance(mContext);
    }

    /**
     * The class of SubDisplayManager.
     *
     * @return SubDisplayManager object.
     */
    public SubDisplayManager getSubDisplayManager() {
        return SubDisplayManager.getInstance();
    }

    /**
     * This method is only used by AAP.
     * Check Finish broadcast flag.
     *
     * @return true: send, false:not sebd.
     */
    public boolean getFinishBroadcastFlag() {
        return false;
    }

    /**
     * This method is only used by AAP.
     * update wireless bluetoothsocket.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
    }

    /**
     * This method is used to CarPlay get whether wireless bluetoothsocket is null.
     *
     * @return result.
     */
    public boolean checkCpRfcommActive() {
        return true;
    }

    /**
      * This method is only used by AAP.
      * connect wireless device after rfcomm connect.
      *
      * @param bluetoothSocket The remote bluetooth socket.
      * @param linkDevice      The remote bluetooth device.
      */
    public void connectWirelessDelay(BluetoothSocket bluetoothSocket,
        DeviceMirrorDevice linkDevice) {
    }

    /**
     * This method is only used by AAP.
     * Check whether support Wireless Aap.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     * @param linkDevice      The remote bluetooth device.
     * @return true: support, false:not support.
     */
    public boolean checkSupportAapWireless(BluetoothSocket bluetoothSocket, DeviceMirrorDevice
            linkDevice) {
        return false;
    }

    /**
     * Wifi channel setup finish ,this method is only used by AAP.
     *
     * @param wifiConnectInfo The WifiConnectInfo object.
     * @param isSuccess True is success false is failed.
     */
    public void notifiWifiChannelSetupFinish(WifiConnectInfo wifiConnectInfo,
        boolean isSuccess) {

    }

    public void notifyMdWirelessAaStart(DeviceMirrorDevice device) {

    }

    public void notifiCarPlayWifiChannelSetupFinish(WifiConfiguration wifiConnectInfo) {

    }

    public void carPlayInitSurface(Surface surface) {

    }

    public void notifySurfaceDestoryed() {

    }

    /**
     * Update wifi AP info when it's changed.
     */
    public void updateWifiApInfo(WifiConnectInfo wifiConnectInfo) {

    }

    /**
     * Update wireless device when md request connect.
     */
    public void updateWirelessDevice(DeviceMirrorDevice linkDevice) {

    }

    /**
     * notify Bt Discovery Finished.
     *
     */
    public void notifyBtDiscoveryFinished() {

    }

    /**
     * notify Bt phone state.
     *
     */
    public void notifyPhoneCallState(boolean callstate) {

    }

    /**
     * This method is only used by Aap.
     * Notify Android Auto the status of Aoa switch.
     *
     * @param aoaStatus StatusConst.AoaStatus value.
     */
    public void notifyAoaSwitchResult(StatusConst.AoaStatus aoaStatus,
                                    DeviceMirrorDevice linkDevice) {

    }

    /**
     * This method is only used by Aap.
     * ims Phone status change.
     *
     * @param status ims phone status.
     */
    public void onImsPhoneCallState(BluetoothConst.BtPhoneStatus status) {
    }

    /**
     * This method is only used by Aap.
     * Bt Phone status change.
     *
     * @param status Bt phone status.
     */
    public void onPhoneStatusChange(String address,
                BluetoothConst.BtPhoneStatus status) {
    }

    /**
     * This method is only used by Aap.
     * Bt pair request with address and pinCode.
     *
     * @param address The phone device address.
     * @param pinCode The phone device pin code.
     */
    public boolean onPairRequest(String address, String pinCode) {
        return false;
    }

    public void onConfigurationChanged() {

    }

    /**
     * This method is only used by Aap.
     * Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    public void onProfileChange(String address,
                                String profile, BluetoothConst.ProfileStatus status) {

    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need process this attach event.
     *
     * @param linkDevice device attached
     */
    public void onAppleDeviceAttach(DeviceMirrorDevice linkDevice) {
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need process this deattach event.
     *
     * @param linkDevice device deattached
     */
    public void onAppleDeviceDeAttach(DeviceMirrorDevice linkDevice) {
    }

    /**
     * The method is only used by CarPlay.
     * Notifi IAP2 reulst .
     *
     * @param result result .
     */
    public void notifyIap2Result(int transportMode, int event, int result) {
    }

    public void onIpcPhoneRepetitionChanged(boolean status) {
    }

    /**
     * The method is only used by CarPlay.
     * start wifi ap.
     *
     * @param result result .
     */
    public void setupWiFiAp(DeviceMirrorDevice linkDevice, int transportMode,
        int event, int result) {
        // TODO This method is only prepared for Carplay, so it is not implemented as an abstract
        // method. Carplay needs to duplicate this method.
        LogUtil.info(TAG, "setupWiFiAp event :" + event + " result: " + result);
        if (event == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_INIT_STATUS
            && result == IpodIapConst.IapInitStatus.IAP_INIT_OK
            && transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_BT) {

            onPhoneManagerSetupWifiAp(linkDevice, false);
        }
    }

    /**
     * Called by projection application to request screen focus.
     *
     * @param requestType  VIDEOFOCUS_REQUEST_PROJECTED; VIDEOFOCUS_REQUEST_NATIVE.
     * @return ResourceConst.VideoFocusReqResult
     */
    public ResourceConst.VideoFocusReqResult requestVideoFocus(
                ResourceConst.VideoFocusRequest requestType) {
        LogUtil.debug(TAG, "requestVideoFocus --- requestType: " + requestType);
        ResourceConst.VideoFocusReqResult state = ResourceConst
                    .VideoFocusReqResult.VIDEOFOCUS_REQUEST_GRANTED;
        if (mResourceManager != null) {
            state = mResourceManager.requestVideoFocus(requestType);
        }
        return state;
    }

    /**
     * Actively make top activity changed.
     *
     */
    public void makeTopActivityChanged() {
        if (mResourceManager != null) {
            mResourceManager.makeTopActivityChanged();
        }
    }

    /**
     * PhoneManager notifies the main service connection result.
     *
     * @param result connection result
     */
    protected void notifyConnectResult(int result) {
        switch (result) {
            case DEVICE_CONNECTED_FAIL:
                // When the connection fails, you need to disconnect the device and notify the
                // main service.
                LogUtil.info(TAG, "notifyConnectResult device connected fail !");
                onPhoneManagerStatusChanged(mLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                disConnect(mLinkDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
                break;
            case DEVICE_CONNECTED_SUCCESS:
            default:
                // When the connection is successful, you need to notify the main service that
                // the connection is successful.
                mCurLinkDevice = mLinkDevice;
                onPhoneManagerStatusChanged(mCurLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED,
                        DeviceMirrorConst.LinkErrorCode.NO_ERROR_CODE);
                mLinkDevice = null;
                LogUtil.info(TAG, "notifyConnectResult device connected Success !");
                break;
        }
    }

    /**
     * PhoneManager notifies the main service connection result.
     *
     * @param result connection result
     */
    protected void notifyConnectResult(int result, DeviceMirrorConst.LinkErrorCode errorCode) {
        switch (result) {
            case DEVICE_CONNECTED_FAIL:
                // When the connection fails, you need to disconnect the device and notify the
                // main service.
                LogUtil.info(TAG, "notifyConnectResult device connected fail !");
                onPhoneManagerStatusChanged(mLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                        errorCode);
                disConnect(mLinkDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
                break;
            case DEVICE_CONNECTED_SUCCESS:
            default:
                // When the connection is successful, you need to notify the main service that
                // the connection is successful.
                mCurLinkDevice = mLinkDevice;
                onPhoneManagerStatusChanged(mCurLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED,
                        errorCode);
                mLinkDevice = null;
                LogUtil.info(TAG, "notifyConnectResult device connected Success !");
                break;
        }
    }

    /**
     * PhoneManager notifies the main service connection result.
     *
     * @param device target device
     * @param result connection result
     * @param errorCode detailed result
     */
    protected void notifyConnectResult(DeviceMirrorDevice device,
        int result, DeviceMirrorConst.LinkErrorCode errorCode) {
        switch (result) {
            case DEVICE_CONNECTED_FAIL:
                LogUtil.info(TAG, "notifyConnectResult device connected fail !");
                if (mLinkDevice != null) {
                    onPhoneManagerStatusChanged(mLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                        errorCode);
                } else {
                    // CACDF-65134.
                    // for wired carplay, disconnect() may completed before the notify.
                    // (reason is iap deinit() may take long time before cp notify the event),
                    // in disconnect, mLinkDevice will be set to null,
                    // letting to the notify cannot be process.
                    // so, using device from cp module.
                    onPhoneManagerStatusChanged(device,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED,
                        errorCode);
                }
                disConnect(mLinkDevice, StatusConst.ConnectErrorCode.INVALID_CODE);
                break;
            case DEVICE_CONNECTED_SUCCESS:
            default:
                // When the connection is successful, you need to notify the main service that
                // the connection is successful.
                mCurLinkDevice = mLinkDevice;
                onPhoneManagerStatusChanged(mCurLinkDevice,
                        DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED,
                        errorCode);
                mLinkDevice = null;
                LogUtil.info(TAG, "notifyConnectResult device connected Success !");
                break;
        }
    }

    /**
     * Get Link Device.
     *
     * @return Link Device.
     */
    public DeviceMirrorDevice getCurLinkDevice() {
        return mCurLinkDevice;
    }

    /**
     * Get CarPlay Connect Type.
     *
     * @return current carplay connect type.
     */
    public abstract int getCarPlayConnectType();

    /**
     * Notify the main service connection is disconnected (Exception).
     */
    protected void notifyExceptionDisconnected(DeviceMirrorDevice device) {
        LogUtil.info(TAG, "notifyExceptionDisconnected");
        onPhoneManagerStatusChanged(device,
                DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED,
                DeviceMirrorConst.LinkErrorCode.ERROR_UNRECOVERABLE_ERROR);
        mCurLinkDevice = null;
    }

    /**
     * This method is used to notify wireless capability updated.
     *
     * @param wirelessCap wireless carplay status.
     */
    public void notifyWirelessCarPlayCapabilityUpdated(int wirelessCap) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyWirelessCarPlayCapabilityUpdated(wirelessCap);
                }
            }
        }
    }

    /**
     * Callback of sending CarLife connecting progress.
     *
     * @param progress The current connecting progress.
     */
    protected void notifyCarLifeProgressChange(int progress) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyCarLifeProgressChange(progress);
                }
            }
        }
    }

    /**
     * This method is used to notify wireless capability force updated.
     *
     * @param wirelessCap wireless carplay status.
     */
    public void notifyWirelessCarPlayCapabilityForceUpdated(DeviceMirrorDevice dev,
        int wirelessCap) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyWirelessCarPlayCapabilityForceUpdated(dev, wirelessCap);
                }
            }
        }
    }

    /**
     * This method is used to notify start OOB pairing.
     *
     * @param deviceId device id
     */
    public void notifyStartOobPairing(int deviceId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyStartOobPairing(deviceId);
                }
            }
        }
    }

    /**
     * This method is used to notify continue OOB pairing.
     *
     * @param deviceId device id
     */
    public void sendContinueOobPairing(boolean continueOobPairing, int deviceId){

    }

    /**
     * Get Link Device.
     *
     * @return Link Device.
     */
    public DeviceMirrorDevice getLinkDevice() {
        return mLinkDevice;
    }

    /**
     * Notify< Wi-Fi is connected with iPhone or Android Phone>
     * Wi-Fi is connected/disconnected with iPhone or Android Phone.
     *
     * @param mac    The mac address of the connected/disconnected WiFi device.
     * @param status 1 - connected, 0 - disconnected.
     * @param txMac  can be HU's MAC or telephone's MAC.
     * @param reason of disconnecting from a local hotspot. The values can be
     * {@link Constants.DISCONNECT_REASON_OOR} or {@link Constants.DISCONNECT_REASON_DISASSOCIATION}
     */
    public void notifyWifiConnectStatus(String mac, int status, String txMac, int reason) {

    }

    /**
     * Notify< Bluetooth disconnected >
     * Notify DeviceMirrorManager that the Bluetooth is disconnected or not after CarPlay
     * requests disableBluetooth.
     *
     * @param device The BluetoothDevice class of AOSP
     * @param status 0 - success, -1 - failure
     */
    public void notifyBtDisconnected(BluetoothDevice device, int status) {

    }

    /**
     * Set current {@link BluetoothOobInfo} to bluetooth adapter.
     * Request < Set Bluetooth OOB info >
     *
     */
    public void setBluetoothOobInfo(String name, String linkKey, String mac, int linkKeyType) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.setBluetoothOobInfo(name, linkKey, mac, linkKeyType);
                }
            }
        }
    }

    /**
     * Get current {@link BluetoothOobInfo} from bluetooth adapter.
     * Request < Get Bluetooth OOB info >
     *
     * @return {@link BluetoothOobInfo} or <code>null</code> if info can't be
     *         obtained
     */
    public BluetoothOobInfo getBluetoothOobInfo() {
        BluetoothOobInfo oob = null;
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    oob = phoneManagerListener.getBluetoothOobInfo();
                    if (oob != null) {
                        break;
                    }
                }
            }
        }
        return oob;
    }

    /**
    * notify phone status.
    */
    public void notifyPhoneStatus(int infoCode,String utfText1, String utfText2 ,
                                      String utfText3) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneStatus(infoCode, utfText1, utfText2, utfText3);
                }
            }
        }
    }

    /**
    * notify phone status.
    */
    public void notifyPhoneStatus(int callId, DeviceMirrorConst.PhoneStatus status) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneStatus(callId, status);
                }
            }
        }
    }

    /**
    * notify phone information.
    */
    public void notifyPhoneInformation(PhoneData data1, PhoneData data2, PhoneData data3) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneInformation(data1, data2, data3);
                }
            }
        }
    }

    /**
    * notify phone status information.
    */
    public void notifyPhoneStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                 String utfText) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneStatusInformation(phoneStatus, infoCode, utfText);
                }
            }
        }
    }

    /**
     * notify Navigation TurnByTurn Information.
     * @param infoCode navigation infocode.
     * @param textInformation current rolad name.
     * @param turnByTurnInformation turnByTurnInformation.
     */
    public void notifyNavigationTurnByTurn(int infoCode, String textInformation,
                                           TurnByTurnInformation turnByTurnInformation) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyNavigationTurnByTurn(infoCode,
                        textInformation,turnByTurnInformation);
                }
            }
        }
    }

    /**
     * notify AA Navigation TurnByTurn Information.
     */
    public void notifyAaNavigationTurnByTurn(int infoCode, String textInformation, int[] turnByTurnInformation) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyAaNavigationTurnByTurn(infoCode, textInformation, turnByTurnInformation);
                }
            }
        }
    }

    /**
     * notify MD request start wireless AA.
     */
    public void notifyMdRequestWifiStart(DeviceMirrorDevice mirrorDevice, boolean isTimeout) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyMdRequestWifiStart(mirrorDevice, isTimeout);
                }
            }
        }
    }

    /**
    * Get Carplay Favortie Status Information.
    */
    public int getCarplayFavortieStatus() {
        int ret = 0;
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    ret = phoneManagerListener.getCarplayFavortieStatus();
                }
            }
        }
        return ret;
    }

    /**
    * notify phone status and callList information.
    */
    public void notifyPhoneBrowsingStatusInformation(PhoneStatus phoneStatus, int infoCode,
                                                 List<CallListItem> callList) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneBrowsingStatusInformation(phoneStatus,
                        infoCode, callList);
                }
            }
        }
    }

    /**
    * notify phone name.
    */
    public void notifyPhoneName(int callId, String name) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneName(callId, name);
                }
            }
        }
    }

    /**
    * notify phone number.
    */
    public void notifyPhoneNumber(int callId, String number) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneNumber(callId, number);
                }
            }
        }
    }

    /**
    * notify phone call time.
    */
    public void notifyPhoneCallTime(int callId, long time) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneCallTime(callId, time);
                }
            }
        }
    }

    /**
    * notify mute status.
    */
    public void notifyPhoneMuteStatus(int status) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyPhoneMuteStatus(status);
                }
            }
        }
    }

    /**
    * Get Device BT Address by Device Id.
    */
    public String getBluetoothMacByDeviceId(int deviceId) {
        String btAddr = "";
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    btAddr = phoneManagerListener.getBluetoothMacByDeviceId(deviceId);
                }
            }
        }
        return btAddr;
    }

    /**
     * OOBParing complete
     * Notify DeviceMirrorManager that the Bluetooth OOB pair is completed.
     *
     * @param device The BluetoothDevice class of AOSP
     * @param status 0 - success, -1 - failure
     */
    public void notifyOobPairComplete(BluetoothDevice device, int status){
    }

    /**
     * Check the connecting cp device is first connect or not.
     *
     * @param deviceId
     *            device id
     */
    public boolean checkIsFirstConnCp(int deviceId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    return phoneManagerListener.checkIsFirstConnCp(deviceId);
                }
            }
        }
        return false;
    }

    /**
     * Return support channel list.
     * @param mode 0 - CP 5G, 1 - CP 2G, 2 - AA 5G
     */
    public int[] getSupportedWiFiChannels(int mode) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    return phoneManagerListener.getSupportedWiFiChannels(mode);
                }
            }
        }
        return null;
    }

    /**
     * Return whether DMM connecting,connected or disconnecting.
     */
    public boolean isHuBusy() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    if (phoneManagerListener.isHuBusy()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * Save connected flag of the connected cp device.
     *
     * @param deviceId
     *            device id
     */
    public void saveConnCpValue(int deviceId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.saveConnCpValue(deviceId);
                }
            }
        }
    }

    /**
     * Force reset ap for wireless cp connection workaround.
     *
     * @param dev
     *            DeviceMirrorDevice dev
     */
    public void forceResetAp(DeviceMirrorDevice dev) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.forceResetAp(dev);
                }
            }
        }
    }

    /**
     * CACDF-147915.
     * After wireless CP disconnection,force reset ap.
     * but have 1 sec delay between "WiFi OFF" to "WiFi ON".
     *
     * @param dev
     *            DeviceMirrorDevice dev
     */
    public void delayForceResetAp(DeviceMirrorDevice dev) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.delayForceResetAp(dev);
                }
            }
        }
    }

    /**
     * notify to show Missed Call notification.
     */
    public void notifyMissedCall(String displayName) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.notifyMissedCall(displayName);
                }
            }
        }
    }

    /**
     * notify CarPlay Client Mac Addr .
     */
    public void saveCpClientMacAddrRecv(byte[] clientMac, int deviceId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.saveCpClientMacAddrRecv(clientMac, deviceId);
                }
            }
        }
    }

    /**
     * notify to cancel show Missed Call notification.
     */
    public void cancelShowMissedCall() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.cancelShowMissedCall();
                }
            }
        }
    }

    /**
     * show mirror hmi.
     *
     * @param mode
     *         the last mode.{@link DeviceMirrorMode.HmiLastMode}
     */
    public abstract void showMirrorHmi(DeviceMirrorConst.HmiLastMode mode);

    /**
     * Merge of two identical devices into one.
     *
     * @param devName
     *            paired device name
     * @param devMac
     *            paired device MAC address
     */
    public void mergeDevice(String devName, String devMac) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.mergeDevice(devName, devMac);
            }
        }
    }

    /**
     * Request < Clean up other device > Disconnect bluetooth devices which are
     * currenly connected.
     *
     * @param currentMode
     *            The mode of  the current connected device.
     * @param mac
     *            Connect the device itself to Bluetooth Mac.
     * @param type
     *            flag ( All / Headset / A2DPSink profiles).
     */
    public void disconnectBtDevicesByQuery(int currentMode, String mac, int type) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.disconnectBtDevicesByQuery(currentMode, mac, type);
            }
        }
    }

    /**
     * Request < Clean up other device > Disconnect bluetooth devices which are
     * currenly connected.
     *
     * @param currentMode
     *            The mode of  the current connected device.
     * @param id
     *            Connect the device itself to Bluetooth Id.
     * @param type
     *            flag ( All / Headset / A2DPSink profiles).
     */
    public void disconnectBtDevicesByQueryId(int currentMode, int id, int type) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.disconnectBtDevicesByQueryId(currentMode, id, type);
            }
        }
    }

    /**
     * Get the serialNumber of the device through the Bt request and update it.
     *
     * @param serialNumber
     *            the serialNumber of the device
     * @param linkDevice
     *            the bluetooth mac of the device
     */
    public void updateSerialNumberByBtRequest(String serialNumber, DeviceMirrorDevice linkDevice) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.updateSerialNumberByBtRequest(serialNumber, linkDevice);
            }
        }
    }

    /**
     * Update the serialNumber of the device to CMS.
     *
     * @param serialNumber
     *            the serialNumber of the device
     * @param linkDevice
     *            the bluetooth mac of the device
     */
    public void saveDeviceSerialNumber(String serialNumber, DeviceMirrorDevice linkDevice) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.saveDeviceSerialNumber(serialNumber, linkDevice);
            }
        }
    }

    /**
     * Notify cp session starting to hide enable carplay popup in first wireless connect.
     */
    public void notifyPopupCpSessionStarting() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.notifyPopupCpSessionStarting();
            }
        }
    }

    /**
     * Save first wirless cp connecting.
     */
    public void saveFirstConnectVauleForWirelessCp(int deviceId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.saveFirstConnectVauleForWirelessCp(deviceId);
            }
        }
    }

    /**
     * Get Ui mode from setting.
     */
    public int getUiModeFromSetting() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                return phoneManagerListener.getUiModeFromSetting();
            }
        }
        return 0;
    }

    /**
     * Exit process forcely.
     */
    public void forceExitProcess() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.forceExitProcess();
            }
        }
    }

    /**
     * clear local ipc media information.
     */
    public void clearLocalIpcMediaInfor() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                phoneManagerListener.clearLocalIpcMediaInfor();
            }
        }
    }

    /**
     * Get the reason for sending WifiStartRequest.
     */
    public String getStartRequestReason(int deviceId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                return phoneManagerListener.getStartRequestReason(deviceId);
            }
        }
        return null;
    }

    /**
     * Get the sensor for FeasureSetService.
     */
    public boolean getSensorIsAvailable(int sensorFeatureId) {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                return phoneManagerListener.getSensorIsAvailable(sensorFeatureId);
            }
        }
        return false;
    }


    /**
     * Play next SmartProjection music.
     */
    public abstract void next();

    /**
     * Play next SmartProjection music.
     *
     * @param press
     *            press or release.
     */
    public void nextCarPlay(int press) {
    }

    /**
     * Play previous SmartProjection music.
     */
    public abstract void previous();

    /**
     * Play previous SmartProjection music.
     *
     * @param press
     *            press or release.
     */
    public void previousCarPlay(int press) {
    }

    /**
     * Play or pause SmartProjection music.
     */
    public abstract void playOrPause();

    /**
     * Get SmartProjection music static.
     *
     * @returnSmartProjection music static.
     */
    public abstract int getMusicStatus();

    /**
     * Play SmartProjection music.
     */
    public void hidPlay() {

    }

    /**
     * Play SmartProjection music.
     */
    public abstract void play();

    /**
     * Play SmartProjection music.
     *
     * @param press
     *            press or release.
     */
    public void playCarPlay(int press) {
    }

    /**
     * Pause SmartProjection music.
     */
    public abstract void pause();

    /**
     * Pause SmartProjection music.
     *
     * @param press
     *            press or release.
     */
    public void pauseCarPlay(int press) {
    }

    /**
     * Switch Projection Popup is shown.
     *
     * @param press
     *     0: shown
     *     1: dismiss because of x
     *     2: dismiss because of No
     *     3: dismiss because of Yes
     *     4: dismiss because of other reasons
     */
    public void switchDevPopupAction(int press) {
    }

    /**
     * Favorite changed for CarPlay Device.
     *
     */
    public void changeFavorite() {
    }

    /**
     * Start Carplay PhoneCall from Ipc.
     *
     */
    public void startCpPhoneCallFromIpc(int id, int type, int row) {
    }

    /*
     * get recent list for phone widget.
     */
    public List<RecentListItem> getCpRecentList() {
        return null;
    }

    /*
     * get favorite list for phone widget.
     */
    public List<FavoriteListItem> getCpFavoriteList() {
        return null;
    }

    /*
     * start phone call when touched in widget.
     */
    public void startCpPhoneCallFromWidget(int type, int row) {
    }

    /**
     * Fastforward SmartProjection music.
     */
    public abstract void fastForward();

    /**
     * FastReWind SmartProjection music.
     */
    public abstract void fastRewind();

    /**
     * Change stop FF and FR mode.
     */
    public abstract void stopFastForwardOrRewind();

    /**
     * Change shuffle mode of SmartProjection music.
     */
    public abstract void changeShuffle();

    /**
     * Change shuffle mode of SmartProjection music.
     *
     * @param press
     *            press or release.
     */
    public void changeShuffleCarPlay(int press) {
    }

    /**
     * Get shuffle state.
     */
    public abstract int getShuffleMode();

    /**
     * Change repeate mode of SmartProjection music.
     */
    public abstract void changeRepeat();

    /**
     * Change repeate mode of SmartProjection music.
     *
     * @param press
     *            press or release.
     */
    public void changeRepeatCarPlay(int press) {
    }

    /**
     * Get Repeat state.
     */
    public abstract int getRepeatMode();

    /**
     * Get the Wi-Fi mac address of MD.
     */
    public byte[] getWifiMacOfMd() {
        // Return null defaultly
        return null;
    }

    /**
     * Check if cp session established failed.
     */
    public boolean checkCpSessionFailed() {
        return false;
    }

    /**
     * The bond state of bluetooth changed.
     * @param state bond state.
     */
    public void onBluetoothBondStateChanged(int state,BluetoothDevice device) {

    }

    /**
     * Callback when the roleSwitch failed.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchFailed(DeviceMirrorDevice linkDevice) {

    }

    /**
     * Update device id.
     *
     */
    public void updateDeviceId(int devId) {
        if (mLinkDevice != null) {
            mLinkDevice.setDeviceId(devId);
        }
        if (mCurLinkDevice != null) {
            mCurLinkDevice.setDeviceId(devId);
        }
    }

    public int getDeviceHandle() {
        return mDeviceHandle;
    }

    public void setDeviceHandle(int deviceHandle) {
        mDeviceHandle = deviceHandle;
    }

    public void setPhoneHookStatus(int status) {

    }

    public void setPhoneHoldStatus(int status) {

    }

    public void setPhoneMuteStatus(int status) {

    }

    public void endPhone() {

    }

    public void swapPhone() {

    }

    public void mergePhone() {

    }

    public void setPhoneCallHookStatus(int status, int press) {

    }

    public void setPhoneCallHoldStatus(int status, int press) {

    }

    public void setPhoneCallMuteStatus(int status, int press) {

    }

    public void dialTo(String num) {

    }

    public void endPhoneCall(int press) {

    }

    public void setWifiChannel5g(boolean isSupport5g) {

    }

    public void resetStartTag() {

    }

    public void activityResume() {

    }

    protected void onAppForegroundChanged() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.onAppForeground();
                }
            }
        }
    }

    protected void onAppBackgroundChanged() {
        if (mPhoneManagerListenerList != null && !mPhoneManagerListenerList.isEmpty()) {
            for (PhoneManagerListener phoneManagerListener : mPhoneManagerListenerList) {
                if (phoneManagerListener != null) {
                    phoneManagerListener.onAppBackground();
                }
            }
        }
    }

    public void launchApp(){

    }

    public void upCarPlayNetInf(int usbPort) {

    }

    public void onPhoneCallStateChanged(ResourceConst.PowerStatus powerStatus) {

    }

    public void notifySwitchModeFlagChange() {

    }

    public void ipodConnectStarted() {
    }
    
    /**
     * This method is only used by CP.
     * Check if wireless CP in idle.
     */
    public boolean isCpWifiConnectActive() {
        return true;
    }

    /**
     * This method is only used by CP.
     * Check if wireless CP in iapover bt authing.
     */
    public boolean isIapBtAuthing(DeviceMirrorDevice device) {
        return false;
    }
}
