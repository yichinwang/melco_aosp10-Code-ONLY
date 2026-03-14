/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_ESMA_ON_FW_RESTARTED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_ESMA_ON_FW_RESTARTED_UNKNOWN_SERVICE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_ESMA_REGISTER_SELF;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CPU_COM_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.DRIVER_DISTRACTION_CONTROL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_CONFIG_READER_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE;

import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.IFwServiceRestartEventReceiver;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;

public class ExtendedServiceManagerAdapter
        implements IExtendedServiceManagerAdapter, IFwServiceRestartEventReceiver {

    private ExtSrvManager mExtSrvManager;

    private final CpuComManager mCpuComManager;
    private final VehicleConfigManager mVehicleConfigManager;
    private final VehiclePowerServiceManager mVehiclePowerServiceManager;

    public ExtendedServiceManagerAdapter(ExtSrvManager extSrvManager) {
        mExtSrvManager =
                Objects.requireNonNull(
                        extSrvManager,
                        "DDC.ExtendedServiceManagerAdapter: ExtSrvManager should be not null");

        CpuComManager.setBinder(mExtSrvManager.getService(CPU_COM_SERVICE));
        mCpuComManager = CpuComManager.getInstance();

        VehicleConfigManager.setReaderBinder(
                mExtSrvManager.getService(VEHICLE_CONFIG_READER_SERVICE));
        mVehicleConfigManager = VehicleConfigManager.getInstance();

        VehiclePowerServiceManager.setBinder(mExtSrvManager.getService(VEHICLE_POWER_SERVICE));
        mVehiclePowerServiceManager = VehiclePowerServiceManager.getInstance();
    }

    @Override
    public CpuComManager getCpuComManager() {
        return mCpuComManager;
    }

    @Override
    public VehicleConfigManager getVehicleConfigManager() {
        return mVehicleConfigManager;
    }

    @Override
    public VehiclePowerServiceManager getVehiclePowerServiceManager() {
        return mVehiclePowerServiceManager;
    }

    /** Add self IBinder to ExtendedServiceManager */
    public void registerDdcBinderInEsm(IBinder self) {
        MLog.i(DDC_SRV_FUNCTION_ID, DDC_ESMA_REGISTER_SELF);
        mExtSrvManager.addService(
                DRIVER_DISTRACTION_CONTROL_SERVICE,
                Objects.requireNonNull(
                        self,
                        "DDC.ExtendedServiceManagerAdapter: IBinder to self should be not null"));
    }

    @Override
    public void onFwServiceRestarted(String serviceName, IBinder binder) {
        MLog.i(
                DDC_SRV_FUNCTION_ID,
                DDC_ESMA_ON_FW_RESTARTED,
                String.format("service name: '%s'; binder: '%s'", serviceName, binder));

        switch (serviceName) {
            case CPU_COM_SERVICE:
                CpuComManager.setBinder(binder);
                break;

            case VEHICLE_CONFIG_READER_SERVICE:
                VehicleConfigManager.setReaderBinder(binder);
                break;

            default:
                MLog.w(DDC_SRV_FUNCTION_ID, DDC_ESMA_ON_FW_RESTARTED_UNKNOWN_SERVICE, serviceName);
        }
    }
}
