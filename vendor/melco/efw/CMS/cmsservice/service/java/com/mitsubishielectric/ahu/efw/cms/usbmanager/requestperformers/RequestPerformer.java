/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.REQUEST_PERFORMER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.RequestPerformerEnum.PERFORM;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.filterDeviceByPortNum;
import static com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbUtils.findDeviceBy;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse.REQUESTED_DEVICE_IS_NULL;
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
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import java.util.List;
import java.util.Objects;

public abstract class RequestPerformer implements IRequestPerformer {
    private static final LogdogCMS mLog = new LogdogCMSImpl(REQUEST_PERFORMER);
    protected final ICmsContext mCmsContext;
    private final IUsbManager mUsbManager;
    private final IDeviceInfoManager mDeviceInformationManager;
    private final ICallbackManager mCallbackManager;

    protected RequestPerformer(@NonNull ICmsContext cmsContext) {
        mCmsContext = Objects.requireNonNull(cmsContext);
        mUsbManager = Objects.requireNonNull(cmsContext.getLocalService(IUsbManager.class));
        mCallbackManager =
                Objects.requireNonNull(cmsContext.getLocalService(ICallbackManager.class));
        mDeviceInformationManager =
                Objects.requireNonNull(cmsContext.getLocalService(IDeviceInfoManager.class));
    }

    @NonNull
    @Override
    public Result perform(int portNum) {
        Result result;
        try {
            result = performInternal(portNum);
        } catch (RemoteException e) {
            result = new Result(STATUS_FAILED);
            mLog.e(PERFORM, e.getMessage());
        }
        return result;
    }

    @NonNull
    public Result performInternal(int portNum) throws RemoteException {
        Result result;
        List<DeviceInformation> devices = mDeviceInformationManager.getDevices();
        DeviceInformation switchableDevice = findDeviceBy(devices, filterDeviceByPortNum(portNum));

        if (switchableDevice == null || switchableDevice.getExtraData(USB_ID) == null) {
            result = new Result(REQUESTED_DEVICE_IS_NULL);
        } else {
            boolean modeAlreadyActivated = isModeActivated(portNum);
            if (modeAlreadyActivated) {
                result =
                        new Result(
                                SUCCEED,
                                mUsbManager.getCachedUsbDeviceById(switchableDevice.getId()));
            } else {
                mCmsContext
                        .getLocalService(IConnectionManagementService.class)
                        .setSwitchModeFlag(switchableDevice.getId());
                for (IConnectionManagementServiceListener listener : getCallbacks()) {
                    mCallbackManager.registerListener(listener);
                }
                result = performWithDevice(portNum, switchableDevice);
                for (IConnectionManagementServiceListener listener : getCallbacks()) {
                    mCallbackManager.unregisterListener(listener);
                }
                mCmsContext
                        .getLocalService(IConnectionManagementService.class)
                        .unsetSwitchModeFlag(switchableDevice.getId());
            }
        }
        return result;
    }

    @NonNull
    protected abstract Result performWithDevice(int portNum, @NonNull DeviceInformation device);

    @NonNull
    protected abstract List<IConnectionManagementServiceListener> getCallbacks();

    protected abstract boolean isModeActivated(int portNum);
}
