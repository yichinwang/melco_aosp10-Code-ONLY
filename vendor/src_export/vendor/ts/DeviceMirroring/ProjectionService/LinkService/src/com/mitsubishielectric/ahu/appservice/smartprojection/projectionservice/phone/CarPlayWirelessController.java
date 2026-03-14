///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayWireController.java
/// @brief   The controller of Wireless CarPlay.
/// @details The controller of Wireless CarPlay.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-27
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-27                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Context;
import android.os.ParcelUuid;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.LinkController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.device.DeviceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.ProjectionAvailableManager;

import java.io.IOException;
import java.util.UUID;

/**
 * The controller of Wireless CarPlay.
 */
public class CarPlayWirelessController extends WireLessPhoneController {

    /**
     * TAG.
     */
    public static final String TAG = "CarPlayWirelessController";

    // Wireless iAP : 00000000-deca-fade-deca-deafdecacafe
    // Wireless iAP v2 : 02030302-1d19-415f-86f2-22a2106a0a77
    private static final UUID KNOWN_UUID = UUID.fromString("fecacade-afde-cade-defa-cade00000000");

    /**
     * The device manager.
     */
    private DeviceManager mDeviceManager = null;

    @Override
    public void init(Context context, LinkController linkController) {
        super.init(context, linkController);
        mDeviceManager = DeviceManager.getInstance();
    }

    @Override
    public boolean checkSupportDevice(DeviceMirrorDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "checkSupportDevice the device is null!");
            return false;
        }
        if (!ProjectionAvailableManager.getInstance().isCpWirelessEnable()) {
            LogUtil.info(TAG, "checkAndroidDevice isCpWirelessEnable false");
            return false;
        }
        if (mDeviceManager.checkDeviceInDeviceList(device)) {
            LogUtil.info(TAG, "checkSupportDevice the device in the DeviceManager List!");
            return true;
        }
        BluetoothDevice bluetooth = device.getBluetoothDevice();
        if (bluetooth == null) {
            LogUtil.error(TAG, "checkSupportDevice the device has not the bluetooth device!");
            return false;
        }
        boolean isSupport = false;
        ParcelUuid[] uuids = bluetooth.getUuids();
        if (uuids != null) {
            for (int i = 0; i < uuids.length; i++) {
                String uuidstr = uuids[i].getUuid().toString();
                if (uuidstr.equals(KNOWN_UUID.toString())) {
                    isSupport = true;
                    LogUtil.info(TAG, "checkSupportDevice the device support Wireless Carplay! "
                            + "device name " + bluetooth.getName());
                    break;
                }
            }
        } else {
            LogUtil.error(TAG, "checkSupportDevice the bluetooth is not paired!");
        }
        return isSupport;
    }

    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        if (mPhoneManager != null) {
            return mPhoneManager.connect(linkDevice);
        }
        return super.connect(linkDevice);
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        if (mPhoneManager != null) {
            return mPhoneManager.disConnect(linkDevice, connectErrorCode);
        }
        return super.disConnect(linkDevice, connectErrorCode);
    }


    /**
     * Get Bluetooth Rfcomm socket.
     *
     * @param device
     *         device
     *
     * @return Bluetooth Rfcomm socket.
     */
    public BluetoothSocket getBluetoothSocket(DeviceMirrorDevice device) {
        if (device == null) {
            LogUtil.error(TAG, "getBluetoothSocket the device is null!");
            return null;
        }
        BluetoothDevice bluetooth = device.getBluetoothDevice();
        if (bluetooth == null) {
            LogUtil.error(TAG, "getBluetoothSocket the device has not the bluetooth device!");
            return null;
        }
        BluetoothSocket bluetoothSocket = null;
        ParcelUuid[] uuids = bluetooth.getUuids();
        if (uuids != null) {
            for (int i = 0; i < uuids.length; i++) {
                String uuidstr = uuids[i].getUuid().toString();
                if (uuidstr.equals(KNOWN_UUID.toString())) {
                    try {
                        bluetoothSocket = bluetooth.createRfcommSocketToServiceRecord(KNOWN_UUID);
                        LogUtil.info(TAG, "getBluetoothSocket the device createRfcommSocket！ "
                                + "device name " + bluetooth.getName());
                    } catch (IOException io) {
                        LogUtil.error(TAG, "This Device get mBluetoothSocket error! " + io
                                .getMessage());
                    }
                    if (bluetoothSocket != null) {
                        try {
                            bluetoothSocket.connect();
                            LogUtil.info(TAG, "getBluetoothSocket the device socket connect！ "
                                    + "device name " + bluetooth.getName());
                        } catch (IOException io) {
                            LogUtil.error(TAG, "This Device get mBluetoothSocket error! " + io
                                    .getMessage());
                        }
                    }
                    break;
                }
            }
        }
        return bluetoothSocket;
    }
}
