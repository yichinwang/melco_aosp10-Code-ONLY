/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.vehiclepowermanager;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.FAILED_TO_SUBSCRIBE_DDC_TO_VPM;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.ddcontrol.DdControlService;
import com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask.EVpsEvent;
import com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask.IVpsTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.Objects;
import java.util.concurrent.ExecutorService;

public final class VehiclePowerManagerListener extends IVehiclePowerServiceListener.Stub {
    private VehiclePowerServiceManager mVehiclePowerManager;
    private final ExecutorService mExecutorService;
    private final IVpsTaskCreator mVpsTaskCreator;

    public VehiclePowerManagerListener(
            VehiclePowerServiceManager vehiclePowerServiceManager,
            ExecutorService executorService,
            IVpsTaskCreator taskCreator) {
        mVehiclePowerManager =
                Objects.requireNonNull(
                        vehiclePowerServiceManager,
                        "DDC.VehiclePowerManagerListener: VehiclePowerServiceManager should be not null");
        mExecutorService =
                Objects.requireNonNull(
                        executorService,
                        "DDC.VehiclePowerManagerListener: executorService should be not null");
        mVpsTaskCreator =
                Objects.requireNonNull(
                        taskCreator,
                        "DDC.VehiclePowerManagerListener: VpsTaskCreator should be not null");
        subscribeToVpm();
    }

    @Override
    public void onAppStart() throws RemoteException {
        mExecutorService.submit(mVpsTaskCreator.create(EVpsEvent.APP_START));
    }

    @Override
    public void onAppRestart() throws RemoteException {
        mExecutorService.submit(mVpsTaskCreator.create(EVpsEvent.APP_RESTART));
    }

    @Override
    public void onAppStop() throws RemoteException {
        mExecutorService.submit(mVpsTaskCreator.create(EVpsEvent.APP_STOP));
    }

    @Override
    public void onAppResume() throws RemoteException {
        mExecutorService.submit(mVpsTaskCreator.create(EVpsEvent.APP_RESUME));
    }

    // this is a separated method to avoid warning regarding using "this" in the ctor
    private void subscribeToVpm() {
        try {
            mVehiclePowerManager.subscribeFWService(
                    this, DdControlService.class.getCanonicalName());
        } catch (RemoteException e) {
            MLog.w(DDC_SRV_FUNCTION_ID, FAILED_TO_SUBSCRIBE_DDC_TO_VPM);
        }
    }
}
