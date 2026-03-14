/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AapBluetoothManager.java
/// @brief    AapBluetoothManager.
/// @details  Dealing with Bluetooth related operations.
/// @version 1.0
/// @author  zhangshuo
/// @date    2018-06-08
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-06-08               zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothAdapter;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

import com.google.android.projection.protocol.BluetoothEndpoint;
import com.google.android.projection.proto.Protos.BluetoothPairingMethod;
import com.google.android.projection.proto.Protos.MessageStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothDeviceInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink.GalIntegration;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.common.AapConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.PhoneNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.RfcommConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.audiofocus.StateManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapController;

public class AapBluetoothManager {
    private static final  String TAG = AapBluetoothManager.class.getSimpleName();
    private static final int BLUETOOTH_AUTH_DATA = 1;
    private static final int AUTH_DATA_NUM = 6;
    private static final int BLUETOOTH_RECONNECT_HFP_DELAY = 2;
    private static final int BLUETOOTH_AUTH_DELAY_TIME = 30000;
    private static final int BLUETOOTH_RECONNECT_HFP_TIME = 7000;
    private static AapBluetoothManager mAapBluetoothManager = null;
    private AapController mAapController;
    private ResourceManager mResourceManager;
    private BluetoothController mBluetoothController = null;
    private BluetoothDeviceInfo mBluetoothDeviceInfo = null;
    private GalIntegration mGal = null;
    private PhoneCallStatusListener mPhoneCallStatusListener = null;
    private ArrayList<BluetoothDeviceInfo> mBlueDeviceList
        = new ArrayList<BluetoothDeviceInfo>();
    private boolean mIsRevWifiStartResponse = false;
    private boolean mIsSetBtVisiable = false;
    private boolean mIsCheckA2dpConnected = false;
    private boolean mIsWireConnect = false;
    private boolean mIsFirstCheck = false;
    private String mPhoneAddress = null;
    private AapPairState mPairState;
    private Set<String> mProfileConnectedSet = new HashSet<String>();
    /**
     * The phone bluetooth device which is connected vehicle via USB.
     */
    private BluetoothDeviceInfo mCurrPhoneBtDevice;

    /**
     * Aap pair state.
     */
    enum AapPairState {
        PAIR_STATE_INVISIBLE,
        PAIR_STATE_VISIBLE,
        PAIR_STATE_CONNECTED,
        PAIR_STATE_WAITING_CALL_IDLE,
        PAIR_STATE_CALL_IDLE,
        PAIR_STATE_DEVICE_CHANGED,
    }

    /**
     * init wireless phone address of Md.
     */
    public void initWirelessPhoneAddr() {
        mPhoneAddress = getWirelessAaBtAddr();
        LogUtil.info(TAG, "initWirelessPhoneAddr mPhoneAddress: " + mPhoneAddress);
    }

    /**
     * Set connect type.
     */
    public void setConnectType(boolean isWire) {
        mIsWireConnect = isWire;
        mIsFirstCheck = true;
    }

    /**
     * Get phone address of Md.
     */
    public String getPhoneAddress() {
        LogUtil.info(TAG, "getPhoneAddress mPhoneAddress: " + mPhoneAddress);
        return mPhoneAddress;
    }

    public BluetoothEndpoint.BluetoothEventListener bluetoothEventListener =
            new BluetoothEndpoint.BluetoothEventListener() {
        @Override
        public void onPairingRequest(String phoneAddress, int pairingMethod) {
            LogUtil.debug(TAG, "Md onPairingRequest start: phoneAddress="
                + phoneAddress + " pairingMethod===" + pairingMethod);
            removeReconnectMessage(MESSAGE_RECONNECT_HFP);
            removeMessage(BLUETOOTH_RECONNECT_HFP_DELAY);
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (bluetoothAdapter != null) {
                try {
                    BluetoothDevice blueDevice = bluetoothAdapter.getRemoteDevice(phoneAddress);
                    if (blueDevice != null) {
                        if (isA2dpConnected(blueDevice)) {
                            LogUtil.debug(TAG, "Md onPairingRequest set self a2dp true");
                            setSelfA2dpConnected(true);
                        }
                    }
                } catch (IllegalArgumentException exception) {
                    LogUtil.warning(TAG, "onPairingRequest IllegalArgumentException");
                }
            }
            if (!mIsCheckA2dpConnected) {
                mIsCheckA2dpConnected = true;
                if (getSelfA2dpConnected()) {
                    LogUtil.info(TAG, "Self A2dp is connected, check need request AA focus");
                    AapController.getInstance().checkAndRequestAaAudio();
                }
            }
            handleMdPairingRequest(phoneAddress, pairingMethod);
            PhoneNotificationController.getInstance().updatePairingRequest(phoneAddress);
            LogUtil.debug(TAG, "Md onPairingRequest start end");
        }

        @Override
        public void onAuthenticationResult(int status) {
            LogUtil.info(TAG,"Md onAuthenticationResult status: " + status);
            removeMessage(BLUETOOTH_AUTH_DATA);
            if (mBluetoothController != null) {
                if (status == MessageStatus.STATUS_SUCCESS.getNumber()) {
                    mBluetoothController.requestSetMdAuthState(true);
                } else {
                    mBluetoothController.requestSetMdAuthState(false);
                }
            }
        }
    };

    /**
     * Handle Md Pairing Request in thread.
     */
    private void handleMdPairingRequest(final String phoneAddress,
        final int pairingMethod) {
        new Thread() {
            public void run() {
                if (mBluetoothController != null) {
                    try {
                        BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
                        String deviceName = bluetoothAdapter.getRemoteDevice(phoneAddress).getName();
                        LogUtil.info(TAG,"Md onPairingRequest deviceName:" + deviceName);
                        mBluetoothController.onMergeDevice(deviceName, phoneAddress);
                    } catch (IllegalArgumentException exception) {
                        LogUtil.warning(TAG, "handleMdPairingRequest IllegalArgumentException");
                    }
                    mPhoneAddress = phoneAddress;
                    //mBlueDeviceList = requestGetConnectedBtDevices(mPhoneAddress);
                    mCurrPhoneBtDevice = mBluetoothController
                            .getConnectedPhoneBluetoothDeviceInfo(mPhoneAddress);
                }
                mPairState = AapPairState.PAIR_STATE_INVISIBLE;
                mBluetoothDeviceInfo = requestGetCallInfo();
                LogUtil.info(TAG,"mBluetoothDeviceInfo " + mBluetoothDeviceInfo);
                if (mCurrPhoneBtDevice != null) {
                    LogUtil.info(TAG,"callState:" + mCurrPhoneBtDevice.getCallState());
                    if (mCurrPhoneBtDevice.getCallState()
                            == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) { //calling
                        setCallAvailabilityStatus();
                    } else { //no calling
                        //requestDisconnectOtherDevice(mPhoneAddress);
                        setReadyToPaired();
                    }
                }
            }
        }.start();
    }

    /**
     * Set car ready to paired.
     */
    private void setReadyToPaired() {
        if (mAapController != null && !mAapController.isAapConnected()) {
            LogUtil.info(TAG, "setReadyToPaired, AA is not connected return!");
            return;
        }
        LogUtil.info(TAG,"setReadyToPaired is invoke!");
        if (mCurrPhoneBtDevice != null) {
            if (mPhoneAddress != null
                && mGal != null
                && mGal.bluetooth != null) {
                LogUtil.info(TAG,"setReadyToPaired  mPhoneAddress:" + mPhoneAddress);
                if (mCurrPhoneBtDevice.isHfpConnected()) { //hfp connected
                    if (mAapController != null && mAapController.isAapConnected()) {
                        mGal.bluetooth.onReadyForPairing(true);
                    }
                    mPairState = AapPairState.PAIR_STATE_CONNECTED;
                    LogUtil.info(TAG,"setReadyToPaired hfp connected");
                    // requestDisconnectOtherDevice(mPhoneAddress);
                } else {
                    if (mCurrPhoneBtDevice.isPaired()) { // paired
                        requestSetHuVisible(mPhoneAddress);
                        if (mAapController != null && mAapController.isAapConnected()) {
                            mGal.bluetooth.onReadyForPairing(true);
                        } else {
                            LogUtil.info(TAG,"setReadyToPaired isPaired, AA is not connected");
                            requestSetHuInvisible(mPhoneAddress);
                            return;
                        }
                        mPairState = AapPairState.PAIR_STATE_VISIBLE;
                        LogUtil.info(TAG,"setReadyToPaired isPaired");
                        //add 20190131 HU connect MD hfp connection.
                        connectMdHfp(mPhoneAddress);
                    } else { //unpaired
                        // CACDF-6565 Don't need to delete max BT device
                        /*
                        if (mBluetoothController != null) {
                            if (mBluetoothController.checkMaxBluetoothDevices()) {
                                LogUtil.info(TAG,"The max bt device and deleteUselessBtDevice");
                                mBluetoothController.deleteUselessBtDevice();
                            }
                        }
                        */
                        requestSetHuVisible(mPhoneAddress);
                        if (mAapController != null && mAapController.isAapConnected()) {
                            mGal.bluetooth.onReadyForPairing(false);
                        } else {
                            LogUtil.info(TAG,"setReadyToPaired unpaired, AA is not connected");
                            requestSetHuInvisible(mPhoneAddress);
                            return;
                        }
                        mPairState = AapPairState.PAIR_STATE_VISIBLE;
                        LogUtil.info(TAG,"setReadyToPaired unpaired");
                    }
                }
                requestDisconnectOtherDevice(mPhoneAddress);
            }
        }
    }

    /**
     * other phone in calling ,set call availabe false.
     */
    private void setCallAvailabilityStatus() {
        LogUtil.info(TAG,"setCallAvailabilityStatus is invoke mPhoneAddress:"
            + mPhoneAddress + " mBluetoothDeviceInfo:" + (mBluetoothDeviceInfo != null));
        if (mBluetoothDeviceInfo != null) {
            if (mBluetoothDeviceInfo.getAddress() != null && mPhoneAddress != null) {
                if (!mPhoneAddress.equals(mBluetoothDeviceInfo.getAddress())) {
                    //other device.
                    if (mAapController != null && mAapController.isAapConnected()) {
                        mGal.setCallAvailability(false);
                    }
                    LogUtil.info(TAG,"setCallAvailabilityStatus other device.");
                } else {
                    LogUtil.info(TAG, "setCallAvailabilityStatus in call, show hmi: "
                        + (mAapController != null)
                        + " mIsFirstCheck:" + mIsFirstCheck
                        + " mIsWireConnect:" + mIsWireConnect);
                    if (mAapController != null) {
                        if (mIsFirstCheck) {
                            mIsFirstCheck = false;
                            if (mIsWireConnect) {
                                mAapController.showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_PHONE);
                            }
                        }
                    }
                }
            }
        }
        setReadyToPaired();
    }

    /**
     * Singleton function.
     * @return AapBluetoothManager.
     */
    public static synchronized AapBluetoothManager getInstance() {
        if (mAapBluetoothManager == null) {
            mAapBluetoothManager = new AapBluetoothManager();
        }
        return mAapBluetoothManager;
    }

    /**
     * Constructor of Aap Bluetooth Manager.
     */
    private AapBluetoothManager() {
        mGal = GalIntegration.getInstance();
        mPairState = AapPairState.PAIR_STATE_INVISIBLE;
    }

    /**
     * Set resource controller.
     */
    public void setResourceManager(ResourceManager rm) {
        mResourceManager = rm;
    }

    /**
     * Set aap controller.
     */
    public void setAapController(AapController aapController) {
        mAapController = aapController;
    }

    /**
     * Set Bluetooth controller.
     */
    public void setBluetoothController(BluetoothController bluetoothController) {
        mBluetoothController = bluetoothController;
    }

    /**
     * Check current device call state.
     */
    public boolean isCurrentDeviceCalling() {
        BluetoothDeviceInfo bluetoothDeviceInfo = requestGetCallInfo();
        LogUtil.verbose(TAG,"isCurrentDeviceCalling mPhoneAddress:" + mPhoneAddress);
        if (bluetoothDeviceInfo != null
            && mPhoneAddress != null
            && bluetoothDeviceInfo.getAddress() != null
            && bluetoothDeviceInfo.getAddress().equals(mPhoneAddress)
            && bluetoothDeviceInfo.getCallState()
                == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
            LogUtil.verbose(TAG,"isCurrentDeviceCalling is in calling!");
            return true;
        } else {
            LogUtil.verbose(TAG,"isCurrentDeviceCalling is in idle!");
            return false;
        }
    }

    /**
     * Get self A2DP connected flag.
     * @return true: self A2dp is connected false: self A2dp is not connected.
     */
    public boolean getSelfA2dpConnected() {
        if (mBluetoothController != null) {
            return mBluetoothController.getSelfA2dpConnected();
        }
        return false;
    }

    /**
     * Set self A2DP connected flag.
     */
    public void setSelfA2dpConnected(boolean selfA2dpConnected) {
        if (mBluetoothController != null) {
            mBluetoothController.setSelfA2dpConnected(selfA2dpConnected);
        }
    }

    /**
     * check self A2DP is connected.
     */
    public boolean isA2dpConnected(BluetoothDevice device) {
        if (mBluetoothController != null) {
            return mBluetoothController.isA2dpConnected(device);
        }
        return false;
    }

    /**
     * get bluetooth pairing method.
     * @return BluetoothPairingMethod.
     */
    public int[]  getSupportedBluetoothPairingMethods() {
        return new int[] {
            BluetoothPairingMethod.BLUETOOTH_PAIRING_NUMERIC_COMPARISON.getNumber()
        };
    }

    /**
     * get Car Bluetooth Address.
     * @return String CarBluetoothAddress.
     */
    public String getCarBluetoothAddress() {
        LogUtil.verbose(TAG,"getCarBluetoothAddress is invoke");
        if (mBluetoothController != null) {
            return mBluetoothController.getCarBluetoothAddress();
        }
        return null;
    }

    /**
     * get Car Call info include address and call state.
     * @return BluetoothDeviceInfo.
     */
    public BluetoothDeviceInfo requestGetCallInfo() {
        LogUtil.verbose(TAG,"requestGetCallInfo is invoke");
        if (mBluetoothController != null) {
            return mBluetoothController.requestGetCallInfo();
        }
        return null;
    }

    /**
     * Request Disconnect all A2dp.
     */
    public void requestDisconnectAllA2dp(String phoneAddress) {
        LogUtil.verbose(TAG,"requestDisconnectAllA2dp is invoke");
        if (mBluetoothController != null) {
            mBluetoothController.requestDisconnectAllA2dp(phoneAddress);
        }
    }

    /**
     * Request Disconnect A2dp.
     */
    public void requestDisconnectA2dp(String btAddress) {
        LogUtil.verbose(TAG,"requestDisconnectA2dp is invoke");
        if (mBluetoothController != null) {
            mBluetoothController.requestDisconnectA2dp(btAddress);
        }
    }

    /**
     * Request Disconnect Other Hfp.
     */
    public void requestDisconnectOtherDevice(String phoneAddress) {
        LogUtil.verbose(TAG,"requestDisconnectOtherDevice is invoke");
        if (mBluetoothController != null) {
            mBluetoothController.requestDisconnectOtherDevice(phoneAddress);
        }
    }

    /**
     * Request set Hu BT visible.
     */
    public void requestSetHuVisible(String phoneAddress) {
        LogUtil.verbose(TAG,"requestSetHuVisible is mIsSetBtVisiable:"
            + mIsSetBtVisiable);
        mIsSetBtVisiable = true;
        if (mBluetoothController != null) {
            mBluetoothController.requestSetHuVisible(phoneAddress);
        }
    }

    /**
     * Request set Hu BT invisible.
     */
    public void requestSetHuInvisible(String phoneAddress) {
        LogUtil.verbose(TAG,"requestSetHuInvisible is mIsSetBtVisiable:"
            + mIsSetBtVisiable);
        if (mIsSetBtVisiable) {
            mIsSetBtVisiable = false;
            if (mBluetoothController != null) {
                mBluetoothController.requestSetHuInvisible(phoneAddress);
            }
        }
    }

    /**
     * Request Disable BT Connection.
     */
    public void requestDisableBtConnection() {
        LogUtil.verbose(TAG,"requestDisableBtConnection is invoke");
        if (mBluetoothController != null) {
            mBluetoothController.requestDisableBtConnection();
        }
    }

    /**
     * Request enable BT Connection.
     */
    public void requestEnableBtConnection() {
        LogUtil.verbose(TAG,"requestEnableBtConnection is invoke");
        if (mBluetoothController != null) {
            mBluetoothController.requestEnableBtConnection();
        }
    }

    /**
     * Request Reconnect  A2dp.
     */
    public void requestReconnectA2dp(String phoneAddress) {
        LogUtil.verbose(TAG,"requestReconnectA2dp is invoke");
        if (mBluetoothController != null) {
            mBluetoothController.requestReconnectA2dp(phoneAddress);
        }
    }

    /**
     * The request of enable bluetooth connection.
     */
    public ArrayList<BluetoothDeviceInfo>
        requestGetConnectedBtDevices(String phoneAddress) {
        LogUtil.verbose(TAG,"requestGetConnectedBtDevices is invoke");
        ArrayList<BluetoothDeviceInfo>  bluetoothDeviceInfoList = null;
        if (mBluetoothController != null) {
            bluetoothDeviceInfoList = mBluetoothController
                    .requestGetConnectedBtDevices(phoneAddress);
        }
        return bluetoothDeviceInfoList;
    }

    /**
     * This method is only used by Aap.
     * ims Phone status change.
     *
     * @param status ims phone status.
     */
    public void onImsPhoneCallState(BluetoothConst.BtPhoneStatus status) {
        LogUtil.verbose(TAG,"onImsPhoneCallState is invoke status:" + status);
        if (mPhoneCallStatusListener != null) {
            mPhoneCallStatusListener.notifyImsPhoneStatus(status);
        }
    }

    /**
     * Bt Phone status change.
     * @param status.
     */
    public void onPhoneStatusChange(String address,
                BluetoothConst.BtPhoneStatus status) {
        LogUtil.verbose(TAG,"onPhoneStatusChange status = " + status
            + " address:" + address);
        if ((address != null
            && mPhoneAddress != null
            && !address.equals(mPhoneAddress)) || address == null) {
            if (mAapController != null && mAapController.isAapConnected()) {
                if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                    mGal.setCallAvailability(true);
                } else {
                    mGal.setCallAvailability(false);
                }
            }
        }
        if (address != null
            && mPhoneAddress != null
            && address.equals(mPhoneAddress)
            && mResourceManager != null) {
            if (mResourceManager.isInScreenOff()
                && status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                LogUtil.info(TAG, "onPhoneStatus: phone run need turn screen on");
                mResourceManager.setDeviceMirroringRunning(true);
                StateManager.getInstance().setPhoneRunningInScreenOffState(true);
            } else if (status == BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                // CACDF-28066 Don't screen off the HU is the user changes UI
                if (StateManager.getInstance().getPhoneRunningInScreenOffState()) {
                    if (StateManager.getInstance().isVideoShowing()) {
                        LogUtil.info(TAG, "onPhoneStatus: phone end need turn screen off");
                        mResourceManager.setDeviceMirroringRunning(false);
                    }
                }
                StateManager.getInstance().setPhoneRunningInScreenOffState(false);
            }
        }
        if (mPhoneCallStatusListener != null) {
            mPhoneCallStatusListener.notifyBtPhoneStatus(status);
        }
    }

    /**
     * Bt pair request with address and pinCode.
     * @param address.
     * @param pinCode.
     */
    public boolean onPairRequest(String address, String pinCode) {
        LogUtil.verbose(TAG, "onPairRequest address = " + address
            + " | pinCode = " + pinCode);
        if (mPhoneAddress != null
            && mPhoneAddress.equals(address)
            && mGal != null
            && mGal.bluetooth != null) {
            String sendPinCode = pinCode;
            if (pinCode != null) {
                if (pinCode.length() < AUTH_DATA_NUM) {
                    sendPinCode = "000000" + sendPinCode;
                    sendPinCode = sendPinCode.substring(sendPinCode.length() - AUTH_DATA_NUM);
                }
            }
            LogUtil.verbose(TAG, "onPairRequest sendPinCode = " + sendPinCode);
            if (mAapController != null && mAapController.isAapConnected()) {
                mGal.bluetooth.sendAuthData(sendPinCode,
                    BluetoothPairingMethod.BLUETOOTH_PAIRING_NUMERIC_COMPARISON
                    .getNumber());
            } else {
                LogUtil.verbose(TAG, "onPairRequest AA is not connected return");
                return false;
            }
            mPairState = AapPairState.PAIR_STATE_VISIBLE;
            if (!hasMessage(BLUETOOTH_AUTH_DATA)) {
                sendEmptyMessageDelayed(BLUETOOTH_AUTH_DATA,
                    BLUETOOTH_AUTH_DELAY_TIME);
            }
            return true;
        }
        return false;
    }

    /**
     * Bt profile change.
     * @param address.
     * @param profile.
     * @param status.
     */
    public void onProfileChange(String address,
        String profile, BluetoothConst.ProfileStatus status) {
        boolean isConnected = false;
        if (mAapController != null) {
            isConnected = mAapController.isAapConnected();
        }
        LogUtil.verbose(TAG,"onProfileChange address: " + address
            + " profile: " + profile + " status: "
            + status + " AA connect:" + isConnected);
        if (isConnected) {
            if (mPairState == AapPairState.PAIR_STATE_VISIBLE
                && address != null
                && mPhoneAddress != null
                && address.equals(mPhoneAddress)) {
                if (profile != null
                    && profile.equals(BluetoothConst.BT_HFP_PROFILE_STR)
                    && status == BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED) {
                    if (mBluetoothController != null) {
                        try {
                            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
                            String deviceName = bluetoothAdapter.getRemoteDevice(mPhoneAddress).getName();
                            LogUtil.info(TAG,"Md onPairingRequest deviceName:" + deviceName);
                            mBluetoothController.onUpdateBtDevice(deviceName, mPhoneAddress);
                            LogUtil.info(TAG,"hfp connect remove delay reconnect after bind");
                        } catch (IllegalArgumentException exception) {
                            LogUtil.warning(TAG, "onProfileChange IllegalArgumentException");
                        }
                        removeMessage(BLUETOOTH_RECONNECT_HFP_DELAY);
                    }
                    mPairState = AapPairState.PAIR_STATE_CONNECTED;
                    requestSetHuInvisible(mPhoneAddress);
                    // requestDisconnectOtherDevice(mPhoneAddress);
                    LogUtil.info(TAG,"hfp connect add address:" + address);
                    mProfileConnectedSet.add(address);
                }
            }

            //add 20190130 new requiremnt of reconect hfp connection of current connected device
            // when hfp disconnect.
            if (BluetoothConst.BT_HFP_PROFILE_STR.equals(profile)
                    && status == BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED) {
                boolean hfpConnected = mProfileConnectedSet.contains(address) ? true : false;
                LogUtil.info(TAG, "hfp disconnect is connected before:" + hfpConnected);
                if (hfpConnected) {
                    LogUtil.info(TAG,"hfp disconnect remove address:" + address);
                    mProfileConnectedSet.remove(address);
                    reConnectHfp(address);
                }
            }

            // CACDF-148058 Add call disconnect A2DP when A2DP connected during wireless AA connect.
            if (BluetoothConst.BT_A2DP_PROFILE_STR.equals(profile)
                    && status == BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED) {
                String currBtAddr = getWirelessAaBtAddr();
                if (currBtAddr != null && currBtAddr.equals(address)) {
                    disconnectWirelessAaA2dp();
                }
            }
        } else {
            if (profile != null
                    && profile.equals(BluetoothConst.BT_HFP_PROFILE_STR)) {
                if (status == BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED) {
                    LogUtil.info(TAG,"hfp disconnect AA is not connect remove address:" + address);
                    mProfileConnectedSet.remove(address);
                } else if (status == BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED) {
                    LogUtil.info(TAG,"hfp connect AA is not connect add address:" + address);
                    mProfileConnectedSet.add(address);
                }
            }
        }
    }

    private void reConnectHfp(String phoneAddress) {
        boolean isAapMode = isAapMode();
        LogUtil.info(TAG,"reConnectHfp isAapMode :" + isAapMode
                + " phoneAddress:" + phoneAddress);
        if (isAapMode && mCurrPhoneBtDevice != null) {
            String currPhoneAddres = mCurrPhoneBtDevice.getAddress();
            LogUtil.info(TAG,"currPhoneAddres :" + currPhoneAddres);
            if (!TextUtils.isEmpty(currPhoneAddres) && currPhoneAddres.equals(phoneAddress)) {
                removeReconnectMessage(MESSAGE_RECONNECT_HFP);
                Message message = Message.obtain();
                message.what = MESSAGE_RECONNECT_HFP;
                message.obj = phoneAddress;
                sendReconnectMessageDelayed(message, RECONNECT_HFP_DELAY);
            }
        }
    }

    private static final int MESSAGE_RECONNECT_HFP = 0;
    private static final int RECONNECT_HFP_DELAY = 1000;
    private static final int TIMEOUT_RECONNECT_HFP = 5000;
    private static final long TIME_RECONNECT_INTERAL = 6000;

    /**
     * PhoneCallStatusListener.
     */
    public interface PhoneCallStatusListener {
        public void notifyImsPhoneStatus(
            BluetoothConst.BtPhoneStatus phoneStatus);

        public void notifyBtPhoneStatus(
            BluetoothConst.BtPhoneStatus phoneStatus);
    }

    /**
     * Register ImsCall Status Listener.
     *
     * @param ImsCallStatusListener.
     */
    public void registerPhoneCallStatusListener(
        PhoneCallStatusListener phoneCallStatusListener) {
        mPhoneCallStatusListener = phoneCallStatusListener;
    }

    /**
     * unRegister ImsCall Status Listener.
     *
     */
    public void unRegisterPhoneCallStatusListener() {
        mPhoneCallStatusListener = null;
    }

    /**
     * Disconnect aap connection.
     */
    public void onDisconnected() {
        setSelfA2dpConnected(false);
        mIsCheckA2dpConnected = false;
        mCurrPhoneBtDevice = null;
        mPhoneAddress = null;
        removeMessage(BLUETOOTH_AUTH_DATA);
        removeMessage(BLUETOOTH_RECONNECT_HFP_DELAY);
        removeReconnectMessage(MESSAGE_RECONNECT_HFP);
    }

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            onReceiveMessage(msg);
        }
    };

    private void onReceiveMessage(Message msg) {
        if (msg != null) {
            int what = msg.what;
            LogUtil.info(TAG,"onReceiveMessage what:" + what);
            if (what == MESSAGE_RECONNECT_HFP) {
                if (mBluetoothController != null && isAapMode()) {
                    String phoneAddress = (String)msg.obj;
                    boolean isHfpConnected = isHfpConnectedByDevice(phoneAddress);
                    LogUtil.info(TAG,"phoneAddress:" + phoneAddress + " obj:" + msg.obj
                            + " isHfpConnected:" + isHfpConnected);
                    if (!isHfpConnected && mAapController != null && mAapController.isAapConnected()) {
                        connectMdHfp(phoneAddress);
                        removeMessage(BLUETOOTH_RECONNECT_HFP_DELAY);
                        Message message = Message.obtain();
                        message.what = MESSAGE_RECONNECT_HFP;
                        message.obj = phoneAddress;
                        removeReconnectMessage(MESSAGE_RECONNECT_HFP);
                        sendReconnectMessageDelayed(message,TIME_RECONNECT_INTERAL);
                    }
                }
            }
        }
    }

    private boolean isHfpConnectedByDevice(String phoneAddress) {
        boolean isHfpConnected = false;
        if (mBluetoothController != null) {
            BluetoothDeviceInfo btDeviceInfo = mBluetoothController
                    .getConnectedPhoneBluetoothDeviceInfo(phoneAddress);
            if (btDeviceInfo != null && btDeviceInfo.isHfpConnected()) {
                isHfpConnected = true;
            }
        }
        return isHfpConnected;
    }

    private void connectMdHfp(String phoneAddress) {
        if (mBluetoothController != null) {
            LogUtil.info(TAG,"connectMdHfp phoneAddress:" + phoneAddress);
            mPairState = AapPairState.PAIR_STATE_VISIBLE;
            mBluetoothController.connectHfp(phoneAddress);
        }
    }

    private boolean isAapMode() {
        boolean isAapMode = false ;
        List<DeviceMirrorDevice> deviceList = null;
        if (mBluetoothController != null) {
            deviceList = mBluetoothController.getCurrConnectedDeviceList();
        }
        if (deviceList != null && !deviceList.isEmpty()) {
            for (DeviceMirrorDevice device:deviceList) {
                if (device != null) {
                    if (device.getCurrentMode() == DeviceMirrorConst.DeviceMirrorMode
                            .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                        isAapMode = true;
                        break;
                    }
                }
            }
        }
        LogUtil.debug(TAG, "isAapMode: " + isAapMode);
        return isAapMode;
    }

    /**
     * Get wireless AA bt Addr.
     */
    public String getWirelessAaBtAddr() {
        LogUtil.verbose(TAG,"getWirelessAaBtAddr");
        String btAddress = null;
        if (mAapController != null) {
            DeviceMirrorDevice currentDevice = mAapController.getCurrentDevice();
            if (currentDevice != null && currentDevice.isWireLessLink()) {
                BluetoothDevice btDevice = currentDevice.getBluetoothDevice();
                if (btDevice != null && btDevice.getAddress() != null) {
                    btAddress = btDevice.getAddress();
                }
            }
        }
        LogUtil.verbose(TAG,"getWirelessAaBtAddr btAddress:" + btAddress);
        return btAddress;
    }

    /**
     * Disconnect wireless A2DP.
     */
    public void disconnectWirelessAaA2dp() {
        String currAaBtAddress = getWirelessAaBtAddr();
        LogUtil.verbose(TAG,"disconnectWirelessAaA2dp currAaBtAddress:" + currAaBtAddress);
        if (currAaBtAddress != null) {
            requestDisconnectA2dp(currAaBtAddress);
        }
    }

    /**
     * The bond state of bluetooth changed.
     * @param state bond state.
     */
    public void onBluetoothBondStateChanged(int state,BluetoothDevice device) {
        String address = "";
        if (device != null) {
            address = device.getAddress();
        }
        boolean isAapMode = isAapMode();
        LogUtil.info(TAG, "onBluetoothBond state:" + state + " address:" + address);
        LogUtil.info(TAG, "onBluetoothBond mPhoneAddress:" + mPhoneAddress
            + " isAapMode:" + isAapMode);
        if (isAapMode && !TextUtils.isEmpty(mPhoneAddress) && mPhoneAddress.equals(address)
                && state == BluetoothDevice.BOND_BONDED) {
            removeMessage(BLUETOOTH_RECONNECT_HFP_DELAY);
            sendEmptyMessageDelayed(BLUETOOTH_RECONNECT_HFP_DELAY, BLUETOOTH_RECONNECT_HFP_TIME);
        }
    }

    private Handler mPairReuquestHander = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            if (msg.what == BLUETOOTH_AUTH_DATA) {
                if (mBluetoothController != null) {
                    LogUtil.info(TAG,"Md not auth in 30s show failed popoup");
                    mBluetoothController.requestSetMdAuthState(false);
                    mBluetoothController.requestShowAuthFailedPop();
                }
            } else if (msg.what == BLUETOOTH_RECONNECT_HFP_DELAY) {
                LogUtil.info(TAG, "Hfp is not connect need reconnect after bond 7s");
                if (mPhoneAddress != null) {
                    boolean isHfpConnected = isHfpConnectedByDevice(mPhoneAddress);
                    LogUtil.info(TAG,"phoneAddress:" + mPhoneAddress
                            + " isHfpConnected:" + isHfpConnected);
                    if (!isHfpConnected && mAapController != null && mAapController.isAapConnected()) {
                        connectMdHfp(mPhoneAddress);
                        if (hasReconnectMessage(MESSAGE_RECONNECT_HFP)) {
                            LogUtil.info(TAG,"Has reconnect message and send reconnect message");
                            Message message = Message.obtain();
                            message.what = MESSAGE_RECONNECT_HFP;
                            message.obj = mPhoneAddress;
                            removeReconnectMessage(MESSAGE_RECONNECT_HFP);
                            sendReconnectMessageDelayed(message, TIME_RECONNECT_INTERAL);
                        }
                    }
                }
            }
        }
    };

    /**
     * Send reconnect messag delay.
     */
    private void sendReconnectMessageDelayed(Message message, long delayTime) {
        if (mHandler != null) {
            if (mAapController != null && mAapController.isAapConnected()) {
                LogUtil.info(TAG, "sendReconnectMessageDelayed message:" + message);
                mHandler.sendMessageDelayed(message, delayTime);
            } else {
                LogUtil.info(TAG, "sendReconnectMessageDelayed AA is not connect");
            }
        }
    }

    /**
     * Remove reconnect message.
     */
    private void removeReconnectMessage(int what) {
        if (mHandler != null) {
            if (mHandler.hasMessages(what)) {
                LogUtil.info(TAG, "removeReconnectMessage what:" + what);
                mHandler.removeMessages(what);
            }
        }
    }

    /**
     * check has reconnect message.
     */
    private boolean hasReconnectMessage(int what) {
        LogUtil.info(TAG, "check hasReconnectMessage what:" + what);
        if (mHandler != null) {
            if (mHandler.hasMessages(what)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Send empty messag delay.
     */
    private void sendEmptyMessageDelayed(int what, long delayTime) {
        if (mPairReuquestHander != null) {
            if (mAapController != null && mAapController.isAapConnected()) {
                LogUtil.info(TAG, "sendEmptyMessageDelayed what:" + what);
                mPairReuquestHander.sendEmptyMessageDelayed(what, delayTime);
            } else {
                LogUtil.info(TAG, "sendEmptyMessageDelayed AA is not connect:" + what);
            }
        }
    }

    /**
     * Remove message.
     */
    private void removeMessage(int what) {
        if (mPairReuquestHander != null) {
            if (mPairReuquestHander.hasMessages(what)) {
                LogUtil.info(TAG, "removeMessage what:" + what);
                mPairReuquestHander.removeMessages(what);
            }
        }
    }

    /**
     * check has message.
     */
    private boolean hasMessage(int what) {
        LogUtil.info(TAG, "check hasMessage what:" + what);
        if (mPairReuquestHander != null) {
            if (mPairReuquestHander.hasMessages(what)) {
                return true;
            }
        }
        return false;
    }
}
