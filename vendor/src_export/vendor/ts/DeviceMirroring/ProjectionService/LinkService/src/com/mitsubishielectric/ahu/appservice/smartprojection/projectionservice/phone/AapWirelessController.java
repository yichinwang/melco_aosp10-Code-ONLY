///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    AapWirelessController.java
/// @brief   The controller of wireless Android Auto.
/// @details The controller of wireless Android Auto.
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

import android.bluetooth.BluetoothSocket;

import android.os.Handler;
import android.os.Message;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.StatusConst;

import java.util.ArrayList;

/**
 * The controller of wireless Android Auto.
 */
public class AapWirelessController extends WireLessPhoneController {

    private static final int RETRY_TIME = 100;

    private static final int WAIT_TIME_OUT = 25000;

    private static final int HANDLER_TYPE_RETRY = 0;

    private static final int HANDLER_TYPE_TIME_OUT = 1;

    private ArrayList<DeviceMirrorDevice> mDevicesList = new ArrayList<DeviceMirrorDevice>();

    @Override
    public boolean checkSupportDevice(DeviceMirrorDevice linkDevice) {
        return false;
    }

    private Handler mHandler = new Handler() {

        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case HANDLER_TYPE_RETRY:
                    checkToConnect((DeviceMirrorDevice) msg.obj);
                    break;
                case HANDLER_TYPE_TIME_OUT:
                    connectTimeOut();
                    break;
                default:
                    break;
            }
        }
    };

    private void connectTimeOut() {
        mHandler.removeMessages(HANDLER_TYPE_RETRY);
    }


    /**
     * Whether support Aap wireless .
     *
     * @param bluetoothSocket The remote bluetooth socket.
     * @param linkDevice      The LinkService.
     * @return true:support,false:not support.
     */
    public boolean checkSupportDevice(BluetoothSocket bluetoothSocket, DeviceMirrorDevice
            linkDevice) {
        if (mPhoneManager != null) {
            return mPhoneManager.checkSupportAapWireless(bluetoothSocket, linkDevice);
        }
        return false;
    }

    /**
     * The method of connect wireless device.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     * @param linkDevice      The remote device.
     * @return 0: Allow to call the method of connect .
     */
    public int connectDevice(BluetoothSocket bluetoothSocket, DeviceMirrorDevice linkDevice) {
        int state = 0;
        if (mPhoneManager != null) {
            state = mPhoneManager.connect(bluetoothSocket, linkDevice);
        }
        return state;
    }

    @Override
    public int connect(DeviceMirrorDevice linkDevice) {
        //checkToConnect(linkDevice);
        //mHandler.sendEmptyMessageDelayed(HANDLER_TYPE_TIME_OUT, WAIT_TIME_OUT);
        int state = -1 ;
        if (mPhoneManager != null) {
            state = mPhoneManager.connect(linkDevice);
        }
        LogUtil.info(TAG,"connect state: " + state);
        return super.connect(linkDevice);
    }

    @Override
    public int disConnect(DeviceMirrorDevice linkDevice, StatusConst.ConnectErrorCode connectErrorCode) {
        int state = 0;
        if (linkDevice != null && mPhoneManager != null) {
            state = mPhoneManager.disConnect(linkDevice, connectErrorCode);
        }
        return state;
    }

    /**
     * Add the device of the support wireless app in the list.
     *
     * @param linkDevice
     *         the device of the support wireless app
     */
    public void addSupportAppWireLessDevice(DeviceMirrorDevice linkDevice) {
        if (!mDevicesList.contains(linkDevice)) {
            LogUtil.info(TAG, "addSupportAppWireLessDevice linkDevice : " + linkDevice);
            mDevicesList.add(linkDevice);
        }
    }

    /**
     * Remove the device of the support wireless app from the list.
     *
     * @param linkDevice
     *         the device of the support wireless app
     */
    public void removeSupportAppWireLessDevice(DeviceMirrorDevice linkDevice) {
        mDevicesList.remove(linkDevice);
    }

    private void checkToConnect(DeviceMirrorDevice linkDevice) {
        if (mDevicesList.contains(linkDevice)) {
            if (mPhoneManager != null) {
                mPhoneManager.connect(linkDevice);
            }
            mHandler.removeMessages(HANDLER_TYPE_TIME_OUT);
        } else {
            Message msg = new Message();
            msg.what = HANDLER_TYPE_RETRY;
            msg.obj = linkDevice;
            mHandler.sendMessageDelayed(msg, RETRY_TIME);
        }
    }

}
