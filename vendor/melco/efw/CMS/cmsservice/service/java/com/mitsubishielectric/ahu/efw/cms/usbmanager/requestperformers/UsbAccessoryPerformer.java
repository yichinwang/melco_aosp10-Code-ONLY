/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_ACCESSORY_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbAccessoryPerformerEnum.IS_MODE_ACTIVATED2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbAccessoryPerformerEnum.PERFORM_WITH_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbAccessoryPerformerEnum.START_AOAP_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.filterDeviceByPortNum;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.findDeviceBy;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.getSerialNumber;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.STATUS_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** class performs USB Accessory switching */
public class UsbAccessoryPerformer extends RequestPerformer {
    public static final String AOA_TIMEOUT_PREFERENCE_KEY = "cms.usb.aoaswitch_timeout_ms";
    public static final int AOA_TIMEOUT_DEFAULT_VALUE = 3000;

    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_ACCESSORY_PERFORMER);
    private final ICmsContext mCmsContext;
    private final IBlockingUsbAttachListener mUsbAttachListener;
    private final ICmsdClient mCmsdClient;
    private final IDeviceInfoManager mDeviceInformationManager;
    private final IUsbManager mUsbManager;

    public UsbAccessoryPerformer(
            @NonNull ICmsContext context,
            @NonNull ICallbackListenerProvider callbackListenerProvider) {
        super(context);
        mCmsContext = Objects.requireNonNull(context);
        mUsbAttachListener = callbackListenerProvider.provideAttachListener();
        mCmsdClient = Objects.requireNonNull(mCmsContext.getLocalService(ICmsdClient.class));
        mDeviceInformationManager =
                Objects.requireNonNull(context.getLocalService(IDeviceInfoManager.class));
        mUsbManager = Objects.requireNonNull(context.getLocalService(IUsbManager.class));
    }

    @Override
    protected boolean isModeActivated(int portNum) {
        mLog.m(IS_MODE_ACTIVATED2, portNum);
        boolean result = false;
        List<DeviceInformation> devices = mDeviceInformationManager.getDevices();
        DeviceInformation switchableDevice = findDeviceBy(devices, filterDeviceByPortNum(portNum));
        if (switchableDevice != null && switchableDevice.getExtraData(USB_ID) != null) {
            String serial = Objects.requireNonNull(switchableDevice.getExtraData(USB_ID));
            result = isDeviceInAoapMode(serial);
        }
        mLog.i(IS_MODE_ACTIVATED2, result);
        return result;
    }

    @NonNull
    @Override
    protected Result performWithDevice(int portNum, @NonNull DeviceInformation device) {
        mLog.m(PERFORM_WITH_DEVICE, "p: " + portNum + ", device: " + device);
        Objects.requireNonNull(device);
        Result result = new Result(STATUS_FAILED);
        int timeout =
                mCmsContext
                        .getSharedPreferences()
                        .getInt(AOA_TIMEOUT_PREFERENCE_KEY, AOA_TIMEOUT_DEFAULT_VALUE);
        String serial = Objects.requireNonNull(device.getExtraData(USB_ID));
        mUsbAttachListener.startListening(usbDevice -> serial.equals(getSerialNumber(usbDevice)));
        boolean aoapSucceed = startAoapMode(serial);
        if (aoapSucceed) {
            if (mUsbAttachListener.waitAttach(timeout)) {
                if (isDeviceInAoapMode(serial)) {
                    result =
                            new Result(SUCCEED, mUsbManager.getCachedUsbDeviceById(device.getId()));
                }
            } else {
                result = new Result(CMS_TIMEOUT);
                mLog.w(PERFORM_WITH_DEVICE, "attach timeout");
            }
        } else {
            mLog.w(PERFORM_WITH_DEVICE, "startAoapMode failed");
        }
        return result;
    }

    @NonNull
    @Override
    protected List<IConnectionManagementServiceListener> getCallbacks() {
        return Collections.singletonList(mUsbAttachListener);
    }

    private boolean startAoapMode(@NonNull String serial) {
        boolean result;
        result = mCmsdClient.requestAoapMode(serial);
        mLog.i(START_AOAP_MODE, result);
        return result;
    }

    private boolean isDeviceInAoapMode(@NonNull String serial) {
        boolean result = false;
        UsbManager usbManager = mCmsContext.getAndroidService(UsbManager.class);
        UsbDevice usbDevice = UsbUtils.getUsbDevice(serial, usbManager);
        if (usbDevice != null) {
            result = UsbUtils.isDeviceInAoapMode(usbDevice);
        }
        return result;
    }
}
