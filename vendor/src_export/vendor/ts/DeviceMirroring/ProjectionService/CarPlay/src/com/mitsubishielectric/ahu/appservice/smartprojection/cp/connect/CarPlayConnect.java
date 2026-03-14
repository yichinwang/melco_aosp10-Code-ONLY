/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayConnect.java
/// @brief    CarPlayConnect.
/// @details  CarPlayConnect.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-06-13
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-13               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect;

import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.android.carplay.CarPlayClient;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;


/**
 * Connect module of CarPlay.
 */

public class CarPlayConnect {

    private static final String TAG = "CarPlayConnect";

    public static final int CONNECT = 0x01;
    public static final int DISCONNECT = 0x02;
    public static final int IAP2_AUTH_SUCCESS = 0x03;
    public static final int IAP2_AUTH_FAILED = 0x04;
    public static final int SESSION_ESTABLISH_SUCCESS = 0x05;
    public static final int SESSION_ESTABLISH_FAILED = 0x06;
    public static final int SESSION_CLOSED = 0x07;
    public static final int REQ_UPDATE_WIRELESS_CAPABILITY = 0x08;
    public static final int WIRELESS_CAPABILITY_UPDATED = 0x09;
    public static final int BLUETOOTH_SESSION_INFO_COMPLETED = 0x0A;
    public static final int ROLE_SWITCH_FAILED = 0x0B;
    public static final int DISABLE_BLUETOOTH = 0x0C;
    public static final int WIRELESS_CONNECTION_COMPLETED = 0x0D;
    public static final int IAP2_BT_CONNECTION_UPDATED = 0x0E;
    public static final int SWITCH_DEVICE_TO_REQCAPUPDATE = 0x0F;
    public static final int SWITCH_DEVICE_TO_CONNECT = 0x10;
    public static final int CONTINUE_TO_CONNECT = 0x11;
    public static final int BT_DISCONNECT = 0x12;
    public static final int SESSION_ABORT = 0x13;
    public static final int DEVICE_DEATTACH = 0x14;
    public static final int SAMEDEV_WIRELESS_CP_DISCONNECTED = 0x15;
    public static final int WIRELESS_CP_CONNECT_CANCELLED = 0x16;
    public static final int FORCE_BT_DISCONNECT = 0x17;
    public static final int CLIENT_CONNECTED = 0x18;
    public static final int IAP_AUTH_TIMEOUT = 0x19;

    public static final int IAP_SESSION_TYPE_UNKNOWN = 0;
    public static final int IAP_SESSION_TYPE_USB     = 1;
    public static final int IAP_SESSION_TYPE_BT      = 2;
    public static final int IAP_SESSION_TYPE_WIFI    = 3;

    public static final int SLEEP_FOR_RECONNECT = 100;

    public static final int HAS_CARPLAY_CAPABILITY = 0;

    static CarPlayConnect sCarPlayConnect = null;

    CarPlayTransport mCarPlayTransport;

    private CarPlayUsbConnect mUsbConnect;
    private CarPlayWiFiConnect mWiFiConnect;
    private CarPlaySameDevConnect mSameDeviceConnect;
    private CarPlayIapSessionManager mIapSessionManager;
    private CarPlayManager mCarPlayManager;
    private CarPlayConnectManager mCarPlayConnectManager;
    private String mBtMac = null;
    //private  DeviceMirrorDevice  mCurdevice;

    /**
     * SystemProperties key : debug.dmm.connect.mode.
     */
    public static final String DEBUG_DMM_CONNECT_MODE = "debug.dmm.connect.mode";

    /**
     * SystemProperties key : dmm.connect.mode.none.
     */
    public  static final String DMM_CONNECT_MODE_NONE = "dmm.connect.mode.node";

    /**
     * SystemProperties key : dmm.connect.mode.wiredcp.
     */
    public  static final String DMM_CONNECT_MODE_WIREDCP = "dmm.connect.mode.wiredcp";

    /**
     * SystemProperties key : dmm.connect.mode.wirelesscp.
     */
    public  static final String DMM_CONNECT_MODE_WIRELESSCP = "dmm.connect.mode.wirelesscp";

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayConnect(CarPlayManager manager) {
        if (sCarPlayConnect != null) {
            throw new IllegalStateException(
                "sCarPlayConnect was already created, use getInstance instead.");
        }

        mCarPlayTransport = new CarPlayTransport();
        mCarPlayTransport.init();

        mIapSessionManager = new CarPlayIapSessionManager(manager, this);

        mUsbConnect = new CarPlayUsbConnect(manager, mIapSessionManager);
        mWiFiConnect = new CarPlayWiFiConnect(manager, mIapSessionManager);
        mSameDeviceConnect = new CarPlaySameDevConnect(manager, mIapSessionManager);
        mCarPlayManager = manager;
        mCarPlayConnectManager = new CarPlayConnectManager();

        sCarPlayConnect = this;
        mBtMac = null;
    }

    /**
     *  Obtain an instance of the CarPlayConnect class.
     *  This is the generic method to get an instance of the class. The first instance should be
     *  retrieved using the getInstanceWithContext method.
     */
    public static CarPlayConnect getInstance() {
        if (sCarPlayConnect == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayConnect before construct was called.");
        }
        return sCarPlayConnect;
    }

    /**
     * Init CarPlayConnectManager.
     */
    public void init(Context context) {
        if (mCarPlayConnectManager != null) {
            mCarPlayConnectManager.init(context);
        }
    }

    /**
     *  This method is used to check carplay is connected or not.
     */
    public boolean isConnected() {
        if (mUsbConnect.isConnected()) {
            return true;
        } else if (mWiFiConnect.isConnected()) {
            return true;
        }
        return false;
    }

    /**
     *  This method is used to check wireless carplay is connecting or not.
     */
    public boolean isIapBtAuthing(DeviceMirrorDevice device) {
        if (mWiFiConnect.isIapBtAuthing(device)) {
            return true;
        }
        return false;
    }

    /**
     * This method is used to check is session established.
     */
    public boolean isSessionEstablished() {
        return mWiFiConnect.isSessionEstablished();
    }

    /**
     *  This method is used to check wired carplay is connected or not.
     */
    public boolean isUsbConnected() {
        if (mUsbConnect.isConnected()) {
            return true;
        }
        return false;
    }

    /**
     * getInitHandle.
     */
    public int getInitHandle(int transportMode) {
        return mIapSessionManager.getInitHandle(transportMode);
    }

    /**
     * setUsbInitHandle.
     * @param usbHandle [description]
     */
    public void setUsbInitHandle(int usbHandle) {
        mUsbConnect.setUsbInitHandle(usbHandle);
        mIapSessionManager.setUsbInitHandle(usbHandle);
    }

    /**
     * btDisConnect.
     */
    public void btDisConnect(BluetoothDevice btDev) {
        mWiFiConnect.btDisConnect(btDev);
    }

    /**
     *  This method is used to check wireless carplay is connected or not.
     */
    public boolean isWiFiConnected() {
        if (mWiFiConnect.isConnected()) {
            return true;
        }
        return false;
    }

    /**
     *  Check if session connecting.
     */
    public boolean isWirelessCpConnecting() {
        return mWiFiConnect.isSessionConnecting();
    }

    /**
     *  This method is used to check wireless carplay connecting is running or not.
     */
    public boolean isWiFiActived() {
        if (mWiFiConnect.isActived()) {
            return true;
        }
        return false;
    }

    /**
     *  This method is used to check wired carplay connecting is running or not.
     */
    public boolean isUsbActived() {
        if (mUsbConnect.isActived()) {
            return true;
        }
        return false;
    }

    /**
     * get Link Device Bt Addr.
     */
    public String getLinkDeviceBtAddr() {
        if (getConnectedDevice() != null && getConnectedDevice().getBluetoothDevice() != null) {
            mBtMac = getConnectedDevice().getBluetoothDevice().getAddress();
        }
        return mBtMac;
    }
    /**
     * Connect
     * This function is used.
     *
     * @param device is link device
     * @throws IllegalStateException if the WifiManager instance needs to be
     *     initialized again.
     */
    public int connect(DeviceMirrorDevice device) {
        int ret = -1;
        if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType.DEVICE_MIRROR_TYPE_WIRE
                .ordinal()) {

            // before start usb connection, iap over bt need be disconnected.
            mWiFiConnect.forceBtDisConnect();

            // need to clear waiting device in CarPlaySameDevConnect.
            mSameDeviceConnect.onAppleDeviceDeAttach(null);

            ret = mUsbConnect.connect(device);
        } else if (device.getLinkType() == DeviceMirrorConst.DeviceMirrorType
                .DEVICE_MIRROR_TYPE_WIRELESS.ordinal()) {

            mCarPlayManager.disconnectBtBeforeConnect(device);

            ret = mWiFiConnect.connect(device);
        }
        if ((ret != -1) && (mCarPlayConnectManager != null)) {
            mCarPlayConnectManager.connect(device);
        }
        return ret;
    }


    /**
     * Disconnect.
     *
     * @param device is link device
     */
    public int disconnect(DeviceMirrorDevice device, StatusConst.ConnectErrorCode connectErrorCode) {
        if (mCarPlayConnectManager != null) {
            mCarPlayConnectManager.disconnect(device);
        }
        if (mUsbConnect.isActived()) {
            return mUsbConnect.disconnect(device);
        } else if (mWiFiConnect.isActived()) {
            int ret = mWiFiConnect.disconnect(device, true, connectErrorCode);
            return ret;
        }
        return 0;
    }

    /**
     * CarPlayConnect cancelconnect operation.
     *
     * @param device the connected device.
     */
    public void cancelConnect(DeviceMirrorDevice device) {
        if (mWiFiConnect.isActived()) {
            mWiFiConnect.cancelConnect(device);
        }
    }

    /**
     * This method is used to notify that rfcomm is connected.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket) {
        if (mWiFiConnect.isActived()) {
            mWiFiConnect.updateWirelessSocket(bluetoothSocket);
        }
    }

    /**
     * This method is used to update wireless capability, iap2 auth is need.
     *
     */
    public void reqUpdateWirelessCapability(DeviceMirrorDevice linkDevice, boolean isAutoReConnect) {
        LogUtil.info(TAG, "reqUpdateWirelessCapability");
        mWiFiConnect.reqUpdateWirelessCapability(linkDevice, isAutoReConnect);
    }

    /**
     * iap2AuthResult this api called by linkController via PhoneManager.
     *
     * @param resultCode indicates iap2 auth result
     */
    public void iap2AuthResult(int transportMode, int event, int resultCode) {
        LogUtil.info(TAG, "iap2AuthResult transportMode = " + transportMode
            + " event = " + event + " resultCode = " + resultCode);
        if (event == IpodIapConst.IpodIapNotifyInfoType.IAP_INFO_TYPE_DEINIT_STATUS) {
            LogUtil.info(TAG, "iap2AuthResult ignore deinit status");
            return;
        }

        if (mSameDeviceConnect.getIsStartIap()
                && transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP) {
            LogUtil.info(TAG, "SameDeviceConnect started iap auth");
            mSameDeviceConnect.iap2AuthResult(resultCode);
            return ;
        }

        if (mUsbConnect.isActived()
            && (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP)) {
            mUsbConnect.iap2AuthResult(resultCode);
        } else if (mWiFiConnect.isActived()
            && (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_BT)) {
            mWiFiConnect.iap2AuthResult(resultCode);
        } else if (mWiFiConnect.isActived()
            && (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_WIFI)) {
            mWiFiConnect.iap2AuthResult(resultCode);
        }
    }

    /**
     * for wired carplay, bt connection updated.
     */
    public void btConnectionUpdated() {
        mUsbConnect.btConnectionUpdated();
    }

    /**
     * notify iap over wifi completed.
     *
     */
    public void notifyIapOverWiFiCompled() {
        mWiFiConnect.notifyIapOverWiFiCompled();
    }


    /**
     * Callback when the roleSwitch failed.
     *
     * @param linkDevice link device
     */
    public void onRoleSwitchFailed(DeviceMirrorDevice linkDevice) {
        mUsbConnect.onRoleSwitchFailed(linkDevice);
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need process this deattach event.
     *
     * @param linkDevice device deattached
     */
    public void onAppleDeviceDeAttach(DeviceMirrorDevice linkDevice) {
        LogUtil.info(TAG, "onAppleDeviceDeAttach");
        if (mSameDeviceConnect.isActived()) {
            mSameDeviceConnect.disconnect(linkDevice);
        } else if (mUsbConnect.isActived()) {
            mUsbConnect.onAppleDeviceDeAttach(linkDevice);
        } else {
            // For same device case: waiting device deattached.
            mSameDeviceConnect.onAppleDeviceDeAttach(linkDevice);
        }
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
        // CACAQ-19055.
        if (mWiFiConnect.isSessionEstablished()) {
            mWiFiConnect.notifyWifiConnectStatus(mac, status, txMac, reason);
        }
    }

    /**
     * notify usb bus start reset.
     */
    public void notifyUsbResetStarted() {
        mSameDeviceConnect.setIsUsbResetStarted();
    }

    /**
     * need disconnect iap over bt before ipod connection.
     */
    public void ipodConnectStarted() {
        // before start usb connection, iap over bt need be disconnected.
        mWiFiConnect.forceBtDisConnect();
    }

    /**
     * get SerialNumber.
     */
    public String getSerialNumber() {
        String deviceSerialNumber = null;
        if (mWiFiConnect != null) {
            deviceSerialNumber = mWiFiConnect.getSerialNumber();
        }
        return deviceSerialNumber;
    }

    /**
     * iPhone device supported CarPlay Attach.
     * CarPlay module may need transfor from wireless to wired.
     *
     * @param linkDevice device attached
     */
    public void onAppleDeviceAttach(DeviceMirrorDevice linkDevice) {
        String newSerialNumber = linkDevice.getUsbDevice().getSerialNumber();
        LogUtil.info(TAG, "serialNum is " + newSerialNumber);

        if (mWiFiConnect.isConnected()) {
            LogUtil.info(TAG, "serialNum of wireless carplay is "
                + mWiFiConnect.getSerialNumber());

            if (mWiFiConnect.getSerialNumber().equals(newSerialNumber)) {
                // For same device case: target device attached.
                mSameDeviceConnect.connect(linkDevice);
            } else {
                // For same device case: waiting device attached.
                mSameDeviceConnect.onAppleDeviceAttach(linkDevice);
            }
        } else {
            // For same device case: waiting device attached.
            mSameDeviceConnect.onAppleDeviceAttach(linkDevice);
        }
    }

    /**
     * Update usb serial number after wireless carplay connect.
     *
     * @param serialNumber usb serial number
     */
    public void updateSerialNumber(int devHandle, String serialNumber) {
        if (mWiFiConnect.isWirelessHandle(devHandle)) {
            // save usb serial number(received through iap over bt) to CarPlayWiFiConnect.
            mWiFiConnect.updateSerialNumber(serialNumber);
        } else {
            LogUtil.info(TAG, "This is not for wirelss connecting, do not notify to upper layer");
        }
    }

    /**
     * while same device wired cp is actived, the wireless cp disconnect.
     * the wired cp should change status.
     */
    public void notifySameDevStatusChange() {
        if (mSameDeviceConnect.isActived()) {
            LogUtil.info(TAG, "same device is actived");
            mSameDeviceConnect.notifySameDevStatusChange();
        }
    }

    /**
     * notify  CarPlay Capability Updated.
     */
    public void notifyCarPlayCapabilityUpdated(int deviceHandle, int capability) {
        // CACDF-135042 Ignore wireless Capability if current is usb connection
        if ((mCarPlayConnectManager != null) && (!mUsbConnect.isActived())) {
            mCarPlayConnectManager.notifyCarPlayCapabilityUpdated(deviceHandle, capability);
        } else {
            notifyWirelessCapabilityUpdated(deviceHandle, capability);
        }
    }

    /**
     * notify  CarPlay Availabilty Updated.
     */
    public void notifyCarPlayAvailabiltyUpdated(int deviceHandle, int capability,
        boolean isUsbCapabilty) {
        if (mCarPlayConnectManager != null) {
            mCarPlayConnectManager.notifyCarPlayAvailabiltyUpdated(deviceHandle,
                capability, isUsbCapabilty);
        }
    }

    /**
     * IapLib notify wireless capability status.
     *
     * @param deviceHandle indicates device handle.
     * @param capability indicates wifi capability.
     */
    public void notifyWirelessCapabilityUpdated(int deviceHandle, int capability) {
        // CACDF-93633 fix  wireless carplay capability be set wrongly.
        // case1:
        //    step1:wired carplay connect and enable wireless carplay capability(device A)
        //    step2:get wireless cp capability via iap over bt and disable wireless cp capability(device B)
        //    step3:start wired carplay connect(device A), will enable deviceB's capability incorrectly.
        // case2:
        //    step1:wireless carplay connect and enable wireless carplay capability(device A)
        //    step2:wired carplay connect and disable wireless carplay capability(devcie B)
        //          will disable deviceA's capability incorrectly.

        // To avoid this situation, we will compare the devicehandle of wificonnect,usbconnect
        // whether is same with the devicehandle from iap, if same, we set
        // wireless carplay capability by using the deviceid of current linkdevice.
        if (false == mWiFiConnect.notifyWirelessCapabilityUpdated(deviceHandle, capability)) {
            if (false == mUsbConnect.notifyWirelessCapabilityUpdated(deviceHandle, capability)) {
                LogUtil.info(TAG, "devicehandle all not find.");
            }
        }
    }

    /**
     * This command using to start iap authentication.
     */
    public void startIapInit(DeviceMirrorDevice device, int sessionType) {
    }

    /**
     * CACDF-35463 block iap access before iap inited ok.
     * This used to check if usb or wifi iap session inited ok.
     */
    public boolean checkIsIapSessionAvailable() {
        if ((mWiFiConnect.checkIsWifiIapSessionAvailable() && mWiFiConnect.isActived())
            || (mUsbConnect.checkIsUsbIapSessionAvailable() && mUsbConnect.isActived())) {
            LogUtil.info(TAG, "checkIsIapSessionAvailable is available");
            return true;
        }
        return false;
    }

    /**
     * This notify from IapService indicating iap session init completed.
     *
     * @param deviceId indicating session id.
     * @param transportMode 0:usb, 1:bt, 2:wifi.
     */
    public void notifyIapInitStatus(int deviceId, int transportMode) {
        // CACDF-35463 block iap access before iap inited ok.
        // notify iap inited ok event.
        mWiFiConnect.notifyIapInitStatus(transportMode);
        mUsbConnect.notifyIapInitStatus(transportMode);

        mIapSessionManager.notifyIapInitStatus(deviceId);
    }

    /**
     * notify bluetooth should disconnect
     */
    public void disableBluetooth(byte[] btAddr) {
        mWiFiConnect.disableBluetooth(btAddr);
    }

    /**
     * This command using to stop iap session.
     */
    public void startIapDeinit(int sessionType, byte[] btAddr) {
        mIapSessionManager.startIapDeinit(getLinkDevice(), sessionType, btAddr);
    }

    /**
     * This notify from IapService indicating iap session deinit completed.
     *
     * @param deviceId indicating session id.
     */
    public void notifyIapDeinitStatus(int deviceId) {
        mIapSessionManager.notifyIapDeinitStatus(deviceId);
    }

    /**
     * This api is used to get working handle.
     */
    public int getConnectedIapHandle() {
        return mIapSessionManager.getConnectedIapHandle();
    }

    /**
     * This notify from IapService indicating bt session completed.
     */
    public void btSessionCompleted() {

    }

    /**
     * The event is from CarPlayManager.
     * using to notify same dev connection wireless cp connected.
     */
    public void onConnectionStarted(DeviceMirrorDevice device) {
        if ((device != null) && (device.isWireLessLink())) {
            mSameDeviceConnect.wirelessCpConnected(device);
        }
    }

    /**
     * The event is from CarPlayManager.
     * using to notify same dev connection wireless cp disconnected.
     */
    public void onConnectionDestoryed(DeviceMirrorDevice device) {
        if ((device != null) && (device.isWireLessLink())) {
            mSameDeviceConnect.wirelessCpDisconnected();
        }
    }

    /**
     * onSessionEstablished CarPlayNativeCallback will call this event.
     */
    public void onSessionEstablished(boolean needShow, byte[] wifiMac) {
        if (mUsbConnect.isActived()) {
            mUsbConnect.onSessionEstablished(needShow);
        } else if (mWiFiConnect.isActived()) {
            mWiFiConnect.onSessionEstablished(needShow, wifiMac);
        } else {
            mWiFiConnect.stopSessionByResetAp(null);
        }
    }

    /**
     * carplaysession Client Connected notify.
     * to connect device.
     */
    public void onCarPlayClientConnected(CarPlayClient client) {
        LogUtil.info(TAG, "onCarPlayClientConnected, client =" + client);

        if (mUsbConnect.isActived()) {
            mUsbConnect.onUsbClientConnected(client);
        } else if (mWiFiConnect.isActived()) {
            // mWiFiConnect.onWifiClientConnected(client);
        } else {
            // do nothing
        }
    }

    /**
     * onSessionAbort CarPlayNativeCallback will call this event.
     * failsafe for CACDF-25392.
     */
    public void onSessionAbort() {
        if (mUsbConnect.isActived()) {
            mUsbConnect.onSessionAbort();
        } else if (mWiFiConnect.isActived()) {
            mWiFiConnect.onSessionAbort();
        }
    }

    /**
     * get linked device.
     * @return [description].
     */
    public DeviceMirrorDevice getLinkDevice() {
        LogUtil.info("CarPlayConnect", "getLinkDevice ");
        if (mSameDeviceConnect.isActived()) {
            return mSameDeviceConnect.getLinkDevice();
        } else if (mWiFiConnect.isActived()) {
            return mWiFiConnect.getLinkDevice();
        } else if (mUsbConnect.isActived()) {
            return mUsbConnect.getLinkDevice();
        }
        return null;
    }

    /**
     * get linked device.
     * @return [description].
     */
    public DeviceMirrorDevice getConnectedDevice() {
        LogUtil.info("CarPlayConnect", "getLinkDevice ");
        if (mWiFiConnect.isActived()) {
            return mWiFiConnect.getLinkDevice();
        } else if (mUsbConnect.isActived()) {
            return mUsbConnect.getLinkDevice();
        }
        return null;
    }

    /**
     * Get device during wireless carplay connecting.
     */
    public DeviceMirrorDevice getWiFiConnectLinkDevice() {
        if (mWiFiConnect.isActived() && !mWiFiConnect.isConnected()) {
            return mWiFiConnect.getLinkDevice();
        }
        return null;
    }

    /**
     * Get device during wired carplay connecting.
     */
    public DeviceMirrorDevice getUsbConnectLinkDevice() {
        if (mUsbConnect.isActived()) {
            return mUsbConnect.getLinkDevice();
        }
        return null;
    }

    /**
     * Get the Wi-Fi mac address of MD.
     */
    public byte[] getWifiMacOfMd() {
        if (mWiFiConnect != null) {
            return mWiFiConnect.getWifiMacOfMd();
        } else {
            return null;
        }
    }

    /**
     * device wifi mac notification.
     */
    public void onCpClientMacAddrRecv(byte[] wifiMac) {
        if (mWiFiConnect.isActived()) {
            mWiFiConnect.onCpClientMacAddrRecv(wifiMac);
        }
    }

    /**
     * Check if cp session established failed.
     */
    public boolean checkCpSessionFailed() {
        return mWiFiConnect.checkCpSessionFailed();
    }

    /**
     * Received notification of iap_deinit block.
     */
    public void notifyIapDeinitBlock() {
        if (mUsbConnect.isActived()) {
            mUsbConnect.notifyIapDeinitBlock();
        } else if (mSameDeviceConnect.isActived()) {
            mSameDeviceConnect.notifyIapDeinitBlock();
        }
    }

    /**
     * onSessionEstablishFailed CarPlayNativeCallback will call this event.
     */
    public void onSessionEstablishFailed() {
        if (mUsbConnect.isActived()) {
            mUsbConnect.onSessionEstablishFailed();
        } else if (mWiFiConnect.isActived()) {
            mWiFiConnect.onSessionEstablishFailed();
        }
    }

    /**
     * onSessionClosed CarPlayNativeCallback will call this event.
     */
    public void onSessionClosed() {
        if (mUsbConnect.isActived()) {
            mUsbConnect.onSessionClosed();
        } else if (mWiFiConnect.isActived()) {
            mWiFiConnect.onSessionClosed();
        } else {
            mWiFiConnect.setSessionStopStatus(false);
        }
    }

    /**
     * session timeout because of bonjourA timeout.
     */
    public void onSessionBonjourTimeout() {
        mWiFiConnect.onSessionBonjourTimeout();
    }

    /**
     * CACDF-43596.
     * upCarPlayNetInf.
     */
    public void upCarPlayNetInf(int usbPort) {
        mUsbConnect.upCarPlayNetInf(usbPort);
    }

    /**
     * need to force bt disconnect after ign off.
     */
    public void vehicleIgnOff() {
        mWiFiConnect.forceBtDisConnect();
    }

    /**
     * CarPlay Availabilty Updated.
     */
    public void carPlayAvailabiltyUpdated(boolean isUsbCapabilty) {
        if (mCarPlayManager != null) {
            mCarPlayManager.carPlayAvailabiltyUpdated(isUsbCapabilty);
        }
    }

    /**
     * on Client Notification.
     */
    public void onClientNotification(int notification, CarPlayClient client) {
        if (mCarPlayConnectManager != null) {
            mCarPlayConnectManager.onClientNotification(notification, client);
        }
    }

    /**
     * bt CarPlay Addr Updated.
     */
    public void btCarPlayAddrUpdated(String btAddr) {
        if (mCarPlayConnectManager != null) {
            mCarPlayConnectManager.btCarPlayAddrUpdated(btAddr);
        }
    }

    /**
     * Sync Connection Idle Status.
     */
    public void syncConnectionIdleStatus(int linkType, DeviceMirrorDevice device) {
        if (mCarPlayConnectManager != null) {
            mCarPlayConnectManager.syncConnectionIdleStatus(linkType, device);
        }
    }
}

