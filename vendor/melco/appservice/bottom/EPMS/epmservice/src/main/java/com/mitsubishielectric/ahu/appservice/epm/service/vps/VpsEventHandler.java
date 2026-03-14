/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.vps;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSEP_EVENT_APP_RESTART;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSEP_EVENT_APP_RESUME;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSEP_EVENT_APP_START;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.VPSEP_EVENT_APP_STOP;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps.IVpsTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import java.util.Objects;
import java.util.concurrent.Executor;

/** VpsEventHandler - class receives events from VPS */
public final class VpsEventHandler extends IVehiclePowerServiceListener.Stub {
    private final Executor mExecutor;
    private final IVpsTaskCreator mTaskCreator;

    public VpsEventHandler(Executor executor, IVpsTaskCreator taskCreator) {
        this.mExecutor =
                Objects.requireNonNull(
                        executor, "EPMS. VpsEventHandler: executor should be not null");
        this.mTaskCreator =
                Objects.requireNonNull(
                        taskCreator, "EPMS. VpsEventHandler: taskCreator should be not null");
    }

    @Override
    public void onAppStart() throws RemoteException {
        MLog.i(EPMS_FUNCTION_ID, VPSEP_EVENT_APP_START);
        mExecutor.execute(mTaskCreator.create(EVpsEvent.APP_START));
    }

    @Override
    public void onAppRestart() throws RemoteException {
        MLog.i(EPMS_FUNCTION_ID, VPSEP_EVENT_APP_RESTART);
        mExecutor.execute(mTaskCreator.create(EVpsEvent.APP_RESTART));
    }

    @Override
    public void onAppStop() throws RemoteException {
        MLog.i(EPMS_FUNCTION_ID, VPSEP_EVENT_APP_STOP);
        mExecutor.execute(mTaskCreator.create(EVpsEvent.APP_STOP));
    }

    @Override
    public void onAppResume() throws RemoteException {
        MLog.i(EPMS_FUNCTION_ID, VPSEP_EVENT_APP_RESUME);
        mExecutor.execute(mTaskCreator.create(EVpsEvent.APP_RESUME));
    }
}
