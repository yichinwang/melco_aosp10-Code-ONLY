///////////////////////////////////////////////////////////////////////////////
/// @file    ModeController.java
/// @brief   Mode Controller For Apple Device.
/// @details Mode control operation for Apple devices.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -------------------------------------------------------------------------
/// DATE                           NAME                   DESCRIPTION
/// 2018-06-07                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;

import java.util.List;
import java.util.Vector;

/**
 * ModeController: Mode Controller For Apple Device.
 */
public class ModeController {

    /**
     * TAG.
     */
    private static final String TAG = "ModeController";

    /**
     * SystemProperties key : sys.usb.port.device.
     */
    private static final String SYS_USB_PORT_DEVICE = "sys.usb.port.device";

    /**
     * Default parameter of the controlTransferOut time out.
     */
    private static final int TIME_OUT = 0;

    /**
     * RequestType: USB Vendor Request for Apple Device to Get Supported Capabilities.
     * reference:Accessory Interface Specification R28 Page 536 Table 51-3.
     */
    private static final int REQUEST_TYPE_SUPPORTS_PROTOCOL = 0xc0;

    /**
     * Request: USB Vendor Request for Apple Device to Get Supported Capabilities.
     * reference:Accessory Interface Specification R28 Page 536 Table 51-3.
     */
    private static final int REQUEST_SUPPORTS_PROTOCOL = 0x53;

    /**
     * The type of the USB Vendor Request values,Apple device supports Apple CarPlay.
     * reference:Accessory Interface Specification R28 Page 536 Table 51-4.
     */
    private static final int TYPE_DEVICE_SUPPORTS_APPLE_CARPLAY = 1;

    /**
     * usbx is got.
     */
    private static final int DO_SWITCH_USBX_IS_GOT = 1;

    // in order to reduce check cycle time, changed to 30ms.
    private static final int CKECK_ROLE_SWITCH_DEV_DELAY = 30;

    /**
     * The apple device id.
     */
    public static final int APPLE_DEVICE_ID = 0x05ac;

    /**
     * ModeController singleton object.
     */
    private static ModeController mModeController;

    /**
     * Context(Android App object).
     */
    private Context mContext;

    /**
     * The list of ModelListener.
     */
    private List<ModelListener> mModelListenerList = null;

    /**
     * Used for wired cp, to check usbx.
     */
    private HandlerThread mHandlerThread;
    private UsbxCheckHandler mUsbxCheckHandler;

    /**
     * Get the usb point with the sh command.
     *
     * @param linkDevice
     *            Usb connection device
     * @return usb point.
     */
    public String confirmUsbPort(DeviceMirrorDevice linkDevice) {
        String strPortNo = String.valueOf(linkDevice.getPortNo());
        LogUtil.info(TAG, "confirmUsbPort:" + strPortNo);
        ProjectionProperties.getInstance().set(SYS_USB_PORT_DEVICE, strPortNo);
        return strPortNo;
    }

    private class UsbxCheckHandler extends Handler {
        public UsbxCheckHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void dispatchMessage(Message msg) {
            super.dispatchMessage(msg);
            switch (msg.what) {
                case DO_SWITCH_USBX_IS_GOT:
                    // CACDF-43596.
                    // notify get ncm name.
                    String ncmIfname = null;
                    ncmIfname = notifyGetNcmIfname(msg.arg1);
                    if (ncmIfname == null) {
                        LogUtil.info(TAG, "usbx is not created for wired cp, try again.");
                        Message msg1 = new Message();
                        msg1.what = DO_SWITCH_USBX_IS_GOT;
                        msg1.arg1 = msg.arg1;
                        mUsbxCheckHandler.sendMessageDelayed(msg1,
                            CKECK_ROLE_SWITCH_DEV_DELAY);
                    }
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * switch usbx for cp.
     */
    public void switchUsbxIsGot(DeviceMirrorDevice linkDevice) {
        // After the switch ends, the usbx will be got from CMS.
        // After that, usbx will be up and start cp session.
        if (linkDevice.isCarPlayMode()) {
            Message msg = new Message();
            msg.what = DO_SWITCH_USBX_IS_GOT;
            msg.arg1 = linkDevice.getDeviceId();
            LogUtil.info(TAG, "id = " + msg.arg1);
            mUsbxCheckHandler.sendMessageDelayed(msg, CKECK_ROLE_SWITCH_DEV_DELAY);
        }
    }

    /**
     * ModeController Constructor, Because it is a singleton, it is a private method.
     *
     * @param context
     *         context
     */
    private ModeController(Context context) {
        mContext = context;
        mModelListenerList = new Vector<ModelListener>();
        LogUtil.info(TAG, "ModeController Create!");

        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();
        mUsbxCheckHandler =
            new UsbxCheckHandler(mHandlerThread.getLooper());
    }

    /**
     * Get the method of the singleton object. For thread safety, so it needs to be synchronized.
     *
     * @param context
     *         context
     *
     * @return ModeController
     */
    public static synchronized ModeController getInstance(Context context) {
        if (mModeController == null) {
            mModeController = new ModeController(context);
        }
        return mModeController;
    }

    /**
     * Check if the connected device supports Carplay.
     *
     * @param device
     *         Usb connection device
     *
     * @return true supports, false not supports.
     */
    public boolean checkSupportCarPlay(UsbDevice device) {

        LogUtil.info(TAG, "checkSupportCarPlay start!");

        // If the device is null, the call is wrong and returns false.
        if (device == null) {
            LogUtil.debug(TAG, "checkSupportCarPlay the device is null!");
            return false;
        }

        // Get the device's Connection object for command operations on USB.
        UsbDeviceConnection conn = getUsbDeviceConnection(device);

        // if you fail to get an Connection object, return false.
        if (conn == null) {
            LogUtil.debug(TAG, "checkSupportCarPlay getUsbDeviceConnection fial!");
            return false;
        }

        // USB instruction operation, reference : Accessory Interface Specification R28 Page 536
        // Table 51-3.   USB Vendor Request for Apple Device to Get Supported Capabilities
        // Field         Value  Comments
        // bmRequestType 0xc0   Device-to-host request, vendor-defined type, device is recipient
        // bRequest      0x53   Vendor-defined USB get enabled capabilities request
        // wValue        0x00   Reserved
        // wIndex        0x00   Reserved
        // wLength       4      4 bytes expected
        final int size4 = 4;
        final int size3 = 3;
        final int size2 = 2;
        UsbControlPackage item = new UsbControlPackage();
        item.mRequestType = REQUEST_TYPE_SUPPORTS_PROTOCOL;
        item.mRequest = REQUEST_SUPPORTS_PROTOCOL;
        item.mIndex = 0;
        item.mValue = 0;
        item.mBuffer = new byte[size4];
        int result = controlTransferOut(conn, item);
        conn.close();

        // result < 0, usb command failed to send, return false.
        if (result < 0) {
            LogUtil.debug(TAG, "checkSupportCarPlay controlTransferOut fial!");
            return false;
        }

        final int size = 8;
        int type = item.mBuffer[size3] << size | item.mBuffer[size2] << size | item.mBuffer[1]
                << size | item.mBuffer[0];
        LogUtil.info(TAG, "checkSupportCarPlay Apple device supports type is " + type);

        // result, reference : Accessory Interface Specification R28 Page 536
        // Table 51-4. USB Vendor Request wValues (bitfield)
        // Value Description
        // 0x00  Default value
        // 0x01  Apple device supports Apple CarPlay (see CarPlay (page 267))
        // All other values Reserved
        switch (type) {
            case TYPE_DEVICE_SUPPORTS_APPLE_CARPLAY:
                return true;
            default:
                break;
        }
        return false;
    }

    /**
     * Get the device's Connection object for command operations on USB.
     *
     * @param device
     *         Usb connection device
     *
     * @return connection
     */
    private UsbDeviceConnection getUsbDeviceConnection(UsbDevice device) {
        UsbDeviceConnection conn = null;
        UsbManager usbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        if (usbManager != null && usbManager.hasPermission(device)) {
            UsbInterface usbInterface = device.getInterface(0);
            conn = usbManager.openDevice(device);
            if (conn != null) {
                //conn.claimInterface(usbInterface, true);
            } else {
                LogUtil.error(TAG, "getUsbDeviceConnection conn is null!");
            }
        } else {
            LogUtil.error(TAG, "getUsbDeviceConnection not has permission!");
        }
        return conn;
    }

    private String notifyGetNcmIfname(int deviceId) {
        String result = null;
        if (mModelListenerList != null && !mModelListenerList.isEmpty()) {
            for (ModelListener modelListener : mModelListenerList) {
                if (modelListener != null) {
                    result = modelListener.getNcmIfname(deviceId);
                }
            }
        }
        return result;
    }

    /**
     * Sends an operation request to the USB via the USB command port.
     *
     * @param conn
     *         usb connection
     * @param item
     *         Usb instruction operation package
     *
     * @return USB instruction operation result
     */
    private int controlTransferOut(UsbDeviceConnection conn, UsbControlPackage item) {
        if (conn == null || item == null) {
            return -1;
        }
        return conn.controlTransfer(item.mRequestType, item.mRequest, item.mValue, item.mIndex,
                item.mBuffer, item.mBuffer == null ? 0 : item.mBuffer.length, TIME_OUT);
    }

    /**
     * he Usb instruction operates on package classes.
     */
    private class UsbControlPackage {

        /**
         * bmRequestType.
         */
        public int mRequestType;

        /**
         * bRequest.
         */
        public int mRequest;

        /**
         * wValue.
         */
        public int mValue;

        /**
         * wIndex.
         */
        public int mIndex;

        /**
         * wLength.
         */
        public byte[] mBuffer;
    }

    /**
     * Add a callback list.
     *
     * @param listener
     *         IapListener
     */
    public void addModelListener(ModelListener listener) {
        if (mModelListenerList != null && listener != null) {
            mModelListenerList.add(listener);
        }
    }

    /**
     * Remove a callback list.
     *
     * @param listener
     *         IapListener
     */
    public void removeModelListener(ModelListener listener) {
        if (mModelListenerList != null && !mModelListenerList.isEmpty() && listener != null
                && mModelListenerList.contains(listener)) {
            mModelListenerList.remove(listener);
        }
    }

    /**
     * Clear callback queue.
     */
    public void removeAllModeListener() {
        if (mModelListenerList != null && !mModelListenerList.isEmpty()) {
            mModelListenerList.clear();
        }
    }

    /**
     * Remove the role switch check message when connect failed.
     */
    public void removeRoleSwitchCheckMsg() {
        mUsbxCheckHandler.removeMessages(DO_SWITCH_USBX_IS_GOT);
    }

    /**
     * Check whether the device is Apple device.
     *
     * @param device The device will be checked.
     * @return true:apple device ,false: not apple device.
     */
    public boolean checkAppleDevice(DeviceMirrorDevice device) {
        boolean appleDevice = false;
        if (device != null) {
            UsbDevice usbDevice = device.getUsbDevice();
            if (usbDevice != null) {
                int deviceId = usbDevice.getVendorId();
                LogUtil.info(TAG, "checkAppleDevice deviceId:" + deviceId);
                if (deviceId == APPLE_DEVICE_ID) {
                    appleDevice = true;
                }
            }
        }
        LogUtil.info(TAG, "checkAppleDevice is Apple device : " + appleDevice);
        return appleDevice;
    }

}
