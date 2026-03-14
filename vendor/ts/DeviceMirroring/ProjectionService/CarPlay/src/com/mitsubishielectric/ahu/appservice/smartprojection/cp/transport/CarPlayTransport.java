/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayTransport.java
/// @brief    CarPlayTransport.
/// @details  CarPlayTransport.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-09-06
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-09-06               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;

// import java.net.ServerSocket;
// import java.net.Socket;
//import java.net.ServerSocket;
//import java.net.Socket;
import android.net.LocalServerSocket;
import android.net.LocalSocket;
import android.util.Log;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.bluetooth.BluetoothAdapter;
import android.hardware.usb.UsbDevice;
import android.os.ParcelUuid;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.Set;
import java.util.Iterator;
import java.util.UUID;
import java.util.Arrays;


/**
 * Transport module of CarPlay.
 */

public class CarPlayTransport {

    public static final int CARPLAY_TRANSPORT_NONE = 0;
    public static final int CARPLAY_TRANSPORT_BT   = 1;
    public static final int CARPLAY_TRANSPORT_WIFI = 2;

    private static final String TAG = "CarPlayTransport";

    static CarPlayTransport sCarPlayTransport = null;

    private CarPlayBtTransport mBtTransport;
    private CarPlayWiFiTransport mWiFiTransport;

    /**
     * Construct this is construct function of the class.
     *
     */
    public CarPlayTransport() {
        mBtTransport = new CarPlayBtTransport(this);
        mWiFiTransport = new CarPlayWiFiTransport(this);

        sCarPlayTransport = this;
    }


    /**
     *  Obtain an instance of the CarPlayTransport class.
     *  This is the generic method to get an instance of the class. The first instance should be
     *  retrieved using the getInstanceWithContext method.
     */
    public static CarPlayTransport getInstance() {
        if (sCarPlayTransport == null) {
            throw new IllegalStateException(
                    "Attempted to retrieve a CarPlayTransport before construct was called.");
        }
        return sCarPlayTransport;
    }


    /**
     * init bt or wifi channel.
     *
     * @return result.
     */
    public int init() {
        LogUtil.info(TAG, "init");
        // init mBtTransport
        mBtTransport.init();
        // init mWiFiTransport
        mWiFiTransport.init();
        return 0;
    }

    /**
     * send msg to wifi native socket.
     *
     * @return      [description]
     */
    public int sendMsgToNative(int type, byte[] msg) {
        if (type == CARPLAY_TRANSPORT_WIFI) {
            return mWiFiTransport.sendMsgToNative(msg);
        }
        return 0;
    }

    /**
     * open bt or wifi channel.
     *
     * @param type indicating open bt or wifi channel.
     * @return result.
     */
    public int open(int type) {
        LogUtil.info(TAG, "open type is " + type);
        if (type == CARPLAY_TRANSPORT_BT) {
            return mBtTransport.open();
        } else if (type == CARPLAY_TRANSPORT_WIFI) {
            return mWiFiTransport.open();
        }

        return 0;
    }


    /**
     * close bt or wifi channel.
     *
     * @return result.
     */
    public int close(int type) {
        LogUtil.info(TAG, "close type" + type);
        if (type == CARPLAY_TRANSPORT_BT) {
            mBtTransport.close();
        } else if (type == CARPLAY_TRANSPORT_WIFI) {
            mWiFiTransport.close();
        }


        return 0;
    }

    /**
     * deinit bt or wifi channel.
     *
     * @param type indicating deinit bt or wifi channel.
     * @return result.
     */
    public int deinit(int type) {
        LogUtil.info(TAG, "deinit type" + type);

        return 0;
    }


    /**
     * This method is used by CP.
     * update wireless bluetoothsocket.
     *
     * @param bluetoothSocket The remote bluetooth socket.
     */
    public void updateWirelessSocket(BluetoothSocket bluetoothSocket, BluetoothDevice btDev) {
        LogUtil.info(TAG, "updateWirelessSocket");
        mBtTransport.setmRfcommSocket(bluetoothSocket, btDev);
    }

    /**
     * This method is used by CP.
     * get whether wireless bluetoothsocket is null.
     *
     * @return result.
     */
    public boolean checkCpRfcommActive() {
        return mBtTransport.checkCpRfcommActive();
    }
}

