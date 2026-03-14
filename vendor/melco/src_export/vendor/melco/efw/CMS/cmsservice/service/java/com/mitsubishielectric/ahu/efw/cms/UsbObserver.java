/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_OBSERVER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbObserverEnum.ON_UEVENT2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbObserverEnum.SEND_DETACH2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbObserverEnum.SET_DEVICE_ATTACHED_ON_ROLE_SWITCH;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.MediaHubType.APTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.*;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INCORRECT_PORT_NUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.INVALID_DEVICE_ID;

import android.support.annotation.NonNull;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbObserverEnum;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.io.File;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.stream.Stream;

public final class UsbObserver {

    private static final LogdogCMS mLogdog = new LogdogCMSImpl(USB_OBSERVER.ordinal());
    public static final String USB_STATE_MATCH = "/" + "devices/virtual/android_usb/android0";
    public static final String SYS_CLASS_NET = "/" + "sys/class/net";
    private static final boolean ROLE_SWITCH_INACTIVE = false;
    public static final String SYS_CONFIGURED = "sys::configured";

    private final ICmsContext mContext;

    private final DeviceInformationManager mDeviceInformationManager;
    private final CallbackManager mCallbackManager;

    private final ConnectionManagementServiceImpl mCmsImpl;

    /** Used perform actions without blocking parent thread */
    private final ExecutorService mExecutor;

    public UsbObserver(
            @NonNull ICmsContext context,
            @NonNull ConnectionManagementServiceImpl cmsImpl,
            @NonNull DeviceInformationManager deviceInformationManager,
            @NonNull CallbackManager callbackManager) {
        mContext = context;
        mCmsImpl = cmsImpl;
        mDeviceInformationManager = deviceInformationManager;
        mCallbackManager = callbackManager;
        mExecutor =
                mContext.getSingleThreadExecutorByName(
                        ConnectionManagementService.CMS_RECEIVER_EXECUTOR);
    }

    public void onUEvent(@NonNull Map<String, String> event) {
        String state = event.get("USB_STATE");
        String toLog =
                "st="
                        + state
                        + ", a="
                        + event.get("ACTION")
                        + ", ss="
                        + event.get("SUBSYSTEM")
                        + ", dp="
                        + event.get("DEVPATH");
        mLogdog.i(ON_UEVENT2, toLog);

        String devicePath =
                mContext.getSharedPreferences().getString(USB_STATE_MATCH, USB_STATE_MATCH);

        if ("SUSPENDED".equals(state)
                && "change".equals(event.get("ACTION"))
                && TextUtils.equals(devicePath, event.get("DEVPATH"))
                && "android_usb".equals(event.get("SUBSYSTEM"))) {
            sendDetach();
        } else if ("CONFIGURED".equals(state)
                && "change".equals(event.get("ACTION"))
                && TextUtils.equals(devicePath, event.get("DEVPATH"))
                && "android_usb".equals(event.get("SUBSYSTEM"))) {
            mExecutor.execute(this::setDeviceAttachedOnRoleSwitch);
        } else {
            mLogdog.i(ON_UEVENT2, "Unsupported state: " + state);
        }
    }

    public void sendDetach() {
        mLogdog.m(SEND_DETACH2);

        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
        UsbDescriptor usbDescriptor = usbManager.getLastFrontPortDevice();

        usbManager.setConfigured(INVALID_DEVICE_ID);

        if (usbDescriptor != null) {
            int id = usbDescriptor.getDeviceId();

            boolean configured = false;

            DeviceInformation di = mDeviceInformationManager.getDeviceInformation(id);
            synchronized (this) {
                if (di != null) {
                    configured = di.getFlag(SYS_CONFIGURED);
                    di.setExtraData(SYS_CONFIGURED, null);
                }
            }

            mContext.getLocalService(IUsbManager.class).stopDisconnectPolling();

            if (configured) {
                // if device was not configured then it shall not be suspended
                mCallbackManager.onUsbDeviceDetach(
                        id,
                        usbDescriptor.getUsbDevice(),
                        usbManager.isRoleSwitch(id),
                        usbDescriptor.getHubPort());

                mCmsImpl.requestAction(id, TransitionEvent.EV_DISCONNECT_USB, null);
                mDeviceInformationManager.setConnected(id, ConnectionMethodKey.CONN_USB, false);

                if (!usbManager.isRoleSwitch(id)) {
                    mDeviceInformationManager.setExtraData(
                            id, USB_HUBPORTNUM, "" + INCORRECT_PORT_NUM);
                    mDeviceInformationManager.setExtraData(id, USB_BUSNUM, "" + INCORRECT_PORT_NUM);
                    mDeviceInformationManager.setExtraData(
                            id, USB_PORTNUM, "" + INCORRECT_PORT_NUM);
                }
            }
        }
    }

    private void setDeviceAttachedOnRoleSwitch() {
        mLogdog.m(SET_DEVICE_ATTACHED_ON_ROLE_SWITCH);

        IUsbManager usbManager = mContext.getLocalService(IUsbManager.class);
        UsbDescriptor usbDescriptor = usbManager.getLastFrontPortDevice();

        usbManager.setConfigured(INVALID_DEVICE_ID);
        if (usbDescriptor != null) {
            int deviceId = usbDescriptor.getDeviceId();

            DeviceInformation di = mDeviceInformationManager.getDeviceInformation(deviceId);
            synchronized (this) {
                if (di != null) {
                    mLogdog.i(SET_DEVICE_ATTACHED_ON_ROLE_SWITCH, "set configured: " + di);
                    di.setExtraData(SYS_CONFIGURED, Boolean.TRUE.toString());
                    usbManager.startDisconnectPolling();
                }
            }

            boolean roleSwitchMode = usbManager.isRoleSwitch(deviceId);
            if (roleSwitchMode) {

                usbManager.setConfigured(deviceId);
                usbManager.unsetSwitchModeFlag(deviceId);

                String usbIface;
                if (APTIVE.equals(usbManager.getMediaHubType())) {
                    usbIface = fetchUsbIface();
                } else {
                    usbIface = usbManager.getNcmInterface();
                }
                mContext.getLocalService(IDeviceInfoManager.class)
                        .setExtraData(deviceId, Constants.DeviceInfoKey.USB_NCM_IFNAME, usbIface);

                mCallbackManager.onUsbDeviceAttach(
                        deviceId,
                        usbDescriptor.getUsbDevice(),
                        !ROLE_SWITCH_INACTIVE,
                        usbDescriptor.getHubPort());
            }
        }
    }

    @NonNull
    private String fetchUsbIface() {
        String ifName =
                Stream.of(new File(SYS_CLASS_NET))
                        .filter(File::exists)
                        .flatMap(f -> CmsUtils.getFiles(f).stream())
                        .filter(f -> f.getName().matches("usb\\d+$"))
                        .filter(f -> getCanonicalPathForDevice(f).endsWith("gadget"))
                        .findAny()
                        .map(File::getName)
                        .orElseGet(UsbObserver::getDefaultUsbIface);
        return "0:" + ifName;
    }

    @NonNull
    private static String getCanonicalPathForDevice(File file) {
        return Stream.of(file)
                .flatMap(f -> CmsUtils.getFiles(f).stream())
                .filter(f -> "device".equals(f.getName()))
                .findAny()
                .map(CmsUtils::getCanonicalPath)
                .orElse("");
    }

    @NonNull
    private static String getDefaultUsbIface() {
        mLogdog.m(UsbObserverEnum.GET_DEFAULT_USB_IFACE);
        return "usb0";
    }
}
