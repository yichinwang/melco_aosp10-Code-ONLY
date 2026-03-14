/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.USB_SWITCH_QUEUE_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbSwitchQueuePerformerEnum.FIND_DEVICE_BY_PORT_NUM;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbSwitchQueuePerformerEnum.FINISH_REQUEST1;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbSwitchQueuePerformerEnum.FINISH_REQUEST2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.UsbSwitchQueuePerformerEnum.PROCESS_REQUEST;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.APP_ERR_BAD_REQUEST;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.CmsUtils;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.ICallbackListenerProvider;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.IRequestPerformer;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers.Result;
import com.mitsubishielectric.ahu.efw.cms.utils.IRequestQueueItem;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeRequest;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;
import java.util.Objects;

/** The class provides switching USB devices to AOAP, peripheral mode and V-BUS reset. */
public class UsbSwitchQueuePerformer implements IRequestQueueItem {

    private static final LogdogCMS mLog = new LogdogCMSImpl(USB_SWITCH_QUEUE_PERFORMER);
    private final ICmsContext mCmsContext;
    private final IUsbModeCallback mCallback;
    private final UsbModeRequest mRequest;
    private IConnectionManagementServiceCallback mInternalCallback;
    private final PerformerProvider mPerformerProvider;

    public UsbSwitchQueuePerformer(
            @NonNull UsbModeRequest request,
            @Nullable IUsbModeCallback callback,
            @NonNull ICmsContext cmsContext,
            @NonNull MediaHubDescriptorProvider mediaHubDescriptorProvider,
            @NonNull ICallbackListenerProvider callbackListenerProvider) {
        mRequest = Objects.requireNonNull(request);
        mCallback = callback;
        mCmsContext = Objects.requireNonNull(cmsContext);
        mPerformerProvider =
                new PerformerProvider(
                        mCmsContext,
                        Objects.requireNonNull(mediaHubDescriptorProvider),
                        Objects.requireNonNull(callbackListenerProvider));
    }

    @Override
    public void processRequest(@NonNull IConnectionManagementServiceCallback callback) {
        mLog.m(PROCESS_REQUEST, CmsUtils.toHashStr(callback));
        mInternalCallback = callback;

        int reqUsbMode = mRequest.getMode();
        final DeviceInformation device = findDeviceByPortNum();
        mLog.i(PROCESS_REQUEST, "reqUsbMode: " + reqUsbMode);

        if (mRequest.getPortNum() >= 0) {
            IRequestPerformer performer = mPerformerProvider.provide(mRequest);
            if (performer != null) {
                Result result = performer.perform(mRequest.getPortNum());
                int deviceId = device != null ? device.getId() : -1;
                finishRequest(result, deviceId);
            } else {
                mLog.w(PROCESS_REQUEST, "Unknown mode");
                finishRequest(APP_ERR_BAD_REQUEST);
            }
        } else {
            mLog.w(PROCESS_REQUEST, "Invalid port number");
            finishRequest(APP_ERR_BAD_REQUEST);
        }
    }

    @Nullable
    private DeviceInformation findDeviceByPortNum() {
        mLog.m(FIND_DEVICE_BY_PORT_NUM);
        IDeviceInfoManager deviceInfoManager =
                mCmsContext.getLocalService(IDeviceInfoManager.class);
        DeviceInformation result =
                deviceInfoManager.getDevices().stream()
                        .filter(
                                d ->
                                        String.valueOf(mRequest.getPortNum())
                                                .equals(d.getExtraData(USB_HUBPORTNUM)))
                        .filter(d -> d.getConnected().contains(CONN_USB))
                        .findFirst()
                        .orElse(null);
        mLog.i(FIND_DEVICE_BY_PORT_NUM, result);
        return result;
    }

    private void finishRequest(int result) {
        mLog.m(FINISH_REQUEST1, result);
        // Notifies about processing error. Device information is redundant.
        CmsUtils.safeOnFinish(mCallback, new UsbModeResponse(result));
        CmsUtils.safeOnFinish(mInternalCallback, result);
    }

    private void finishRequest(Result result, int deviceId) {
        mLog.m(FINISH_REQUEST2, result);
        CmsUtils.safeOnFinish(
                mCallback,
                new UsbModeResponse(
                        result.getStatus(), deviceId, result.getDevice(), result.getUsbPath()));
        CmsUtils.safeOnFinish(mInternalCallback, result.getStatus());
    }
}
