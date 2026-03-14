/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_VBUS_RESET_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbVbusResetPerformerEnum.PERFORM2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbVbusResetPerformerEnum.PERFORM_RESET_WO_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbVbusResetPerformerEnum.PERFORM_VBUS_RESET_ENABLE_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbVbusResetPerformerEnum.PERFORM_WITH_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.MICRON;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.DEBUG_DMM_USBROLE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_PORT_POWER;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.DMM_USBROLE_HOST;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_HOST;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_USB_CONFIG_NONE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.delay;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.getSerialNumber;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_PORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INCORRECT_PORT_NUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.STATUS_FAILED;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import java.util.Objects;

public class UsbVbusResetPerformer implements IRequestPerformer {
    public static final String VBUS_RESET_TIMEOUT_PREFERENCE_KEY = "cms.usb.vbus_reset_timeout_ms";
    public static final String VBUS_DELAY_PREFERENCE_KEY = "usb.vbusreset.power_disabled";
    public static final int VBUS_RESET_TIMEOUT_DEFAULT_VALUE = 5000;
    public static final int VBUS_DELAY_DEFAULT_VALUE = 2000;

    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_VBUS_RESET_PERFORMER);
    private final MediaHubDescriptorProvider mMHDescriptorProvider;
    private final ICmsContext mCmsContext;
    private final IBlockingUsbAttachListener mUsbAttachListener;
    private final IUsbManager mUsbManager;
    private final IDeviceInfoManager mDeviceInformationManager;

    public UsbVbusResetPerformer(
            @NonNull ICmsContext context,
            @NonNull MediaHubDescriptorProvider mediaHubDescriptorProvider,
            @NonNull ICallbackListenerProvider callbackListenerProvider) {
        mCmsContext = Objects.requireNonNull(context);
        mMHDescriptorProvider = Objects.requireNonNull(mediaHubDescriptorProvider);
        mUsbAttachListener = callbackListenerProvider.provideAttachListener();
        mUsbManager = Objects.requireNonNull(context.getLocalService(IUsbManager.class));
        mDeviceInformationManager =
                Objects.requireNonNull(context.getLocalService(IDeviceInfoManager.class));
    }

    @NonNull
    private Result performWithDevice(int portNum, @NonNull DeviceInformation device)
            throws RemoteException {
        mLog.m(PERFORM_WITH_DEVICE, "p: " + portNum + ", device: " + device);
        Objects.requireNonNull(device);
        Result result;
        int timeout =
                mCmsContext
                        .getSharedPreferences()
                        .getInt(
                                VBUS_RESET_TIMEOUT_PREFERENCE_KEY,
                                VBUS_RESET_TIMEOUT_DEFAULT_VALUE);
        String serial = Objects.requireNonNull(device.getExtraData(USB_ID));
        mCmsContext.getLocalService(ICallbackManager.class).registerListener(mUsbAttachListener);
        mUsbAttachListener.startListening(usbDevice -> serial.equals(getSerialNumber(usbDevice)));
        mCmsContext
                .getLocalService(IConnectionManagementService.class)
                .setSwitchModeFlag(device.getId());
        performVbusResetDisableMode(portNum);
        int resetDelayMs =
                mCmsContext
                        .getSharedPreferences()
                        .getInt(VBUS_DELAY_PREFERENCE_KEY, VBUS_DELAY_DEFAULT_VALUE);
        mLog.i(PERFORM_WITH_DEVICE, "Start V-Bus reset timer, " + resetDelayMs + "ms");
        delay(resetDelayMs);
        performVbusResetEnableMode(portNum);
        if (mUsbAttachListener.waitAttach(timeout)) {
            result = new Result(SUCCEED, mUsbManager.getCachedUsbDeviceById(device.getId()));
        } else {
            result = new Result(CMS_TIMEOUT);
            clearPort(device.getId());
            mLog.w(PERFORM_WITH_DEVICE, "attach timeout");
        }
        mCmsContext
                .getLocalService(IConnectionManagementService.class)
                .unsetSwitchModeFlag(device.getId());
        mCmsContext.getLocalService(ICallbackManager.class).unregisterListener(mUsbAttachListener);
        return result;
    }

    private void clearPort(int id) {
        mDeviceInformationManager.setExtraData(id, USB_HUBPORTNUM, "" + INCORRECT_PORT_NUM);
        mDeviceInformationManager.setExtraData(id, USB_BUSNUM, "" + INCORRECT_PORT_NUM);
        mDeviceInformationManager.setExtraData(id, USB_PORTNUM, "" + INCORRECT_PORT_NUM);
    }

    private void performVbusResetDisableMode(int portNum) {
        mCmsContext.setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(portNum));
        mCmsContext.setSystemProperty(SYS_OTG_PORT_POWER, "disable");
    }

    private void performVbusResetEnableMode(int portNum) {
        mCmsContext.setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(portNum));
        mCmsContext.setSystemProperty(SYS_OTG_PORT_POWER, "enable");
        if (MICRON.equals(mMHDescriptorProvider.getMediaHubType())) {
            mLog.i(
                    PERFORM_VBUS_RESET_ENABLE_MODE,
                    "set \"debug.dmm.usbrole=dmm.usbrole.peripheral\"");
            mCmsContext.setSystemProperty(DEBUG_DMM_USBROLE, DMM_USBROLE_HOST);
        } else {
            mLog.i(PERFORM_VBUS_RESET_ENABLE_MODE, "set \"sys.usb.config=none\"");
            mCmsContext.setSystemProperty(SYS_USB_CONFIG, SYS_USB_CONFIG_NONE);
        }
        mCmsContext.setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_HOST);
    }

    @NonNull
    @Override
    public Result perform(int portNum) {
        Result result;
        DeviceInformation device = getVbusDevice(portNum);
        if (device == null) {
            result = performResetWoDevice(portNum);
        } else {
            try {
                result = performWithDevice(portNum, device);
            } catch (RemoteException e) {
                mLog.e(PERFORM2, e.toString());
                result = new Result(STATUS_FAILED);
            }
        }
        return result;
    }

    private Result performResetWoDevice(int portNum) {
        Result result;
        performVbusResetDisableMode(portNum);
        int resetDelayMs =
                mCmsContext
                        .getSharedPreferences()
                        .getInt(VBUS_DELAY_PREFERENCE_KEY, VBUS_DELAY_DEFAULT_VALUE);
        mLog.i(PERFORM_RESET_WO_DEVICE, "Start V-Bus reset timer, " + resetDelayMs + "ms");
        delay(resetDelayMs);
        performVbusResetEnableMode(portNum);
        result = new Result(SUCCEED);
        return result;
    }

    private DeviceInformation getVbusDevice(int portNum) {
        return mCmsContext.getLocalService(IDeviceInfoManager.class).getDevices().stream()
                .filter(
                        specificDevice ->
                                String.valueOf(portNum)
                                        .equals(specificDevice.getExtraData(USB_HUBPORTNUM)))
                .findFirst()
                .orElse(null);
    }
}
