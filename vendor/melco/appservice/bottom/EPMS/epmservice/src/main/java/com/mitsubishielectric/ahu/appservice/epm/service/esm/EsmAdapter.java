/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.esm;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ESM_ADAPTER_SET_BINDER;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class EsmAdapter implements IEsmAdapter, IEfwServiceRestartEventReceiver {
    public static final String EPM_TEST_SERVICE_BINDER_NAME =
            "com.mitsubishielectric.ahu.efw.epm.testservice";

    private interface ISetBinderToService {
        void setBinder(IBinder binder);
    }

    private final ExtSrvManager mExtSrvMngService;
    private AudioModeManager mAudioModeManager;

    private Map<String, IBinder> mBinders = new HashMap<>();
    private Map<String, ISetBinderToService> mSetBindersAction = new HashMap<>();

    public EsmAdapter(ExtSrvManager extSrvMngService) {
        mExtSrvMngService =
                Objects.requireNonNull(
                        extSrvMngService, "EsmAdapter constructor requires a non null argument");
        initSetBindersAction();
        setBinder(
                Const.VEHICLE_POWER_SERVICE,
                mExtSrvMngService.getService(Const.VEHICLE_POWER_SERVICE));
        setBinder(
                Const.VEHICLE_CONFIG_READER_SERVICE,
                mExtSrvMngService.getService(Const.VEHICLE_CONFIG_READER_SERVICE));
        setBinder(Const.EXTNETWORK_SERVICE, mExtSrvMngService.getService(Const.EXTNETWORK_SERVICE));
        setBinder(Const.AUDIO_MODE_SERVICE, mExtSrvMngService.getService(Const.AUDIO_MODE_SERVICE));
    }

    private void setBinder(String title, IBinder binder) {
        if (title != null && binder != null) {
            mBinders.put(title, binder);
            ISetBinderToService action = mSetBindersAction.get(title);
            if (action != null) {
                action.setBinder(binder);
            }
        }
    }

    private void initSetBindersAction() {
        mSetBindersAction.put(Const.VEHICLE_POWER_SERVICE, VehiclePowerServiceManager::setBinder);
        mSetBindersAction.put(
                Const.VEHICLE_CONFIG_READER_SERVICE, VehicleConfigManager::setReaderBinder);
        mSetBindersAction.put(Const.EXTNETWORK_SERVICE, ExtNetworkManager::setBinder);
        mSetBindersAction.put(
                Const.AUDIO_MODE_SERVICE,
                binder -> {
                    AudioModeManager.setBinder(binder);
                    mAudioModeManager = AudioModeManager.getInstance();
                });
    }

    @Override
    public VehiclePowerServiceManager getVehiclePowerServiceManager() {
        return VehiclePowerServiceManager.getInstance();
    }

    @Override
    public VehicleConfigManager getVehicleConfigManager() {
        return VehicleConfigManager.getInstance();
    }

    @Override
    public ExtNetworkManager getExtNetworkManager() {
        return ExtNetworkManager.getInstance();
    }

    @Override
    public AudioModeManager getAudioModeManager() {
        return mAudioModeManager;
    }

    @Override
    public void onEfwServiceRestarted(String serviceName, IBinder binder) {
        MLog.i(
                EPMS_FUNCTION_ID,
                ESM_ADAPTER_SET_BINDER,
                serviceName + " binder " + (binder == null ? "is" : "not") + " null");
        setBinder(serviceName, binder);
    }
}
