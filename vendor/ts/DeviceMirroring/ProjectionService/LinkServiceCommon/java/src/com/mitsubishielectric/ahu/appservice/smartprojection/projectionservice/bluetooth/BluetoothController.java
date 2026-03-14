///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    BluetoothController.java
/// @brief   The controller of bluetooth .
/// @details The controller of bluetooth which is communicate with the bluetooth of android system .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth;

import android.bluetooth.BluetoothA2dpSink;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothHeadsetClientCall;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.SystemClock;
import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.BtHfpDevice;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * The controller of bluetooth which is communicate with the bluetooth of android system .
 */
public class BluetoothController {


    private static final String TAG = "BluetoothController";

    private static final int VISIBLE_TIME = 1000 * 3600;

    private static final int MESSAGE_REQUEST_CMS = 0;

    private static final int DELAY_TIME_REQUEST_CMS = 100;

    /**
     * DisconnectProfile flag for all BT devices.
     */
    public static final int DISCONNECT_BT_TYPE_ALL = Constants.BT_PROFILE_ALL;

    /**
     * DisconnectProfile flag for A2DP BT devices.
     */
    public static final int DISCONNECT_BT_TYPE_A2DP = Constants.BT_PROFILE_A2DP;

    /**
     * DisconnectProfile flag for A2DP BT devices.
     */
    public static final int DISCONNECT_BT_TYPE_HFP = Constants.BT_PROFILE_HFP;

    public static final int DISCONNECT_BT_TYPE_NOT_SEFT = 1000;

    public static final int DISCONNECT_BT_TYPE_SEFT = 1001;

    public static final int DISCONNECT_BT_TYPE_HFP_SEFT = 1002;

    // CACAQ-9254
    // New State( htp not self )
    public static final int DISCONNECT_BT_TYPE_HFP_NOT_SEFT = 1003;
    // New State( all htp )
    public static final int DISCONNECT_BT_TYPE_ALL_HFP = 1004;

    private BluetoothListener mBluetoothListener;

    private static final int BT_CALL_STATE_IDLE = 0;
    private static final int BT_CALL_STATE_ACTIVE = 1;

    private PhoneState mPhoneState;

    private BluetoothConst.BtPhoneStatus mCurrentCallState
            = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
    private boolean mIsIncomingStatus = false;

    /**
     * The bluetooth device address in calling status.
     */
    private String mCurrPhoneAddress;

    /**
     * The bluetooth pairing request mac.
     */
    private String mPairingRequestMac;

    /**
     * The bluetooth pairing request need accept.
     */
    private boolean mIsPairigNeedAccept = false;

    /**
     * The cancel flag.
     */
    private boolean mIsNeedCancel = false;

    /**
     * The is self a2dp connect  flag.
     */
    private boolean mIsSelfA2dpConnected = false;

    /**
     * The bluetoothAdapter is provided by Android System.
     */
    private BluetoothAdapter mBluetoothAdatper;

    /**
     * Hfp client object.
     */
    private BluetoothHeadsetClient mBluetoothHeadsetClient;

    /**
     * BluetoothA2dpSink object.
     */
    private BluetoothA2dpSink mBluetoothA2dpSink;

    private ConnectionManagementServiceManager mCmsManager;

    private static final long WAIT_TIME_SET_HU_VISBLIE = 700;
    private final Semaphore mRequestSemaphore = new Semaphore(0);

    /**
     * Timeout for deleteUselessBtDevice.
     */
    private static final long WAIT_TIME_DEL_BT_DEVICE = 700;
    /**
     * Convert deleteUselessBtDevice method from sync to async.
     */
    private final Semaphore mDelBtDeviceSemaphore = new Semaphore(0);

    /**
     * Timeout for deleteUselessBtDevice.
     */
    private static final long WAIT_TIME_DISCONNECT_OTHER_BT_DEVICE = 700;

    private String mCarBluetoothAddress = null;

    private Context mContext = null;

    /**
     * The construction method.
     */
    private BluetoothController() {

    }

    /**
     * The static innder class.
     */
    public static class BluetoothControllerInner {
        private static BluetoothController mBluetoothController = new BluetoothController();
    }

    /**
     * Returns single instance object.
     *
     * @return BluetoothController object.
     */
    public static BluetoothController getInstance() {
        return BluetoothControllerInner.mBluetoothController;
    }

    /**
     * The listener of get BluetoothHeadsetClient object.
     */
    private BluetoothProfile.ServiceListener mServiceListener = new BluetoothProfile
            .ServiceListener() {
        @Override
        public void onServiceConnected(int profile, BluetoothProfile bluetoothProfile) {
            LogUtil.info(TAG, "onServiceConnected profile:" + profile
                    + " bluetoothProfile:" + bluetoothProfile);
            if (bluetoothProfile != null) {
                if (profile == BluetoothProfile.HEADSET_CLIENT) {
                    if (bluetoothProfile instanceof BluetoothHeadsetClient) {
                        mBluetoothHeadsetClient = (BluetoothHeadsetClient) bluetoothProfile;
                        LogUtil.info(TAG, "onServiceConnected mBluetoothHeadsetClient:"
                                + mBluetoothHeadsetClient);
                    }
                } else if (profile == BluetoothProfile.A2DP_SINK) {
                    if (bluetoothProfile instanceof BluetoothA2dpSink) {
                        mBluetoothA2dpSink = (BluetoothA2dpSink) bluetoothProfile;
                        LogUtil.info(TAG, "onServiceConnected mBluetoothA2dpSink:"
                                + mBluetoothA2dpSink);
                    }
                }
            }
        }

        @Override
        public void onServiceDisconnected(int profile) {
            LogUtil.info(TAG, "onServiceDisconnected profile:" + profile);
            if (profile == BluetoothProfile.HEADSET_CLIENT) {
                mBluetoothHeadsetClient = null;
            } else if (profile == BluetoothProfile.A2DP_SINK) {
                mBluetoothA2dpSink = null;
            }
        }
    };

    /**
     * The method of init bluetoothController.
     *
     * @param context Context object.
     */
    public void init(Context context) {
        LogUtil.info(TAG, "BluetoothController init");
        mContext = context;
        mBluetoothAdatper = BluetoothAdapter.getDefaultAdapter();
        getA2dpProfileProxy();
        getHfpProfileProxy();
        registerCallAndConnectionReceiver(context);
        TelephonyManager telephonyManager =
            (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        mPhoneState = new PhoneState();
        if (telephonyManager != null) {
            telephonyManager.listen(mPhoneState, PhoneStateListener.LISTEN_CALL_STATE);
        }
        mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
        mIsIncomingStatus = false;
        mCmsManager = ConnectionManagementServiceManager.getInstance();

        // enableBluetooth();
    }

    /**
     * The method of get a2dp bluetooth ProfileProxy.
     *
     */
    public void getA2dpProfileProxy() {
        LogUtil.info(TAG, "getA2dpProfileProxy is invoke");
        if (mBluetoothAdatper != null) {
            mBluetoothAdatper.getProfileProxy(mContext, mServiceListener,
                    BluetoothProfile.A2DP_SINK);
        }
    }

    /**
     * The method of get hfp bluetooth ProfileProxy.
     *
     */
    public void getHfpProfileProxy() {
        LogUtil.info(TAG, "getHfpProfileProxy is invoke");
        if (mBluetoothAdatper != null) {
            mBluetoothAdatper.getProfileProxy(mContext, mServiceListener,
                    BluetoothProfile.HEADSET_CLIENT);
        }
    }

    /**
     * The method of reget bluetooth ProfileProxy.
     *
     */
    public void reGetProfileProxy() {
        mBluetoothAdatper = BluetoothAdapter.getDefaultAdapter();
        LogUtil.info(TAG, "reGetProfileProxy is invoke " + (mBluetoothAdatper != null));
        if (mBluetoothAdatper == null) {
            return;
        }
        if (mBluetoothHeadsetClient != null) {
            mBluetoothAdatper.closeProfileProxy(BluetoothProfile.HEADSET_CLIENT,
                (BluetoothProfile)mBluetoothHeadsetClient);
            getHfpProfileProxy();
        }
        if (mBluetoothA2dpSink != null) {
            mBluetoothAdatper.closeProfileProxy(BluetoothProfile.A2DP_SINK,
                (BluetoothProfile)mBluetoothA2dpSink);
            getA2dpProfileProxy();
        }
    }

    /**
     * Enable bluetooth switch.
     */
    private void enableBluetooth() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                if (mBluetoothAdatper != null && !mBluetoothAdatper.isEnabled()) {
                    mBluetoothAdatper.enable();
                }
            }
        }).start();
    }

    /**
     * The method of regist BluetoothListener.
     *
     * @param bluetoothListener BluetoothListener object.
     */
    public void registBluetoothListener(BluetoothListener bluetoothListener) {
        mBluetoothListener = bluetoothListener;
    }


    /**
     * Notify set HU bluetooth device visible status.
     *
     * @param scanMode visible value.
     */
    public void notifyBtVisibleStatus(int scanMode) {
        LogUtil.info(TAG, "notifyBtVisibleStatus scanMode:" + scanMode);
        if (scanMode == BluetoothAdapter.SCAN_MODE_CONNECTABLE_DISCOVERABLE) {
            if (mRequestSemaphore != null) {
                mRequestSemaphore.release();
            }
        }
    }

    /**
     * Notify Aap to pairg .
     *
     * @param mac     Bluetooth address.
     * @param passKey The passkey using for paire.
     */
    public void notifyBluetoothPairingRequest(String mac, String passKey) {
        LogUtil.info(TAG, "notifyBluetoothPairingRequest mac:" + mac + " passkey:" + passKey);
        if (mBluetoothListener != null) {
            boolean accept = mBluetoothListener.onPairRequest(mac, passKey);
            if (accept) {
                mIsPairigNeedAccept = true;
                mPairingRequestMac = mac;
            }
        }
    }

    /**
     * Notify the result of deleteUseLessDevice .
     *
     * @param device The bluetooth device.
     */
    public void notifyBtDeviceDeleted(BluetoothDevice device) {
        LogUtil.info(TAG, "notifyBtDeviceDeleted ");
        if (mDelBtDeviceSemaphore != null) {
            mDelBtDeviceSemaphore.release();
        }
    }

    /**
     * Notify the result of disconnect other bt device.
     */
    public void notifyOtherBtDevicesDisconnected() {
        LogUtil.info(TAG, "notifyOtherBtDevicesDisconnected");
    }

    /**
     * Returns Car Bluetooth Address.
     *
     * @return String CarBluetoothAddress.
     */
    public String getCarBluetoothAddress() {
        if (mCarBluetoothAddress == null) {
            mCarBluetoothAddress = BluetoothAdapter.getDefaultAdapter().getAddress();
        }
        LogUtil.info(TAG, "getCarBluetoothAddress btAddress===:" + mCarBluetoothAddress);
        if (mCarBluetoothAddress == null) {
            return "SKIP_THIS_BLUETOOTH";
        }
        return mCarBluetoothAddress;
    }

    /**
     * Request Disconnect A2dp.
     *
     * @param btAddress The mac address of device which need disconnect.
     */
    public void requestDisconnectA2dp(String btAddress) {
        LogUtil.info(TAG, "requestDisconnectA2dp btAddress:" + btAddress);
        if (mCmsManager != null) {
            mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery().eqBTMac(btAddress),
                    Constants.BT_PROFILE_A2DP);
        }
    }

    /**
     * Request Disconnect all A2dp.
     *
     * @param phoneAddress The mac address of device of current connection.
     */
    public void requestDisconnectAllA2dp(String phoneAddress) {

    }

    /**
     * Request Disconnect Other Hfp.
     *
     * @param phoneAddress The mac address of device of current connection.
     */
    public void requestDisconnectOtherDevice(String phoneAddress) {
        LogUtil.info(TAG, "requestDisconnectOtherDevice start");
        // if (mCmsManager != null) {
        // mCmsManager.disconnectOtherBtDevices(phoneAddress);
        // }
        // Now only implement Wifi 5G. In the case of Wifi5G, only HFP is disabled.
        disconnectBtDevicesByQuery(DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber(), phoneAddress, DISCONNECT_BT_TYPE_HFP);
    }

    /**
     * Request to set HU bluetooth device visible.
     *
     * @param phoneAddress The phone address.
     */
    public void requestSetHuVisible(String phoneAddress) {
        LogUtil.info(TAG, "requestSetHuVisible Start request");
        if (mCmsManager != null) {
            mCmsManager.setBtVisibleForPairAndConnect(phoneAddress, true);
        }
        try {
            if (mRequestSemaphore != null && mRequestSemaphore.tryAcquire(
                    WAIT_TIME_SET_HU_VISBLIE, TimeUnit.MILLISECONDS)) {
                LogUtil.info(TAG, "requestSetHuVisible response");
            } else {
                LogUtil.info(TAG, "requestSetHuVisible Timeout");
            }
        } catch (InterruptedException exception) {
            LogUtil.info(TAG, "requestSetHuVisible InterruptedException");
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Request set Hu BT invisible.
     *
     * @param phoneAddress The mac address of device of current connection.
     */
    public void requestSetHuInvisible(String phoneAddress) {
        if (mCmsManager != null) {
            mCmsManager.setBtVisibleForPairAndConnect(phoneAddress, false);
        }
    }

    /**
     * Request Disable BT Connection.
     */
    public void requestDisableBtConnection() {
        //ConnectionManagementServiceManager.getInstance().requestDisableBtConnection(phoneAddress);
    }

    /**
     * Request Reconnect  A2dp.
     *
     * @param phoneAddress The mac address of device of current connection.
     */
    public void requestReconnectA2dp(String phoneAddress) {
        //ConnectionManagementServiceManager.getInstance().requestReconnectA2dp(phoneAddress);
    }

    /**
     * The request of enable bluetooth connection.
     */
    public void requestEnableBtConnection() {
        // ConnectionManagementServiceManager.getInstance().requestEnableBtConnection();
    }

    /**
     * The request of set md auth state.
     */
    public void requestSetMdAuthState(boolean isSuccess) {
        LogUtil.verbose(TAG, "requestSetMdAuthState isSuccess:" + isSuccess
                + " mIsPairigNeedAccept:" + mIsPairigNeedAccept);
        if (isSuccess) {
            if (mIsPairigNeedAccept
                && mPairingRequestMac != null
                && mCmsManager != null) {
                LogUtil.info(TAG, "acceptBluetoothPairingRequest mPairingRequestMac:"
                    + mPairingRequestMac);
                mIsPairigNeedAccept = false;
                mCmsManager.acceptBluetoothPairingRequest(mPairingRequestMac);
                mPairingRequestMac = null;
            }
        } else {
            if (mIsPairigNeedAccept && mPairingRequestMac != null && mBluetoothAdatper != null) {
                LogUtil.info(TAG, "setPairingConfirmation false");
                try {
                    BluetoothDevice btDevice = mBluetoothAdatper.getRemoteDevice(mPairingRequestMac);
                    if (btDevice != null) {
                        btDevice.setPairingConfirmation(false);
                    }
                } catch (IllegalArgumentException exception) {
                    LogUtil.warning(TAG, "onMdBtAddress IllegalArgumentException");
                }
                mIsPairigNeedAccept = false;
                mPairingRequestMac = null;
            }
        }
    }


    /**
     * The request of show auth failed popup.
     */
    public void requestShowAuthFailedPop() {
        LogUtil.verbose(TAG, "requestShowAuthFailedPop is invoke");
        if (mBluetoothListener != null) {
            mBluetoothListener.onMdAuthFailed();
        }
    }

    /**
     * The request of enable bluetooth connection.
     *
     * @param phoneAddress The mac address of device of current connection.
     */
    public ArrayList<BluetoothDeviceInfo> requestGetConnectedBtDevices(String phoneAddress) {
        ArrayList<BluetoothDeviceInfo> bluetoothDeviceInfoList = null;
        List<BtHfpDevice> btHfpDeviceList = ConnectionManagementServiceManager
                .getInstance().getPairedAndConnectedBtDevices();
        if (btHfpDeviceList != null && !btHfpDeviceList.isEmpty()) {
            bluetoothDeviceInfoList = new ArrayList<BluetoothDeviceInfo>();
            for (BtHfpDevice btHfpDevice : btHfpDeviceList) {
                BluetoothDeviceInfo bluetoothDeviceInfo = toBluetoothDeviceInfo(btHfpDevice);
                bluetoothDeviceInfoList.add(bluetoothDeviceInfo);
            }
        }
        return bluetoothDeviceInfoList;
    }


    /**
     * Get call state.
     *
     * @return callState.
     */
    public BluetoothDeviceInfo requestGetCallInfo() {
        BluetoothDeviceInfo bluetoothDeviceInfo = new BluetoothDeviceInfo();
        bluetoothDeviceInfo.setCallState(mCurrentCallState);
        bluetoothDeviceInfo.setAddress(mCurrPhoneAddress);
        LogUtil.info(TAG, "requestGetCallInfo mCurrentCallState:" + mCurrentCallState
                + " mCurrPhoneAddress:" + mCurrPhoneAddress);
        return bluetoothDeviceInfo;
    }

    private BluetoothDeviceInfo toBluetoothDeviceInfo(BtHfpDevice btHfpDevice) {
        BluetoothDeviceInfo bluetoothDeviceInfo = null;
        if (btHfpDevice != null) {
            bluetoothDeviceInfo = new BluetoothDeviceInfo();
            bluetoothDeviceInfo.setA2dpConnected(btHfpDevice.isA2dpConnected());
            bluetoothDeviceInfo.setHfpConnected(btHfpDevice.isHfpConnected());
            bluetoothDeviceInfo.setPaired(true);
            BluetoothDevice bluetoothDevice = btHfpDevice.getBluetoothDevice();
            String btAddress = "";
            if (bluetoothDevice != null) {
                btAddress = bluetoothDevice.getAddress();
            }
            bluetoothDeviceInfo.setAddress(btAddress);
        }
        return bluetoothDeviceInfo;
    }


    /**
     * Bt Phone status change.
     *
     * @param status Bt phone status.
     */
    public void onPhoneStatusChange(String address,
                                    BluetoothConst.BtPhoneStatus status) {
        LogUtil.info(TAG, "onPhoneStatusChange address:" + address + " status:"
                + status + " ," + (mBluetoothListener == null));
        if (mBluetoothListener != null) {
            mBluetoothListener.onPhoneStatusChange(address, status);
        }
    }

    /**
     * Bt profile change.
     *
     * @param address bt address.
     * @param profile bt profile.
     * @param status  connect state.
     */
    public void onProfileChange(String address,
                                String profile, BluetoothConst.ProfileStatus status) {
        LogUtil.info(TAG, "onProfileChange address:" + address + " status:"
                + status + " ," + (mBluetoothListener == null));
        if (mBluetoothListener != null) {
            mBluetoothListener.onProfileChange(address, profile, status);
        }
    }

    /**
     * on BT pair request.
     *
     * @param address bt address.
     * @param pinCode bt pinCode.
     */
    private boolean onPairingRequest(String address, String pinCode) {
        LogUtil.info(TAG, "address:" + address + " pinCode:"
                + pinCode + " ," + (mBluetoothListener == null));
        if (mBluetoothListener != null) {
            return mBluetoothListener.onPairRequest(address, pinCode);
        }
        return false;
    }

    /**
     * on BT merge device name and mac.
     *
     * @param devName bt name.
     * @param devMac bt mac.
     */
    public void onMergeDevice(String devName, String devMac) {
        LogUtil.info(TAG, "onMergeDevice devName:" + devName
            + " devMac:" + devMac + " ," + (mBluetoothListener == null));
        if (mBluetoothListener != null) {
            mBluetoothListener.onMergeDevice(devName, devMac);
        }
    }

    /**
     * Update Bt device name.
     *
     * @param devName bt deviceName.
     * @param devMac bt device Mac.
     */
    public void onUpdateBtDevice(String devName, String devMac) {
        LogUtil.info(TAG, "onUpdateBtDevice devName:" + devName
            + " devMac:" + devMac + " ," + (mBluetoothListener == null));
        if (mBluetoothListener != null) {
            mBluetoothListener.onUpdateBtDevice(devName, devMac);
        }
    }

    /**
     * Returns the device list which is connected before and it is saved in local.
     *
     * @return The local device list .
     */
    private List<DeviceMirrorDevice> getLocalDeviceList() {
        List<DeviceMirrorDevice> linkDeviceList = null;
        if (mBluetoothListener != null) {
            linkDeviceList = mBluetoothListener.getDeviceList();
        }
        return linkDeviceList;
    }

    /**
     * Reset call state when System stop.
     *
     */
    public void resetCallState() {
        LogUtil.info(TAG, "resetCallState mCurrentCallState:" + mCurrentCallState
            + " mCurrPhoneAddress:" + mCurrPhoneAddress);
        mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
        mIsIncomingStatus = false;
        onPhoneStatusChange(mCurrPhoneAddress, mCurrentCallState);
    }

    BroadcastReceiver callAndConnectionReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context arg0, Intent intent) {
            if (intent.getAction().equals(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED)) {
                //0:disconneted 1:connecting 2:connected 3:disconnecting
                int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1);
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null) {
                    LogUtil.info(TAG, "ACTION_CONNECTION_STATE_CHANGED: state = "
                            + String.valueOf(state) + " address is " + device.getAddress());
                    if (state == BluetoothProfile.STATE_CONNECTED) {
                        onProfileChange(device.getAddress(),
                                BluetoothConst.BT_HFP_PROFILE_STR,
                                BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED);
                    } else if (state == BluetoothProfile.STATE_DISCONNECTED) {
                        if (device.getAddress() != null
                            && mCurrPhoneAddress != null
                            && device.getAddress().equals(mCurrPhoneAddress)
                            && mCurrentCallState == BluetoothConst.BtPhoneStatus
                                .PHONE_STATUS_ACTIVE) {
                            LogUtil.info(TAG, "BT disconnect reset callState:" + mCurrentCallState
                                    + " mCurrPhoneAddress:" + mCurrPhoneAddress);
                            mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
                            onPhoneStatusChange(mCurrPhoneAddress, mCurrentCallState);
                            mIsIncomingStatus = false;
                        }
                        onProfileChange(device.getAddress(),
                                BluetoothConst.BT_HFP_PROFILE_STR,
                                BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED);
                    }
                }
            } else if (intent.getAction().equals(BluetoothHeadsetClient.ACTION_CALL_CHANGED)) {
                Object state = intent.getExtra(BluetoothHeadsetClient.EXTRA_CALL);
                BluetoothHeadsetClientCall call =
                        intent.getParcelableExtra(BluetoothHeadsetClient.EXTRA_CALL);
                BluetoothHeadsetClientCall btCall = (BluetoothHeadsetClientCall) state;
                BluetoothConst.BtPhoneStatus callStatus
                    = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
                if (call != null && call.getDevice() != null && btCall != null) {
                    /*state:: CALL_STATE_ACTIVE =0; CALL_STATE_HELD = 1; CALL_STATE_DIALING =2*/
                    int callState = btCall.getState();
                    if (callState == BluetoothHeadsetClientCall.CALL_STATE_INCOMING) {
                        LogUtil.info(TAG, "Phone current status is INCOMING ! ");
                        mIsIncomingStatus = true;
                    } else {
                        mIsIncomingStatus = false;
                    }
                    LogUtil.info(TAG, "ACTION_CALL_CHANGED call.mState = "
                            + String.valueOf(btCall.getState())
                            + " address = " + String.valueOf(call.getDevice().getAddress())
                            + " mCurrentCallState:" + mCurrentCallState);
                    mCurrPhoneAddress = call.getDevice().getAddress();
                    if (callState == BluetoothHeadsetClientCall.CALL_STATE_TERMINATED) { // idle
                        callStatus = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
                            LogUtil.info(TAG, "mCurrentCallState11:" + mCurrentCallState
                                + " callStatus:" + callStatus);
                        if (mCurrentCallState != callStatus) {
                            mCurrentCallState = callStatus;
                            onPhoneStatusChange(mCurrPhoneAddress, mCurrentCallState);
                        }
                    } else { //active
                        callStatus = BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE;
                            LogUtil.info(TAG, "mCurrentCallState22:" + mCurrentCallState
                                + " callStatus:" + callStatus);
                        if (mCurrentCallState != callStatus) {
                            mCurrentCallState = callStatus;
                            onPhoneStatusChange(mCurrPhoneAddress, mCurrentCallState);
                        }
                    }
                    LogUtil.info(TAG, "mCurrentCallState:" + mCurrentCallState
                            + " mCurrPhoneAddress:" + mCurrPhoneAddress);
                }
            } else if (intent.getAction().equals(
                    BluetoothHeadsetClient.ACTION_AUDIO_STATE_CHANGED)) {
                LogUtil.info(TAG, " action = BluetoothHeadsetClient.ACTION_AUDIO_STATE_CHANGED");
                //state: 0:audio disconnected; 1:conneting; 2:connected
                int state = intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1);
                LogUtil.info(TAG, "ACTION_AUDIO_STATE_CHANGED:: state = " + String.valueOf(state));
            } else if (intent.getAction().equals(
                BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED)) {
                //STATE_DISCONNECTED = 0;STATE_CONNECTING = 1;STATE_CONNECTED = 2;STATE_DISCONNECTING = 3;
                int state = intent.getIntExtra(BluetoothA2dpSink.EXTRA_STATE, BluetoothA2dpSink.STATE_DISCONNECTED);

                BluetoothDevice btDev = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                String btAddr = null;
                if (btDev != null) {
                    btAddr = btDev.getAddress();
                }

                if (state == BluetoothA2dpSink.STATE_CONNECTED) {
                    LogUtil.info(TAG, "A2DP is connected");
                    if (mBluetoothListener != null) {
                        mBluetoothListener.onProfileChange(btAddr, BluetoothConst.BT_A2DP_PROFILE_STR,
                            BluetoothConst.ProfileStatus.PROFILE_STATUS_CONNECTED);
                    }
                } else if (state == BluetoothA2dpSink.STATE_DISCONNECTED) {
                    LogUtil.info(TAG, "A2DP is disconnected");
                    if (mBluetoothListener != null) {
                        mBluetoothListener.onProfileChange(btAddr, BluetoothConst.BT_A2DP_PROFILE_STR,
                            BluetoothConst.ProfileStatus.PROFILE_STATUS_DISCONNECTED);
                    }
                }
            } else if (intent.getAction().equals(BluetoothAdapter.ACTION_STATE_CHANGED)) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                LogUtil.info(TAG, "ACTION_STATE_CHANGED onReceive state =" + state);
                if (state == BluetoothAdapter.STATE_TURNING_OFF || state == BluetoothAdapter.STATE_OFF) {
                    LogUtil.info(TAG, "ACTION_STATE_CHANGED mCurrentCallState:" + mCurrentCallState
                            + " mCurrPhoneAddress: " + mCurrPhoneAddress);
                    if (mCurrPhoneAddress != null
                            && mCurrentCallState == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                        mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
                        mIsIncomingStatus = false;
                        onPhoneStatusChange(mCurrPhoneAddress, mCurrentCallState);
                    }
                }
            }
        }
    };

    /**
     * Get AndroidAuto Current Call Status.
     *
     * @return Current Call Status.
     */
    public boolean getIsIncomingStatus() {
        return mIsIncomingStatus;
    }

    /**
     * register bt call and connection receiver.
     *
     * @param context context object.
     */
    public void registerCallAndConnectionReceiver(Context context) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED);
        filter.addAction(BluetoothHeadsetClient.ACTION_CALL_CHANGED);
        filter.addAction(BluetoothHeadsetClient.ACTION_AUDIO_STATE_CHANGED);
        filter.addAction(BluetoothA2dpSink.ACTION_CONNECTION_STATE_CHANGED);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        context.registerReceiver(callAndConnectionReceiver, filter);
    }

    private class PhoneState extends PhoneStateListener {
        @Override
        public void onCallStateChanged(int state, String incomingNumber) {
            switch (state) {
                case TelephonyManager.CALL_STATE_RINGING:
                case TelephonyManager.CALL_STATE_OFFHOOK:
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                            + " CALL_STATE_OFFHOOK or RINGING mCurrentCallState:"
                            + mCurrentCallState);
                    /*
                    if (mCurrentCallState != BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
                        mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE;
                        onPhoneStatusChange(null, mCurrentCallState);
                    }*/
                    break;
                case TelephonyManager.CALL_STATE_IDLE:
                    LogUtil.info(TAG, "TelephonyManager onCallStateChanged"
                            + "CALL_STATE_IDLE mCurrentCallState:" + mCurrentCallState);
                    /*
                    if (mCurrentCallState != BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE) {
                        mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
                        onPhoneStatusChange(null, mCurrentCallState);
                    }*/
                    break;
                default:
                    break;
            }
        }
    }


    /**
     * unregister telephonymanager phone state.
     */
    private void unRegisterPhoneState() {
        TelephonyManager telephonyManager =
            (TelephonyManager) mContext.getSystemService(Context.TELEPHONY_SERVICE);
        if (mPhoneState != null && telephonyManager != null) {
            telephonyManager.listen(mPhoneState, PhoneStateListener.LISTEN_NONE);
            mPhoneState = null;
            telephonyManager = null;
        }
        mCurrentCallState = BluetoothConst.BtPhoneStatus.PHONE_STATUS_IDLE;
        mIsIncomingStatus = false;
    }

    /**
     * Check the device whether reach the max count.
     *
     * @return true: max count,false:not max.
     */
    public boolean checkMaxBluetoothDevices() {
        LogUtil.debug(TAG, "checkMaxBluetoothDevices empty method");
        /*
        boolean isMax = false;
        if (mCmsManager != null) {
            isMax = mCmsManager.checkMaxBluetoothDevices();
        }
        return isMax;
        */
        return false;
    }

    /**
     * Delete useless bluetooth device .
     */
    public void deleteUselessBtDevice() {
        LogUtil.debug(TAG, "deleteUselessBtDevice empty method");
        /*
        if (mCmsManager != null) {
            mCmsManager.deleteUselessBtDevices();
        }
        try {
            if (mDelBtDeviceSemaphore != null && mDelBtDeviceSemaphore.tryAcquire(
                    WAIT_TIME_DEL_BT_DEVICE, TimeUnit.MILLISECONDS)) {
                LogUtil.info(TAG, "deleteUselessBtDevice response");
            } else {
                LogUtil.info(TAG, "deleteUselessBtDevice Timeout");
            }
        } catch (InterruptedException exception) {
            LogUtil.info(TAG, "deleteUselessBtDevice InterruptedException");
            Thread.currentThread().interrupt();
        }
        */
    }

    /**
     * Return the phone bluetooth device info of connected vehicle via USB.
     *
     * @return The BluetoothDeviceInfo object.
     */
    public BluetoothDeviceInfo getConnectedPhoneBluetoothDeviceInfo(String phoneAddress) {
        /*
        List<BtHfpDevice> hfpDeviceList = null;
        if (mCmsManager != null) {
            hfpDeviceList = mCmsManager.getPairedAndConnectedBtDevices();
        }
        BtHfpDevice btHfpDevice = null;
        if (hfpDeviceList != null && !hfpDeviceList.isEmpty()) {
            for (BtHfpDevice device : hfpDeviceList) {
                if (device != null && device.getBluetoothDevice() != null) {
                    String address = device.getBluetoothDevice().getAddress();
                    if (!TextUtils.isEmpty(phoneAddress) && phoneAddress.equals(address)) {
                        btHfpDevice = device;
                        break;
                    }
                }
            }
        }
        */
        BluetoothDeviceInfo deviceInfo = new BluetoothDeviceInfo();
        BluetoothDevice phoneBluetoothDevice = null;
        List<BluetoothDevice> hfpDeviceList = getHfpConnectedDeviceList();
        List<BluetoothDevice> bondedDeviceList = getBondedDeviceList();
        List<BluetoothDevice> a2dpDeviceList = getA2dpConnectedDeviceList();
        boolean isA2dpConnected = false;
        boolean isHfpConnected = false;
        boolean isPaired = false;
        if (mBluetoothAdatper != null) {
            try {
                phoneBluetoothDevice = mBluetoothAdatper.getRemoteDevice(phoneAddress);
            } catch (IllegalArgumentException illegalEx) {
                LogUtil.debug(TAG, "Get Bluetooth device ex:" + illegalEx.toString());
            }
        }
        if (phoneBluetoothDevice != null
            && hfpDeviceList != null
            && hfpDeviceList.contains(phoneBluetoothDevice)) {
            isHfpConnected = true;
            isPaired = true;
        }
        if (phoneBluetoothDevice != null
            && a2dpDeviceList != null
            && a2dpDeviceList.contains(phoneBluetoothDevice)) {
            isA2dpConnected = true;
        }
        if (!isPaired) {
            if (phoneBluetoothDevice != null
                && bondedDeviceList != null
                && bondedDeviceList.contains(phoneBluetoothDevice)) {
                isPaired = true;
            }
        }

        /*
        if (btHfpDevice != null) {
            isA2dpConnected = btHfpDevice.isA2dpConnected();
            isHfpConnected = btHfpDevice.isHfpConnected();
            isPaired = true;
        }
        */
        deviceInfo.setA2dpConnected(isA2dpConnected);
        deviceInfo.setHfpConnected(isHfpConnected);
        deviceInfo.setPaired(isPaired);
        deviceInfo.setAddress(phoneAddress);
        deviceInfo.setCallState(mCurrentCallState);
        if (phoneBluetoothDevice != null) {
            deviceInfo.setBluetoothDevice(phoneBluetoothDevice);
        }
        LogUtil.info(TAG, "getConnectedPhoneBluetoothDeviceInfo isA2dpConnected:"
                + isA2dpConnected + " isHfpConnected:" + isHfpConnected + " isPaired:" + isPaired);
        LogUtil.info(TAG, "getConnectedPhoneBluetoothDeviceInfo mPhoneAddress:" + phoneAddress
                + " mCurrentCallState:" + mCurrentCallState);
        return deviceInfo;
    }

    /**
     * Returns the device list of paired bluetooth device.
     *
     * @return Paired bluetooth device list.
     */
    public List<BluetoothDevice> getBondedDeviceList() {
        List<BluetoothDevice> deviceList = null;
        if (getBondedDevices() != null) {
            deviceList = new ArrayList<BluetoothDevice>(getBondedDevices());
        }
        return deviceList;
    }

    /**
     * Returns the device list of paired bluetooth device.
     *
     * @return Paired bluetooth device list.
     */
    public Set<BluetoothDevice> getBondedDevices() {
        Set<BluetoothDevice> bluetoothDevices = null;
        if (mBluetoothAdatper != null) {
            bluetoothDevices = mBluetoothAdatper.getBondedDevices();
        }
        return bluetoothDevices;
    }

    /**
     * Returns the device list of A2dp connected bluetooth device.
     *
     * @return The A2dp connected bluetooth device.
     */
    public List<BluetoothDevice> getA2dpConnectedDeviceList() {
        List<BluetoothDevice> bluetoothDeviceList = null;
        if (mBluetoothA2dpSink != null) {
            bluetoothDeviceList = mBluetoothA2dpSink.getConnectedDevices();
        }
        return bluetoothDeviceList;
    }

    /**
     * Returns the device list of Hfp connected bluetooth device.
     *
     * @return The Hfp connected bluetooth device.
     */
    public List<BluetoothDevice> getHfpConnectedDeviceList() {
        List<BluetoothDevice> bluetoothDeviceList = null;
        if (mBluetoothHeadsetClient != null) {
            bluetoothDeviceList = mBluetoothHeadsetClient.getConnectedDevices();
        }
        return bluetoothDeviceList;
    }

    private boolean isInDeviceList(String bluetoothAddress, List<BluetoothDevice> deviceList) {
        boolean inDeviceList = false;
        if (deviceList != null && !deviceList.isEmpty()) {
            for (BluetoothDevice device : deviceList) {
                if (device != null) {
                    String deviceAddr = device.getAddress();
                    if (!TextUtils.isEmpty(deviceAddr) && deviceAddr.equals(bluetoothAddress)) {
                        inDeviceList = true;
                        break;
                    }
                }
            }
        }
        LogUtil.info(TAG, "isInDeviceList " + inDeviceList);
        return inDeviceList;
    }

    /**
     * Request < Clean up other device > Disconnect bluetooth devices which are
     * currenly connected.
     *
     * @param currentMode
     *            The mode of  the current connected device.
     * @param id
     *            Connect the device itself to device Id.
     * @param type
     *            flag ( All / Headset / A2DPSink profiles).
     */
    public void disconnectBtDevicesByQueryId(int currentMode, int id, int type) {
        if (mCmsManager != null) {
            if (currentMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY
                    .toNumber()) {
                if (type == DISCONNECT_BT_TYPE_NOT_SEFT) {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().exclude(new DeviceQuery().fromId(id)),
                            Constants.BT_PROFILE_ALL);
                    LogUtil.info(TAG,
                            "Carplay needs to stop other devices All PROFILE.devId = " + id);
                } else if (type == DISCONNECT_BT_TYPE_SEFT) {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().fromId(id),
                            Constants.BT_PROFILE_ALL);
                    LogUtil.info(TAG,
                            "Carplay needs to stop self All PROFILE.devId = " + id);
                }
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
        if (mCmsManager != null) {
            if (currentMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY
                    .toNumber()) {
                if (type == DISCONNECT_BT_TYPE_HFP) {
                    // Carplay needs to stop all HFP PROFILE and its own A2DP PROFILE.
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery(),
                            Constants.BT_PROFILE_HFP);
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery().eqBTMac(mac),
                            Constants.BT_PROFILE_A2DP);
                    LogUtil.info(TAG,
                            "Carplay needs to stop all HFP PROFILE and its own A2DP PROFILE.");
                } else if (type == DISCONNECT_BT_TYPE_NOT_SEFT) {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().exclude(new DeviceQuery().eqBTMac(mac)),
                            Constants.BT_PROFILE_ALL);
                    LogUtil.info(TAG,
                            "Carplay needs to stop other devices All PROFILE.");
                } else if (type == DISCONNECT_BT_TYPE_SEFT) {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().eqBTMac(mac),
                            Constants.BT_PROFILE_ALL);
                    LogUtil.info(TAG,
                            "Carplay needs to stop self All PROFILE.");
                } else if (type == DISCONNECT_BT_TYPE_HFP_SEFT) {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().eqBTMac(mac),
                            Constants.BT_PROFILE_HFP);
                    LogUtil.info(TAG,
                            "Carplay needs to stop self hfp PROFILE.");
                } else if (type == DISCONNECT_BT_TYPE_HFP_NOT_SEFT) {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().exclude(new DeviceQuery().eqBTMac(mac)),
                            Constants.BT_PROFILE_HFP);
                    LogUtil.info(TAG,
                            "Carplay needs to stop hfp PROFILE except itself.");
                } else if (type == DISCONNECT_BT_TYPE_ALL_HFP) {
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery(),
                            Constants.BT_PROFILE_HFP);
                    LogUtil.info(TAG,
                            "Carplay needs to stop all hfp PROFILE.");
                } else {
                    // Carplay needs to stop all PROFILE.
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery(),
                            Constants.BT_PROFILE_ALL);
                    LogUtil.info(TAG, "Carplay needs to stop all PROFILE.");
                }
            } else if (currentMode == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_ANDROIDAUTO.toNumber()) {
                if (type == DISCONNECT_BT_TYPE_HFP) {
                    // Android Auto needs to stop all HFP PROFILE except itself
                    // and its own A2DP PROFILE.
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().exclude(new DeviceQuery().eqBTMac(mac)),
                            Constants.BT_PROFILE_HFP);
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery().eqBTMac(mac),
                            Constants.BT_PROFILE_A2DP);
                    LogUtil.info(TAG, "Android Auto needs to stop all HFP PROFILE except itself "
                            + "and its own A2DP PROFILE.");
                } else {
                    mCmsManager.disconnectBtDevicesByQuery(
                            new DeviceQuery().exclude(new DeviceQuery().eqBTMac(mac)),
                            Constants.BT_PROFILE_HFP);
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery(),
                            Constants.BT_PROFILE_A2DP);
                    LogUtil.info(TAG, "Android Auto needs to stop all HFP PROFILE except itself "
                            + "and all A2DP PROFILE.");
                }
            } else if (currentMode == DeviceMirrorConst.DeviceMirrorMode
                    .DEVICE_MIRROR_MODE_CARLIFE.toNumber()) {
                if (type == DISCONNECT_BT_TYPE_A2DP) {
                    // Carlife needs to stop A2DP PROFILE when connected.
                    mCmsManager.disconnectBtDevicesByQuery(new DeviceQuery().eqBTMac(mac),
                            Constants.BT_PROFILE_A2DP);
                    LogUtil.info(TAG, "Carlife needs to disconnect A2DP when connected!");
                }
            }
        }
    }

    /**
     * Check if HFP is connected or not.
     */
    public boolean isHfpConnected(BluetoothDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "isHfpConnected device is null");
            return false;
        }
        LogUtil.debug(TAG, "isHfpConnected device: " + device);
        List<BluetoothDevice> hfpList = getHfpConnectedDeviceList();
        if (hfpList != null && !hfpList.isEmpty() && hfpList.contains(device)) {
            LogUtil.debug(TAG, "isHfpConnected true");
            return true;
        } else {
            LogUtil.debug(TAG, "isHfpConnected false");
            return false;
        }
    }

    /**
     * Check if A2DP is connected or not.
     */
    public boolean isA2dpConnected(BluetoothDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "isA2dpConnected device is null");
            return false;
        }
        LogUtil.debug(TAG, "isA2dpConnected device: " + device);
        if (mBluetoothA2dpSink != null) {
            // STATE_DISCONNECTED  = 0; STATE_CONNECTING = 1;
            // STATE_CONNECTED = 2; STATE_DISCONNECTING = 3;
            int state = mBluetoothA2dpSink.getConnectionState(device);
            LogUtil.debug(TAG, "isA2dpConnected state: " + state);
            if (state == BluetoothProfile.STATE_CONNECTED
                || state == BluetoothProfile.STATE_CONNECTING) {
                LogUtil.debug(TAG, "check isA2dpConnected true");
                return true;
            } else {
                LogUtil.debug(TAG, "check isA2dpConnected false");
                return false;
            }
        }
        return false;
    }

    /**
     * Set self A2DP is connected flag.
     */
    public void setSelfA2dpConnected(boolean isSelfConnected) {
        LogUtil.debug(TAG, "setSelfA2dpConnected isSelfConnected: " + isSelfConnected);
        mIsSelfA2dpConnected = isSelfConnected;
    }

    /**
     * Get self A2DP is connected flag.
     */
    public boolean getSelfA2dpConnected() {
        return mIsSelfA2dpConnected;
    }

    private static final int WAIT_HFP_DISCONNECTION_TIME_MS = 200;

    /**
     * Reconnect HFP to peer device.
     */
    public boolean reconnectHfpAndBlock(int devId, BluetoothDevice device, int timeout) {
        if (device == null || mCmsManager == null) {
            LogUtil.error(TAG, "reconnectHfpAndBlock: Invalid BT device or CMS " + mCmsManager);
            return false;
        }
        String macAddress = device.getAddress();
        LogUtil.info(TAG, "reconnectHfpAndBlock: " + macAddress
            + " timeout: " + timeout + " devId: " + devId);
        List<BluetoothDevice> hfpList = getHfpConnectedDeviceList();
        if (hfpList != null) {
            for (BluetoothDevice dev : hfpList) {
                LogUtil.verbose(TAG, "Connected HFP device: " + dev.toString());
            }
        }
        mCmsManager.setDeviceExtraData(devId, "DISABLE_HFP_DETECTION",
            Boolean.TRUE.toString());
        boolean isConnected = false;
        if (hfpList != null && !hfpList.isEmpty() && hfpList.contains(device)) {
            LogUtil.info(TAG, "Disconnect HFP by CMS with mac address: " + macAddress);
            mCmsManager.disconnectBtDevicesByQuery(
                new DeviceQuery().eqBTMac(macAddress), Constants.BT_PROFILE_HFP);
            isConnected = true;
            do {
                if (mIsNeedCancel) {
                    LogUtil.verbose(TAG, "Need cancel check conneted HFP, timeout:"
                        + timeout);
                    mIsNeedCancel = false;
                    return false;
                }
                SystemClock.sleep(WAIT_HFP_DISCONNECTION_TIME_MS);
                List<BluetoothDevice> newHfpList = getHfpConnectedDeviceList();
                if (newHfpList != null) {
                    for (BluetoothDevice dev : newHfpList) {
                        LogUtil.verbose(TAG, "Connected HFP device: " + dev.toString());
                    }
                }
                if (newHfpList != null && !newHfpList.isEmpty()
                    && newHfpList.contains(device)) {
                    isConnected = true;
                } else {
                    isConnected = false;
                }
                timeout = timeout - WAIT_HFP_DISCONNECTION_TIME_MS;
            } while (isConnected && timeout > 0);
            if (isConnected) {
                mCmsManager.setDeviceExtraData(
                    devId, "DISABLE_HFP_DETECTION", Boolean.FALSE.toString());
                LogUtil.error(TAG, "Can't disconnect current HFP connection");
                return false;
            } else {
                LogUtil.info(TAG, "connect HFP to " + device);
                mCmsManager.connectHfpDevice(device.getAddress());
                isConnected = false;
                do {
                    if (mIsNeedCancel) {
                        LogUtil.verbose(TAG, "After disconnect cancel connect HFP, timeout:"
                            + timeout);
                        mIsNeedCancel = false;
                        return false;
                    }
                    SystemClock.sleep(WAIT_HFP_DISCONNECTION_TIME_MS);
                    List<BluetoothDevice> newHfpList = getHfpConnectedDeviceList();
                    if (newHfpList != null) {
                        for (BluetoothDevice dev : newHfpList) {
                            LogUtil.verbose(TAG, "Connected HFP device: " + dev.toString());
                        }
                    }
                    if (newHfpList != null && !newHfpList.isEmpty()
                        && newHfpList.contains(device)) {
                        isConnected = true;
                    } else {
                        isConnected = false;
                    }
                    timeout = timeout - WAIT_HFP_DISCONNECTION_TIME_MS;
                } while (!isConnected && timeout > 0);
                mCmsManager.setDeviceExtraData(devId, "DISABLE_HFP_DETECTION",
                    Boolean.FALSE.toString());
                if (isConnected) {
                    return true;
                } else {
                    return false;
                }
            }
        } else {
            LogUtil.verbose(TAG, "No HFP devices are connected timeout:" + timeout);
            LogUtil.info(TAG, "connect HFP to " + device);
            mCmsManager.connectHfpDevice(device.getAddress());
            isConnected = false;
            do {
                if (mIsNeedCancel) {
                    LogUtil.verbose(TAG, "No HFP, cancel connect HFP, timeout:"
                        + timeout);
                    mIsNeedCancel = false;
                    return false;
                }
                SystemClock.sleep(WAIT_HFP_DISCONNECTION_TIME_MS);
                List<BluetoothDevice> newHfpList = getHfpConnectedDeviceList();
                if (newHfpList != null) {
                    for (BluetoothDevice dev : newHfpList) {
                        LogUtil.verbose(TAG, "Connected HFP device: " + dev.toString());
                    }
                }
                if (newHfpList != null && !newHfpList.isEmpty()
                    && newHfpList.contains(device)) {
                    isConnected = true;
                } else {
                    isConnected = false;
                }
                timeout = timeout - WAIT_HFP_DISCONNECTION_TIME_MS;
            } while (!isConnected && timeout > 0);
            mCmsManager.setDeviceExtraData(devId, "DISABLE_HFP_DETECTION",
                Boolean.FALSE.toString());
            LogUtil.info(TAG, "connect HFP end ");
            if (isConnected) {
                return true;
            } else {
                return false;
            }
        }
    }

    /**
     * Connect HFP connection.
     * @param address address of Phone.
     */
    public void connectHfp(String address) {
        if (mCmsManager != null) {
            mCmsManager.connectHfpDevice(address);
        }
    }

    /**
     * Set cancel flag if need.
     * @param isCancel The flag of cancel.
     */
    public void setCancelFlag(boolean isCancel) {
        LogUtil.info(TAG,"setCancelFlag isCancel:" + isCancel);
        mIsNeedCancel = isCancel;
    }

    /**
     * Return deviceId of remote device.
     * @param mac The bluetooth address of remote device.
     * @return DeviceId of remote device.
     */
    public int getDeviceIdByBluetoothMac(String mac) {
        int deviceId = -1 ;
        if (mBluetoothListener != null) {
            deviceId = mBluetoothListener.getDeviceIdByBluetoothMac(mac);
        }
        LogUtil.info(TAG,"getDeviceIdByBluetoothMac mac:" + mac + " deviceId:" + deviceId);
        return deviceId;
    }


    /**
     * Returns the current connected device.
     *
     * @return The current connected device.
     */
    public List<DeviceMirrorDevice> getCurrConnectedDeviceList() {
        if (mBluetoothListener != null) {
            return mBluetoothListener.getCurrConnectedDevice();
        }
        return null;
    }
}
