package com.mitsubishielectric.ahu.app.engmode.common.components;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import androidx.fragment.app.FragmentActivity;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeAppListItem;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeDetailModel;
import com.mitsubishielectric.ahu.app.engmode.domain.model.EngModeListModel;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class UsbBroadcastManager {


    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * boolean variable for Usb attached status.
     */
    private boolean mUsbStatus = false;


    private EngModeDetailModel mEngModeDetailModel;

    private EngModeListModel mEngModeListModel;


    BroadcastReceiver mUsbReceiver = new BroadcastReceiver() {
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                if (mEngModeDetailModel != null) {
                    mEngModeDetailModel.updateDisplayToast();
                } else if (mEngModeListModel != null) {
                    mEngModeListModel.updateDisplayToast();
                } else {
                    mLogerInstance.info(EngModeLogIds.USB_BROADCAST_MANAGER_INVALID_MODEL);
                }
                mLogerInstance.info(EngModeLogIds.USB_BROADCAST_MANAGER_USB_DISCONNECTED);
                mUsbStatus = true;
            } else if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                mUsbStatus = false;
                mLogerInstance.info(EngModeLogIds.USB_BROADCAST_MANAGER_USB_CONNECTED);
            } else {
                mLogerInstance.info(EngModeLogIds.USB_BROADCAST_MANAGER_INVALID_STATUS);
            }
            if (mEngModeDetailModel != null) {
                mEngModeDetailModel.notifyUsbStatus(mUsbStatus);
            } else if (mEngModeListModel != null) {
                mEngModeListModel.notifyUsbStatus(mUsbStatus);
            } else {
                mLogerInstance.info(EngModeLogIds.USB_BROADCAST_MANAGER_INVALID_MODEL);
            }
        }
    };


    /**
     * @brief UsbBroadcastManager default constructor
     */
    public UsbBroadcastManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }


    /**
     * @brief Method to get the Status of engmode.
     * @param  engModeDetailModel : EngModeMainModel - engModeMainModel
     */
    public void addMainDetailNotifyListener(EngModeDetailModel engModeDetailModel) {
        TraceLog.entryLog();
        mEngModeDetailModel = engModeDetailModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the Status of engmode.
     * @param  engModeListModel : EngModeListModel - engModeListModel
     */
    public void addListModelNotifyListener(EngModeListModel engModeListModel) {
        TraceLog.entryLog();
        mEngModeListModel = engModeListModel;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register receiver for USB device attached
     * @param mContext : Context of fragment activity
     */
    public void registerUsbAttachReceiver(FragmentActivity mContext) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        mContext.registerReceiver(mUsbReceiver, filter);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_REGISTERED_RECIEVER_FOR_USB_ATTACH);
    }


    /**
     * @brief Method to register receiver for USB device detached
     * @param mContext : Context of fragment activity
     */
    public void registerUsbDettachReceiver(FragmentActivity mContext) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        mContext.registerReceiver(mUsbReceiver, filter);
        mLogerInstance.info(EngModeLogIds.ENG_MODE_REGISTERED_RECIEVER_FOR_USB_DETACHED);
    }

    /**
     * @brief Method to unregister receiver for USB device detached
     */
    public void unRegisterReceiver(FragmentActivity context) {
        try {
            context.unregisterReceiver(mUsbReceiver);
            mLogerInstance.info(EngModeLogIds.ENG_MODE_UNREGISTERED_USB_RECIEVER);
        } catch (IllegalArgumentException ex) {
            TraceLog.exceptionLog(EngModeHmiConstants.TAG + "IllegalArgumentException ", ex);
            mLogerInstance.warn(EngModeLogIds.ENG_MODE_DETAIL_MODEL_UNREGISTER_REC_EXCEPTION);
        }
    }

    /**
     * @brief Method to get USB Device list.
     * @param context : context of FragmentActivity
     * @return EngModeListItem: Array List.
     */
    public List<EngModeAppListItem> getUsbDeviceInfo(FragmentActivity context) {
        TraceLog.entryLog();
        /**
         * Variables to USB Information.
         */
        HashMap<String, UsbDevice> usbInfo;
        List<EngModeAppListItem> usbDeviceList = new ArrayList<>();
        UsbManager usbManager = context.getSystemService(UsbManager.class);
        if (usbManager != null) {
            usbInfo = usbManager.getDeviceList();
            if (usbInfo != null) {
                Iterator<UsbDevice> deviceIterator = usbInfo.values().iterator();
                EngModeAppListItem newInfo;
                while (deviceIterator.hasNext()) {
                    UsbDevice device = deviceIterator.next();
                    newInfo = new EngModeAppListItem();
                    newInfo.setPropertyName(device.getDeviceName());
                    newInfo.setPropertyValue(String.valueOf(device.getProductId()));
                    usbDeviceList.add(newInfo);
                }
            } else {
                mLogerInstance.warn(EngModeLogIds
                        .ENG_MODE_DATA_SOURCE_GET_USBDEVICEINFO_USBINFO_NULL);
            }
        } else {
            mLogerInstance.warn(EngModeLogIds
                    .ENG_MODE_DATA_SOURCE_GET_USBDEVICEINFO_USBMANAGER_NULL);
        }
        TraceLog.exitLog();
        return usbDeviceList;
    }

    /**
     * @brief Method to check if USB device is attached
     * @return boolean  : isUsbAttached
     */
    public boolean isUsbAvailable(FragmentActivity context) {

        boolean isUsbAttached = false;
        UsbManager usbManager = context.getSystemService(UsbManager.class);
        if (usbManager != null) {
            HashMap<String, UsbDevice> devices =  usbManager.getDeviceList();
            if (!devices.isEmpty()) {

                for (Map.Entry<String, UsbDevice> entry : devices.entrySet()) {
                    UsbDevice device = entry.getValue();
                    device.getDeviceClass();
                    UsbInterface usbInterface = device.getInterface(0);
                    TraceLog.log("mass storage" + usbInterface.getInterfaceClass());
                    mLogerInstance.info(EngModeLogIds.ENG_MODE_DETAIL_USB_INTERFACE_DATA,
                            new Integer[]{usbInterface.getInterfaceClass(), usbInterface.getInterfaceSubclass(),
                                    usbInterface.getInterfaceProtocol()});
                    if (usbInterface.getInterfaceClass() == UsbConstants.USB_CLASS_MASS_STORAGE
                            && usbInterface.getInterfaceSubclass() == EngModeHmiConstants.USB_INTERFACE_SUBCLASS
                            && usbInterface.getInterfaceProtocol() == EngModeHmiConstants.USB_INTERFACE_PROTOCOL) {
                        isUsbAttached = true;
                        break;
                    }
                }
            }
        }
        return isUsbAttached;
    }
}
