/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.UsbObserver.SYS_CONFIGURED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_HOST_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbHostPerformerEnum.PERFORM2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbHostPerformerEnum.PERFORM_HOST_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.MICRON;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_OTG_MODE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyKey.SYS_USB_PORT_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_OTG_MODE_HOST;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.SystemPropertyValue.SYS_USB_CONFIG_NONE;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.getSerialNumber;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.CMS_TIMEOUT;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.SUCCEED;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.callbackmanager.ICallbackManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubDescriptorProvider;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.Objects;

public class UsbHostPerformer implements IRequestPerformer {
    public static final String HOST_TIMEOUT_PREFERENCE_KEY = "cms.usb.host_timeout_ms";
    public static final int HOST_TIMEOUT_DEFAULT_VALUE = 3000;
    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_HOST_PERFORMER);
    private final MediaHubDescriptorProvider mMHDescriptorProvider;
    private final ICmsContext mCmsContext;
    private final IBlockingUsbAttachListener mUsbAttachListener;
    private final IUsbManager mUsbManager;
    private final IDeviceInfoManager mDeviceInformationManager;
    private final ICallbackManager mCallbackManager;

    public UsbHostPerformer(
            @NonNull ICmsContext context,
            @NonNull MediaHubDescriptorProvider mediaHubDescriptorProvider,
            @NonNull ICallbackListenerProvider callbackListenerProvider) {
        mCmsContext = Objects.requireNonNull(context);
        mMHDescriptorProvider = Objects.requireNonNull(mediaHubDescriptorProvider);
        mUsbAttachListener = callbackListenerProvider.provideAttachListener();
        mUsbManager = Objects.requireNonNull(context.getLocalService(IUsbManager.class));
        mDeviceInformationManager =
                Objects.requireNonNull(context.getLocalService(IDeviceInfoManager.class));
        mCallbackManager = Objects.requireNonNull(context.getLocalService(ICallbackManager.class));
    }

    @NonNull
    @Override
    public Result perform(int portNum) {
        mLog.m(PERFORM2, "p: " + portNum);
        Result result;
        DeviceInformation device =
                mDeviceInformationManager.getDevices().stream()
                        .filter(
                                it ->
                                        String.valueOf(portNum)
                                                .equals(it.getExtraData(USB_HUBPORTNUM)))
                        .filter(it -> it.getConnected().contains(CONN_USB))
                        .filter(
                                it ->
                                        Boolean.TRUE
                                                .toString()
                                                .equals(it.getExtraData(SYS_CONFIGURED)))
                        .filter(it -> it.getExtraData(USB_ID) != null)
                        .findFirst()
                        .orElse(null);

        if (device == null) {
            mLog.i(PERFORM2, "device is null");
            performHostMode(portNum);
            result = new Result(SUCCEED);
        } else {
            mUsbManager.setSwitchModeFlag(device.getId());
            mCallbackManager.registerListener(mUsbAttachListener);
            int timeout =
                    mCmsContext
                            .getSharedPreferences()
                            .getInt(HOST_TIMEOUT_PREFERENCE_KEY, HOST_TIMEOUT_DEFAULT_VALUE);
            String serial = Objects.requireNonNull(device.getExtraData(USB_ID));
            mUsbAttachListener.startListening(
                    usbDevice -> serial.equals(getSerialNumber(usbDevice)));
            performHostMode(portNum);
            if (mUsbAttachListener.waitAttach(timeout)) {
                result = new Result(SUCCEED, mUsbManager.getCachedUsbDeviceById(device.getId()));
            } else {
                result = new Result(CMS_TIMEOUT);
                mLog.w(PERFORM2, "attach timeout");
            }
            mCallbackManager.unregisterListener(mUsbAttachListener);
            mUsbManager.unsetSwitchModeFlag(device.getId());
        }

        return result;
    }

    private void performHostMode(int portNum) {
        mCmsContext.setSystemProperty(SYS_USB_PORT_DEVICE, String.valueOf(portNum));
        mCmsContext.setSystemProperty(SYS_OTG_MODE, SYS_OTG_MODE_HOST);
        if (!MICRON.equals(mMHDescriptorProvider.getMediaHubType())) {
            mLog.i(PERFORM_HOST_MODE, "set \"sys.usb.config=none\"");
            mCmsContext.setSystemProperty(SYS_USB_CONFIG, SYS_USB_CONFIG_NONE);
        }
    }
}
