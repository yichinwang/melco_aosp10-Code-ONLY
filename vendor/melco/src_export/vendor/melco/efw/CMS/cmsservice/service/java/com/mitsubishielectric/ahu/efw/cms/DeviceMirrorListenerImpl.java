/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_CONNECT_FAILED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATING;
import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.getActiveCapabilityFromMirrorDevice;
import static com.mitsubishielectric.ahu.efw.cms.CmsUtils.getLinkCapabilityState;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceMirrorListenerImplEnum;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceMirrorListenerImplEnum.ON_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceMirrorListenerImplEnum.ROLE_SWITCH_FINISHED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceMirrorListenerImplEnum.STARTING_SWITCH_MODE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.DEVICE_MIRROR_LISTENER_IMPL;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.ON_STATUS_CHANGED_ERROR_CODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.ON_STATUS_CHANGED_LINK_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_USB_IPOD;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.STANDBY;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.LinkDeviceEvent;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.DeviceMirrorListener;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.DeviceInformationManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState;
import com.mitsubishielectric.ahu.efw.lib.cms.LogCMS;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;

class DeviceMirrorListenerImpl implements DeviceMirrorListener {

    private final LogCMS mLog = new LogCMS(DeviceMirrorListenerImpl.class.getSimpleName());
    private static final LogdogCMS mLogdogEvent = new LogdogCMSImpl(DEVICE_MIRROR_LISTENER_IMPL);

    private final ConnectionManagementServiceImpl mService;
    private final ICmsContext mContext;
    private BiFunction<DeviceMirrorDevice, Integer, Boolean> mDisconnector;

    DeviceMirrorListenerImpl(
            @NonNull ICmsContext context, @NonNull ConnectionManagementServiceImpl service) {
        mContext = context;
        mService = service;
    }

    private void setExtraData(int deviceID, int linkStatus, int errorCode) {
        Map<String, String> map = new HashMap<>();
        map.put(ON_STATUS_CHANGED_LINK_STATUS, String.valueOf(linkStatus));
        map.put(ON_STATUS_CHANGED_ERROR_CODE, String.valueOf(errorCode));
        mContext.getLocalService(IDeviceInfoManager.class).setRuntimeData(deviceID, map);
    }

    @Override
    public void onStatusChanged(
            @Nullable DeviceMirrorDevice linkDevice, int linkStatus, int errorCode) {
        mLog.uml1(
                "DMM->CMS:onStatusChanged(linkDevId="
                        + (linkDevice != null ? linkDevice.getDeviceId() : "NULL")
                        + ",status="
                        + linkStatus
                        + ",err="
                        + errorCode
                        + ")");
        mLogdogEvent.m(ON_STATUS_CHANGED, linkDevice, linkStatus, errorCode);

        if (linkDevice == null) {
            return;
        }

        if (mDisconnector != null) {
            boolean res = mDisconnector.apply(linkDevice, linkStatus);
            if (res) {
                mDisconnector = null;
            }
        }

        if (linkStatus == LINK_STATUS_CONNECT_FAILED.ordinal()
                || linkStatus == LINK_STATUS_DEACTIVATING.ordinal()) {
            mLogdogEvent.i(
                    ON_STATUS_CHANGED,
                    "#onStatusChanged: storing of link status: "
                            + linkStatus
                            + " error code: "
                            + errorCode
                            + " to extra data");
            setExtraData(linkDevice.getDeviceId(), linkStatus, errorCode);
        }

        String cap = getActiveCapabilityFromMirrorDevice(linkDevice);
        if (cap == null) {
            mLog.d(
                    "#onStatusChanged: active capability cannot be found by "
                            + " mode: "
                            + linkDevice.getCurrentMode()
                            + ", linkType: "
                            + linkDevice.getLinkType());
            return;
        }

        int capabilityState = getLinkCapabilityState(linkStatus);
        if (capabilityState == DeviceCapabilityState.INVALID_LINKSTATUS) {
            mLog.d(
                    "#onStatusChanged: capability state cannot be found by "
                            + "link status: "
                            + linkStatus);
            return;
        }

        if (capabilityState == DeviceCapabilityState.DISACTIVE) {
            int deviceId = linkDevice.getDeviceId();
            mContext.getMelcoService(FirewallWrapper.class)
                    .firewallAct(deviceId, Collections.singletonList(cap), false);

            IDeviceInfoManager devInfoManager = mContext.getLocalService(IDeviceInfoManager.class);
            DeviceInformation info = devInfoManager.getDeviceInformation(deviceId);
            if (info != null && info.getCapabilityState(cap) != STANDBY) {
                termProjection(cap, capabilityState, deviceId);
            }
        }

        mService.setCapabilityState(linkDevice.getDeviceId(), cap, capabilityState);
    }

    private void termProjection(@NonNull String cap, int capabilityState, int deviceId) {
        DeviceInformation deviceInfo = mService.getDeviceInformation(deviceId);
        if (deviceInfo != null) {
            int state = deviceInfo.getCapabilityState(cap);
            String stopping = deviceInfo.getExtraData(PROJECTION_STOP);

            boolean skipTerm =
                    (stopping != null
                                    && deviceInfo.getCapabilities().contains(stopping)
                                    && deviceInfo.getDisposingCapabilities().contains(cap))
                            || (state == capabilityState);

            if (skipTerm) {
                mLogdogEvent.i(ON_STATUS_CHANGED, "skip term");
            } else {
                TransitionEvent terminationEvent = getTermEventByCap(cap);
                LocalCmsCallback cb =
                        status -> mLogdogEvent.i(ON_STATUS_CHANGED, "term result=" + status);

                mService.requestAction(deviceId, terminationEvent, cb);
            }
        }
    }

    @NonNull
    public static TransitionEvent getTermEventByCap(@NonNull String cap) {
        TransitionEvent result;
        switch (cap) {
            case CAP_USB_IPOD:
                result = TransitionEvent.EV_TERM_IPOD;
                break;
            case CAP_CARPLAY:
                result = TransitionEvent.EV_TERM_CARPLAY;
                break;
            case CAP_WIFI_CARPLAY:
                result = TransitionEvent.EV_TERM_WIFI_CARPLAY;
                break;
            case CAP_ANDROIDAUTO:
                result = TransitionEvent.EV_TERM_ANDROID_AUTO;
                break;
            case CAP_WIFI_ANDROIDAUTO:
                result = TransitionEvent.EV_TERM_WIFI_ANDROID_AUTO;
                break;
            case CAP_CARLIFE:
                result = TransitionEvent.EV_TERM_CARLIFE;
                break;
            default:
                throw new IllegalArgumentException("Incorrect capability");
        }
        // If cap is wrong then throw unchecked exception
        return result;
    }

    @Override
    public void onVideoFocusStatusChanged(int requestType) {
        mLog.uml1("DMM->CMS:onVideoFocusStatusChanged(" + requestType + ")");
        mLogdogEvent.m(DeviceMirrorListenerImplEnum.ON_VIDEO_FOCUS_STATUS_CHANGED, requestType);
    }

    public void onLinkDeviceEvent(
            @Nullable DeviceMirrorDevice linkDevice,
            @Nullable LinkDeviceEvent linkDeviceEvent,
            @Nullable Object data) {
        mLog.uml1("DMM->CMS:onLinkDeviceEvent(linkDeviceEvent = " + linkDeviceEvent + ")");
        mLogdogEvent.m(
                DeviceMirrorListenerImplEnum.ON_LINK_DEVICE_EVENT,
                linkDevice,
                linkDeviceEvent,
                data);
    }

    public void onRequestVideoFocus(int requestType) {
        mLog.uml1("DMM->CMS:onRequestVideoFocus(requestType = " + requestType + ")");
        mLogdogEvent.m(DeviceMirrorListenerImplEnum.ON_REQUEST_VIDEO_FOCUS, requestType);
    }

    @Override
    public void notifyCarLifeProgressChange(int progress) {
        mLog.uml1("DMM->CMS:notifyCarLifeProgressChange(progress = " + progress + ")");
    }

    public void notifySupportedMirrorMode(@Nullable DeviceMirrorDevice device, int supportedModes) {
        mLog.uml1("DMM->CMS:notifySupportedMirrorMode(" + supportedModes + ")");
        int methodNum = DeviceMirrorListenerImplEnum.NOTIFY_SUPPORTED_MIRROR_MODE.ordinal();
        mLogdogEvent.m(
                DeviceMirrorListenerImplEnum.NOTIFY_SUPPORTED_MIRROR_MODE, device, supportedModes);

        if (device == null) {
            mLog.d("notifySupportedMirrorMode(device=null)");
            mLogdogEvent.i(methodNum, "notifySupportedMirrorMode(device=null)");
            return;
        }

        DeviceInformation cmsDevInf = mService.getDeviceInformation(device.getDeviceId());
        if (cmsDevInf == null) {
            mLog.d("notifySupportedMirrorMode: Device not found!");
            mLogdogEvent.i(methodNum, "notifySupportedMirrorMode: Device not found!");
            return;
        }

        DeviceInformationManager informationManager =
                (DeviceInformationManager) mContext.getLocalService(IDeviceInfoManager.class);

        Arrays.stream(TransitionEvent.findEventsByDmmMode(supportedModes))
                .forEach(
                        e ->
                                informationManager.setCapability(
                                        cmsDevInf.getId(), e.getCapability()));
    }

    /**
     * DMM notifies about switching mode.
     *
     * @param mode is a usb bus mode.
     */
    @Override
    public void startingSwitchMode(@NonNull DeviceMirrorDevice device, int mode) {
        mLogdogEvent.m(STARTING_SWITCH_MODE, device, mode);
        // CMS should not do anything
        // CACAQ-5730
    }

    @Override
    public void roleSwitchFinished(@NonNull DeviceMirrorDevice device, boolean result) {
        mLogdogEvent.m(ROLE_SWITCH_FINISHED, device, result);
        // CMS should not do anything
        // CACAQ-5730
    }

    /**
     * Callback method is called for reset usb bus for Android devices for Android Auto. Usb bus
     * always switching from HOST to HOST (CACDF-11846)
     */
    @Override
    public void startingResetUsbBus(@NonNull DeviceMirrorDevice device) {
        mLog.uml1("DMM->CMS:startingResetUsbBus(device=" + device.getDeviceId() + ")");
        mLogdogEvent.m(DeviceMirrorListenerImplEnum.STARTING_RESET_USB_BUS, device);
        // CMS should not do anything
        // CACAQ-5730
    }

    @Override
    public void resetUsbFinished(@NonNull DeviceMirrorDevice device) {
        mLogdogEvent.m(DeviceMirrorListenerImplEnum.RESET_USB_FINISHED, device);
        // CMS should not do anything
        // CACAQ-5730
    }

    @Override
    public void onDeviceNameUpdated(@NonNull DeviceMirrorDevice device) {
        mLog.uml1("DMM->CMS:onDeviceNameUpdated(device=" + device + ")");
        mLogdogEvent.m(DeviceMirrorListenerImplEnum.ON_DEVICE_NAME_UPDATED, device);

        DeviceInformation deviceInformation = mService.getDeviceInformation(device.getDeviceId());
        if (deviceInformation != null) {
            deviceInformation.setName(device.getBluetoothDevice().getName());
            CallbackManager callbackManager = mService.getCallbackManager();
            callbackManager.notifyOobPairComplete(
                    device.getBluetoothDevice(), device.getCurrentMode());
            callbackManager.changedDeviceStatus(
                    device.getDeviceId(),
                    Constants.ChangedStatusReason.NOTIFY_CHANGED_NAME,
                    deviceInformation);
        }
    }

    public void setDeviceDisconnector(
            BiFunction<DeviceMirrorDevice, Integer, Boolean> disconnector) {
        mDisconnector = disconnector;
    }
}
