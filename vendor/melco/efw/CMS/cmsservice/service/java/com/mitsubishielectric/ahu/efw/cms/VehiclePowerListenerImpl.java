/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.VEHICLE_POWER_LISTENER_IMPL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehiclePowerListenerImplEnum.INIT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehiclePowerListenerImplEnum.ON_APP_RESTART;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehiclePowerListenerImplEnum.ON_APP_RESUME;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehiclePowerListenerImplEnum.ON_APP_START;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehiclePowerListenerImplEnum.ON_APP_STOP;

import android.os.RemoteException;
import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.broadcastreceiver.ICmsBrReceiver;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.VehiclePowerListenerImplEnum;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.IUsbManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;

public final class VehiclePowerListenerImpl extends IVehiclePowerServiceListener.Stub {
    private static final LogdogCMS mLog = new LogdogCMSImpl(VEHICLE_POWER_LISTENER_IMPL);
    private final ICmsContext mContext;
    private final ConnectionManagementServiceImpl mCmsImpl;
    private final VehiclePowerServiceManager mVpsManager;
    private String CMS_CANONICAL_NAME = ConnectionManagementService.class.getCanonicalName();

    VehiclePowerListenerImpl(
            @NonNull ICmsContext context,
            @NonNull ConnectionManagementServiceImpl cmsImpl,
            @NonNull VehiclePowerServiceManager vpsManager) {
        mContext = context;
        mCmsImpl = cmsImpl;
        mVpsManager = vpsManager;
    }

    @Override
    public void onAppStart() {
        mLog.i(ON_APP_START, "onAppStart()");

        init();
        mContext.getLocalService(IBtManager.class).onAppStart();
        mContext.getLocalService(IWifiManager.class).setCountryCode();

        try {
            mVpsManager.startComplete(CMS_CANONICAL_NAME);
            mLog.i(ON_APP_START, "startComplete(" + CMS_CANONICAL_NAME + ")");
        } catch (RemoteException e) {
            mLog.w(ON_APP_START, e);
        }
    }

    @Override
    public void onAppRestart() {
        mLog.i(ON_APP_RESTART, "onAppRestart()");
        init();
        mLog.i(ON_APP_RESTART, "onAppRestart() init finish");
        try {
            mLog.i(ON_APP_RESTART, "onAppRestart() restartCompleteEfw notification start");
            mVpsManager.restartCompleteEfw(CMS_CANONICAL_NAME);
            mLog.i(ON_APP_START, "restartCompleteEfw(" + CMS_CANONICAL_NAME + ")");
        } catch (RemoteException e) {
            mLog.w(ON_APP_START, e);
        }
    }

    @Override
    public void onAppResume() {
        mLog.i(ON_APP_RESUME, "onAppResume()");
        init();
        try {
            mLog.i(ON_APP_RESTART, "onAppResume() restartCompleteEfw notification start");
            mVpsManager.resumeCompleteEfw(CMS_CANONICAL_NAME);
            mLog.i(ON_APP_START, "resumeCompleteEfw(" + CMS_CANONICAL_NAME + ")");
        } catch (RemoteException e) {
            mLog.w(ON_APP_START, e);
        }
    }

    @Override
    public void onAppStop() {
        mLog.i(ON_APP_STOP, "onAppStop()");
        mContext.setRejectStateMachineRequestState(
                ConnectionManagementService.REJECT_SM_REQUESTS_AND_CLEAR_QUEUE);

        mContext.getLocalService(IDeviceInfoManager.class).onAppStop();
        mContext.getLocalService(ICmsBrReceiver.class).onAppStop();
        mContext.getLocalService(IUsbManager.class).onAppStop();
        mContext.getLocalService(IWifiManager.class).onAppStop();
        mContext.getLocalService(IBtManager.class).onAppStop();

        try {
            mVpsManager.stopCompleteEfw(CMS_CANONICAL_NAME);
            mLog.i(ON_APP_STOP, "stopCompleteEfw()");
        } catch (RemoteException e) {
            mLog.w(ON_APP_STOP, e);
        }
    }

    // there is no another way to achieve needed functionality
    @SuppressWarnings("squid:S1181")
    private void init() {
        try {
            mCmsImpl.resetCms(false);
            mLog.i(INIT, "resetCms finish");
            mContext.getLocalService(IDeviceInfoManager.class).onAppStart();
            mLog.i(INIT, "IDeviceInfoManager onAppStart finish");
            mContext.setRejectStateMachineRequestState(
                    ConnectionManagementService.RETURN_SM_BACK_TO_NORMAL);
            mLog.i(INIT, "setRejectStateMachineRequestState finish");
            mContext.getLocalService(IUsbManager.class).onAppStart();
            mLog.i(INIT, "IUsbManager onAppStart finish");
            mContext.getLocalService(IWifiManager.class).onAppStart();
            mLog.i(INIT, "IWifiManager onAppStart finish");
            mCmsImpl.updateBtDevicesInfoList();
            mLog.i(INIT, "updateBtDevicesInfoList finish");
        } catch (Throwable t) {
            mLog.w(VehiclePowerListenerImplEnum.INIT, t);
        }
    }
}
