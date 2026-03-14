/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayWiFiCapUpdate.java
/// @brief    CarPlayWiFiCapUpdate.
/// @details  CarPlayWiFiCapUpdate.
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-12-31
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-12-31               chaoyankai         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.connect;


import android.os.Message;
import android.os.Looper;
import android.os.HandlerThread;
import android.os.SystemClock;
import com.android.internal.util.State;
import com.android.internal.util.StateMachine;
import android.bluetooth.BluetoothSocket;


import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.IpodIapConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapController;
import com.mitsubishielectric.ahu.appservice.smartprojection.ipod.IapDeviceConfig;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ts.CarPlayStack;

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.common.CpConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport.CarPlayTransport;

import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.ArrayList;

public class CarPlayIapSessionManager {

    private static final String TAG = "CarPlayIapSessionManager";

    public static final int WIRELESS_NOT_ACTIVED = 0;

    private CarPlayManager mManager;

    private CarPlayConnect mConnect;

    private IapController mIapController;

    private CarPlayTransport mCarPlayTransport;

    private int mUsbSessionHandle;
    private int mBtSessionHandle;
    private int mWiFiSessionHandle;

    private int mIapAuthingType;

    private byte[] mDisableBtAddr;

    private static final long REQUEST_WAIT_TIME_MS = 1000;

    private static final int WAIT_IAP_DEINIT_SLEEP_1000 = 1000;

    private final Semaphore mWiredIapDeInitSemaphore = new Semaphore(0);
    private final Semaphore mBtIapDeInitSemaphore = new Semaphore(0);

    /**
     * Construct this is construct function of the class.
     *
     * @param manager is callback handler from manager module
     */
    public CarPlayIapSessionManager(CarPlayManager manager, CarPlayConnect connect) {
        mManager = manager;

        mConnect = connect;

        mIapController = IapController.getInstance();

        mCarPlayTransport = CarPlayTransport.getInstance();

        mUsbSessionHandle = -1;
        mBtSessionHandle = -1;
        mWiFiSessionHandle = -1;

        mIapAuthingType = CarPlayConnect.IAP_SESSION_TYPE_UNKNOWN;
    }

    /**
     * setUsbInitHandle.
     */
    public void setUsbInitHandle(int usbSessionHandle) {
        this.mUsbSessionHandle = usbSessionHandle;
        LogUtil.info(TAG, "startIapInit usbSessionHandle = " + this.mUsbSessionHandle);
    }

    /**
     * getInitHandle.
     */
    public int getInitHandle(int transportMode) {
        if (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_BT) {
            return this.mBtSessionHandle;
        } else if (transportMode == IpodIapConst.TransportMode.TRANSPORT_MODE_USB_CP) {
            return this.mUsbSessionHandle;
        } else {
            return -1;
        }
    }

    /**
     * This command using to start iap authentication.
     */
    public int startIapInit(DeviceMirrorDevice device, int sessionType, boolean isAutoReConnect) {
        LogUtil.info(TAG, "startIapInit sessionType = " + sessionType);
        if (device == null) {
            LogUtil.info(TAG, "startIapInit error  device is null");
            return -1;
        }

        mIapAuthingType = sessionType;

        if (sessionType == CarPlayConnect.IAP_SESSION_TYPE_USB) {
            mManager.setupIap2(device, DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY, false);
            //mUsbSessionHandle = device.getDeviceHandle();

            return device.getDeviceHandle();
        } else if (sessionType == CarPlayConnect.IAP_SESSION_TYPE_BT) {
            boolean ret = mManager.setupIap2(device, DeviceMirrorConst.DeviceMirrorMode
                .DEVICE_MIRROR_MODE_CARPLAY, isAutoReConnect);
            if (!ret) {
                LogUtil.info(TAG, "Iap over Bt start failed");
                return CpConst.ABORT_ERROR_CODE;
            }

            mBtSessionHandle = device.getDeviceHandle();

            return device.getDeviceHandle();
        } else if (sessionType == CarPlayConnect.IAP_SESSION_TYPE_WIFI) {
            IapController iapController = IapController.getInstance();
            IapDeviceConfig iapDeviceConfig = new IapDeviceConfig();
            mManager.getVehicleDataConfig(iapDeviceConfig);

            String serialNum = "";
            int port = -1;

            if (device.getUsbDevice() != null) {
                serialNum = device.getUsbDevice().getSerialNumber();
            } else if (device.getBluetoothDevice() != null) {
                serialNum = device.getBluetoothDevice().getAddress();
                serialNum = serialNum.replace(":", "");
            }
            // 1. Because Carplay's wireless and wired device's DeviceId are
            // consistent, iap-certified portNo cannot use DeviceId alone.
            // 2. We use DeviceId and LinkType as portNo. Since the LinkType
            // has only two bits, we use DeviceId to shift left by two + LinkType as portNo.
            port = device.getDeviceId();
            port = port << 2 + device.getLinkType();
            String devnode = "/dev/softap0";
            int connectmode = 1;
            iapDeviceConfig.setDeviceNode(devnode);
            iapDeviceConfig.setSerialNumber(serialNum);
            iapDeviceConfig.setConnectMode(connectmode);
            iapDeviceConfig.setIapPortNum(port);
            iapDeviceConfig.setDeviceId(port);
            iapDeviceConfig.setTransportMode(IpodIapConst.TransportMode.TRANSPORT_MODE_WIFI);
            iapDeviceConfig.setWirelessCarPlayActive(WIRELESS_NOT_ACTIVED);

            if (mManager.checkIsSupportEap()) {
                LogUtil.info(TAG, "add eap info for wireless cp");
                final ArrayList<IapDeviceConfig.EapInfo> eapInfolist = new ArrayList<IapDeviceConfig.EapInfo>();
                IapDeviceConfig.EapInfo eapInfo = iapDeviceConfig.new EapInfo();
                eapInfo.mEapId = 0x00;
                eapInfo.mNativeTransportId = 0x00; // only set for "EAP over native transport"
                eapInfo.mEapMatchAction = 0x00; // NO ACTION
                // CACDF-94969, changed Eapname from com.fcagroup.us.uconnect to com.fcagroup.us.nguaa
                // com.fcagroup.us.uconnect is for AndroidAuto, com.fcagroup.us.nguaa is for Carplay
                eapInfo.mEapName = "com.fcagroup.us.nguaa";
                eapInfo.mIsIap2ForNative = 0; // EAP over iAP2
                eapInfo.mSupportCarPlay = 1; // match with an app that supports CarPlay

                eapInfolist.add(eapInfo);
                iapDeviceConfig.setEapInfoList(eapInfolist);
                iapDeviceConfig.setEapInfoNum(1);
            }

            if (device.isWireLessLink()) {
                int handle = iapController.iap_init(iapDeviceConfig);

                // CACDF-53979 deinit calling missing in previous wired cp connection.
                // Add extra deinit for previous connection,
                // call init again after 1s.
                if (handle == mWiFiSessionHandle) {
                    LogUtil.info(TAG, "wifiInit curHandle:" + handle
                        + ", preHandle:" + mWiFiSessionHandle);
                    iapController.iap_deinit(handle);

                    // sleep 1s.
                    SystemClock.sleep(WAIT_IAP_DEINIT_SLEEP_1000);

                    handle = iapController.iap_init(iapDeviceConfig);
                }

                device.setDeviceHandle(handle);
                mWiFiSessionHandle = handle;

                LogUtil.info(TAG, "mWifiDeviceHandle device:" + device + ", handle:" + handle);
            } else {
                LogUtil.info(TAG, "disableBluetooth device is not wireless mode!");
            }

            return device.getDeviceHandle();
        }

        return -1;
    }

    /**
     * This notify from IapService indicating iap session init completed.
     */
    public void notifyIapInitStatus(int handle) {
        LogUtil.info(TAG, "notifyIapInitStatus handle = "
            + handle + " mIapAuthingType = " + mIapAuthingType);

        if (mIapAuthingType == CarPlayConnect.IAP_SESSION_TYPE_USB) {

            // mUsbSessionHandle = handle;
            mIapAuthingType = CarPlayConnect.IAP_SESSION_TYPE_UNKNOWN;

        } else if (mIapAuthingType == CarPlayConnect.IAP_SESSION_TYPE_BT) {

            // mBtSessionHandle = handle;
            mIapAuthingType = CarPlayConnect.IAP_SESSION_TYPE_UNKNOWN;

        } else if (mIapAuthingType == CarPlayConnect.IAP_SESSION_TYPE_WIFI) {

            // notify wificonnect IAP_OVER_WIFI_COMPLETED
            mConnect.notifyIapOverWiFiCompled();

            // mWiFiSessionHandle = handle;
            mIapAuthingType = CarPlayConnect.IAP_SESSION_TYPE_UNKNOWN;
            //call startcallstates
            LogUtil.info(TAG, " call StartCallStateUpdates" + "handle = " + handle);
            mIapController.iap_startTelephony(handle);
        }
    }

    /**
     * This command using to stop iap session.
     */
    public void startIapDeinit(DeviceMirrorDevice device, int sessionType, byte[] btAddr) {
        LogUtil.info(TAG, "startIapDeinit sessionType = " + sessionType + ",LinkDevice:" + device);

        if (sessionType == CarPlayConnect.IAP_SESSION_TYPE_USB) {
            LogUtil.info(TAG, "startIapDeinit mUsbSessionHandle = " + mUsbSessionHandle);
            if (mUsbSessionHandle >= 0) {
                device.setDeviceHandle(mUsbSessionHandle);
                mIapController.closeIapAuthenticate(device);
            }
            try {
                if (mWiredIapDeInitSemaphore.tryAcquire(
                    REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                    // donothing
                } else {
                    LogUtil.debug(TAG, "Wired startIapDeinit timeout");
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(exception);
            }

            mUsbSessionHandle = -1 ;
            LogUtil.info(TAG, "Wired startIapDeinit completed");

        } else if (sessionType == CarPlayConnect.IAP_SESSION_TYPE_BT) {
            LogUtil.info(TAG, "startIapDeinit mBtSessionHandle = " + mBtSessionHandle);

            mDisableBtAddr = btAddr;
            if (mBtSessionHandle >= 0) {
                device.setDeviceHandle(mBtSessionHandle);
                mIapController.closeIapAuthenticate(device);
                mCarPlayTransport.close(CarPlayTransport.CARPLAY_TRANSPORT_BT);

                if (mDisableBtAddr != null) {
                    LogUtil.info(TAG, "notifyIapDeinitStatus mDisableBtAddr is not null");
                    mManager.notifyDisableBluetooth(mDisableBtAddr);
                    mDisableBtAddr = null;
                }

                if (device.isWireLessLink()) {
                    LogUtil.info(TAG, "is isWireLessLink");
                    device.setDeviceHandle(mWiFiSessionHandle);
                }

                // used to iap over bt switch device.
                try {
                    if (mBtIapDeInitSemaphore.tryAcquire(
                        REQUEST_WAIT_TIME_MS, TimeUnit.MILLISECONDS)) {
                        // donothing
                    } else {
                        LogUtil.debug(TAG, "Bt startIapDeinit timeout");
                    }
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException(exception);
                }

                mBtSessionHandle = -1 ;
                LogUtil.info(TAG, "BT startIapDeinit completed");
            }
        } else if (sessionType == CarPlayConnect.IAP_SESSION_TYPE_WIFI) {
            LogUtil.info(TAG, "startIapDeinit mWiFiSessionHandle = " + mWiFiSessionHandle);

            if (mWiFiSessionHandle >= 0) {
                device.setDeviceHandle(mWiFiSessionHandle);
                mIapController.closeIapAuthenticate(device);
                mCarPlayTransport.close(CarPlayTransport.CARPLAY_TRANSPORT_WIFI);
                mWiFiSessionHandle = -1 ;
            }
        }
    }

    /**
     * CACDF-43596.
     * upCarPlayNetInf.
     */
    public void upCarPlayNetInf(int isWifiConnected, int usbPort) {
        LogUtil.info(TAG, "upCarPlayNetInf isWifiConnected: " + isWifiConnected
                  + "usbPort: " + usbPort);
        mIapController.upCarPlayNetInf(isWifiConnected, usbPort);
    }

    /**
     * This notify from IapService indicating iap session deinit completed.
     */
    public void notifyIapDeinitStatus(int handle) {
        LogUtil.info(TAG, "notifyIapDeinitStatus handle : " + handle);

        if (mUsbSessionHandle == handle) {
            // nothing
            // mUsbSessionHandle = -1;

            mWiredIapDeInitSemaphore.release();
        } else if (mBtSessionHandle == handle) {

            // mBtSessionHandle = -1;
            mBtIapDeInitSemaphore.release();
        } else if (mWiFiSessionHandle == handle) {

            // mWiFiSessionHandle = -1;
        }

    }

    /**
     * This api is used to get working handle.
     */
    public int getConnectedIapHandle() {
        LogUtil.info(TAG, "getConnectedIapHandle mUsbSessionHandle = " + mUsbSessionHandle
            + " mWiFiSessionHandle = " + mWiFiSessionHandle);
        if (mWiFiSessionHandle != -1) {
            return mWiFiSessionHandle;
        } else {
            return mUsbSessionHandle;
        }
    }

}

