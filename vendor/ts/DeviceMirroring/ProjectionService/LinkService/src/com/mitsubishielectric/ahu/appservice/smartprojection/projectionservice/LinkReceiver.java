///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkReceiver.java
/// @brief   The LinkReceiver
/// @details The LinkReceiver of listen the broadcast of the system .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadsetClient;
import android.bluetooth.BluetoothHeadsetClientCall;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.UserHandle;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothController;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device.DeviceMonitor;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.MediaNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.PhoneNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.StatusBarNotificationController;
import java.util.Locale;

/**
 * The LinkReceiver of listen the broadcast of the system .
 */
public class LinkReceiver extends BroadcastReceiver {

    private static final String TAG = "LinkReceiver";
    /**
     * Broadcast Action: the local Bluetooth adapter has started the remote
     * device discovery process.
     */
    public static final String ACTION_DISCOVERY_STARTED = BluetoothAdapter.ACTION_DISCOVERY_STARTED;
    /**
     * Broadcast Action: the local Bluetooth adapter has finished the device
     * discovery process.
     */
    public static final String ACTION_DISCOVERY_FINISHED =
            BluetoothAdapter.ACTION_DISCOVERY_FINISHED;
    /**
     * Broadcast Action: Remote device discovered.
     */
    public static final String ACTION_BLUETOOTH_DEVICE_FOUND
            = android.bluetooth.BluetoothDevice.ACTION_FOUND;

    /**
     * Intent sent whenever state of a call changes.
     */
    public static final String ACTION_CALL_CHANGED = BluetoothHeadsetClient.ACTION_CALL_CHANGED;
    /**
     * Intent sent whenever connection to remote changes.
     */
    public static final String ACTION_CONNECTION_STATE_CHANGED =
            BluetoothHeadsetClient.ACTION_CONNECTION_STATE_CHANGED;

    /**
     * Broadcast Action: This intent is used to broadcast PAIRING REQUEST.
     */
    public static final String ACTION_PAIRING_REQUEST = BluetoothDevice.ACTION_PAIRING_REQUEST;

    public static final String ACTION_BOND_STATE_CHANGED
            = BluetoothDevice.ACTION_BOND_STATE_CHANGED;

    public static final String ACTION_USER_SWITCHED
            = Intent.ACTION_USER_SWITCHED;

    public static final String ACTION_AA_APPDRAWER
            = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_AA_APPDRAWER_ICON_ACTION";
    public static final String ACTION_AA_SHORTCUT
            = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_AA_SHORTCUT_ICON_ACTION";
    public static final String AA_APPDRAWER = "AA_APPDRAWER_ICON";
    public static final String AA_SHORTCUT = "AA_SHORTCUT_ICON";
    public static final String ACTION_CP_SHORTCUT
            = "com.mitsubishielectric.ahu.appservice.showprojection.TOUCH_CP_SHORTCUT_ICON_ACTION";
    public static final String CP_SHORTCUT = "CP_SHORTCUT_ICON";

    /**
     * The Conext object.
     */
    private final Context mContext;

    public LinkReceiver(Context context) {
        mContext = context;
    }

    /**
     * The method of registerBroadcastReceiver.
     */
    public void registerBroadcastReceiver() {
        IntentFilter bluetoothFilter = new IntentFilter();
        bluetoothFilter.addAction(ACTION_DISCOVERY_STARTED);
        bluetoothFilter.addAction(ACTION_DISCOVERY_FINISHED);
        bluetoothFilter.addAction(ACTION_BLUETOOTH_DEVICE_FOUND);
        bluetoothFilter.addAction(ACTION_CALL_CHANGED);
        bluetoothFilter.addAction(ACTION_CONNECTION_STATE_CHANGED);
        bluetoothFilter.addAction(ACTION_PAIRING_REQUEST);
        bluetoothFilter.addAction(ACTION_BOND_STATE_CHANGED);
        bluetoothFilter.addAction(ACTION_USER_SWITCHED);
        bluetoothFilter.addAction(ACTION_AA_APPDRAWER);
        bluetoothFilter.addAction(ACTION_AA_SHORTCUT);
        bluetoothFilter.addAction(ACTION_CP_SHORTCUT);
        mContext.registerReceiverAsUser(mBluetoothReceiver, UserHandle.ALL, bluetoothFilter, null, null);
        IntentFilter filter = new IntentFilter();
        filter.addAction(MediaNotificationController.ACTION_NOTICATION_ONCLICK_MEDIA);
        filter.addAction(MediaNotificationController.ACTION_NOTICATION_ONCLICK_DEFAULT);
        filter.addAction(MediaNotificationController.ACTION_NOTICATION_ONCLICK_HOME);
        filter.addAction(PhoneNotificationController.ACTION_NOTICATION_ONCLICK_PHONE);
        filter.addAction(StatusBarNotificationController.ACTION_NOTICATION_ONCLICK_DEVICE);
        filter.addAction(PhoneNotificationController.INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE);
        mContext.registerReceiver(this, filter);
    }

    /**
     * The method of unregisterBroadcastReceiver.
     */
    public void unregisterBroadcastReceiver() {
        mContext.unregisterReceiver(this);
    }

    /**
     *  Broadcast receiver.
     */
    private final BroadcastReceiver mBluetoothReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                String action = intent.getAction();
                if (ACTION_DISCOVERY_STARTED.equals(action)) {
                    onDiscoveryStarted();
                } else if (ACTION_DISCOVERY_FINISHED.equals(action)) {
                    onDiscoveryFinished();
                } else if (ACTION_BLUETOOTH_DEVICE_FOUND.equals(action)) {
                    onBluetoothDeviceFound(intent);
                } else if (ACTION_CALL_CHANGED.equals(action)) {
                    onCallStateChanged(intent);
                } else if (ACTION_CONNECTION_STATE_CHANGED.equals(action)) {
                    onConnectionStateChanged(intent);
                } else if (ACTION_PAIRING_REQUEST.equals(action)) {
                    onPairingRequest(intent);
                } else if (ACTION_BOND_STATE_CHANGED.equals(action)) {
                    BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                    int state = intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, -1);
                    LogUtil.info(TAG, "LinkReceiver state:" + state);
                    LinkController.getInstance().onBluetoothBondStateChanged(state, device);
                } else if (ACTION_USER_SWITCHED.equals(action)) {
                    LogUtil.info(TAG, "LinkReceiver ACTION_USER_SWITCHED");
                    LinkController.getInstance().switchUserAccount();
                } else if (ACTION_AA_APPDRAWER.equals(action)) {
                    LogUtil.info(TAG, "LinkReceiver ACTION_AA_APPDRAWER");
                    LinkController.getInstance().clickAaIcon(AA_APPDRAWER);
                } else if (ACTION_AA_SHORTCUT.equals(action)) {
                    LogUtil.info(TAG, "LinkReceiver ACTION_AA_SHORTCUT");
                    LinkController.getInstance().clickAaIcon(AA_SHORTCUT);
                } else if (ACTION_CP_SHORTCUT.equals(action)) {
                    LogUtil.info(TAG, "LinkReceiver ACTION_CP_SHORTCUT");
                    LinkController.getInstance().clickCpIcon(CP_SHORTCUT);
                }
            }
        }
    };


    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent != null) {
            String action = intent.getAction();
            LogUtil.info(TAG, "LinkReceiver action:" + action);
            if (MediaNotificationController
                    .ACTION_NOTICATION_ONCLICK_MEDIA.equals(action)) {
                LogUtil.info(TAG, "LinkReceiver ACTION_NOTICATION_ONCLICK_MEDIA");
                LinkController.getInstance()
                    .showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_MEDIA);
            } else if (PhoneNotificationController
                    .ACTION_NOTICATION_ONCLICK_PHONE.equals(action)) {
                LogUtil.info(TAG, "LinkReceiver ACTION_NOTICATION_ONCLICK_PHONE");
                LinkController.getInstance()
                    .showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_PHONE);
            } else if (StatusBarNotificationController
                    .ACTION_NOTICATION_ONCLICK_DEVICE.equals(action)) {
                LogUtil.info(TAG, "LinkReceiver ACTION_NOTICATION_ONCLICK_DEVICE");
                StatusBarNotificationController.getInstance()
                    .handleDeviceButtonPress();
            } else if (MediaNotificationController
                    .ACTION_NOTICATION_ONCLICK_DEFAULT.equals(action)) {
                LogUtil.info(TAG, "LinkReceiver ACTION_NOTICATION_ONCLICK_DEFAULT");
                LinkController.getInstance()
                    .showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
            } else if (MediaNotificationController.ACTION_NOTICATION_ONCLICK_HOME.equals(action)) {
                LogUtil.info(TAG, "LinkReceiver ACTION_NOTICATION_ONCLICK_HOME");
                LinkController.getInstance()
                    .showMirrorHmi(DeviceMirrorConst.HmiLastMode.MIRROR_DEFAULT);
            } else if (PhoneNotificationController
                    .INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE.equals(action)) {

                boolean isCallActive = intent.getBooleanExtra(
                    PhoneNotificationController.INTENT_BUNDLE_KEY_WIDGET_CALL_ACTIVE, true);
                LogUtil.info(TAG, "LinkReceiver INTENT_ACTION_PROJECTION_WIDGET_CALL_ACTIVE: " + isCallActive);
                PhoneNotificationController.getInstance().updateCallActiveState(!isCallActive);
            }
        }
    }

    private UsbDevice getUsbDevice(Intent intent) {
        UsbDevice usbDevice = null;
        if (intent != null) {
            usbDevice = intent.<UsbDevice>getParcelableExtra(UsbManager.EXTRA_DEVICE);
        }
        return usbDevice;
    }

    private void onDiscoveryStarted() {
        DeviceMonitor.getInstance().onDiscoveryStarted();
    }

    private void onDiscoveryFinished() {
        DeviceMonitor.getInstance().onDiscoveryFinished();
    }

    private void onBluetoothDeviceFound(Intent intent) {
        if (intent != null) {
            BluetoothDevice bluetoothDevice = intent.getParcelableExtra(
                    android.bluetooth.BluetoothDevice.EXTRA_DEVICE);
            DeviceMonitor.getInstance().onBluetoothDeviceFound(bluetoothDevice);
        }
    }

    private void onCallStateChanged(Intent intent) {
        Object extra = intent.getExtra(BluetoothHeadsetClient.EXTRA_CALL);
        if (!(extra instanceof BluetoothHeadsetClientCall)) {
            LogUtil.info(TAG, "extra " + BluetoothHeadsetClient.EXTRA_CALL
                + " is not a BluetoothHeadsetClientCall: " + extra);
            return;
        }
        BluetoothHeadsetClientCall clientCall = (BluetoothHeadsetClientCall)extra;
        int state = clientCall.getState();
        String callerNumber = clientCall.getNumber();
        boolean isMultiParty = clientCall.isMultiParty();
        LogUtil.info(TAG, "onCallStateChanged, state = "
                + state + ", isMultiParty = " + isMultiParty + ", id = " + clientCall.getId());
        if (BluetoothHeadsetClientCall.CALL_STATE_ACTIVE == state
                || BluetoothHeadsetClientCall.CALL_STATE_HELD == state
                || BluetoothHeadsetClientCall.CALL_STATE_ALERTING == state) {
            PhoneNotificationController.getInstance().updateAaInCall(true, state, callerNumber,
                isMultiParty);
        } else if (BluetoothHeadsetClientCall.CALL_STATE_TERMINATED == state) {
            PhoneNotificationController.getInstance().updateAaInCall(false, state, callerNumber,
                isMultiParty);
        }
    }

    private void onConnectionStateChanged(Intent intent) {

    }

    private void onPairingRequest(Intent intent) {
        LogUtil.info(TAG, "onPairingRequest aapaap");
        //BluetoothController.getInstance().onPairingRequest(intent);
        LinkController.getInstance().onPairingRequest(intent);
    }

}
