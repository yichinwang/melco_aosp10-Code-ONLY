/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMD_CALLBACK_CHECK_STARTUP_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPMD_CALLBACK_ILLEGAL_STARTUP_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.EpmdEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.concurrent.Executor;

/** EPM daemon callback handler */
public final class EpmdCallback extends IEpmdCallback.Stub {
    private final Executor mExecutor;
    private final EpmdEventTaskCreator mEpmdEventTaskCreator;

    public EpmdCallback(Executor executor, EpmdEventTaskCreator epmdEventTaskCreator) {
        mExecutor = executor;
        mEpmdEventTaskCreator = epmdEventTaskCreator;
    }

    @Override
    public void onCheckStartupResult(byte b, boolean isGetStatusSupported) throws RemoteException {
        MLog.i(EPMS_FUNCTION_ID, EPMD_CALLBACK_CHECK_STARTUP_RESULT, (int) b);

        try {
            final EStartupResult result = EStartupResult.fromInt(b);
            mExecutor.execute(
                    mEpmdEventTaskCreator.createCheckStartupResultTask(
                            result, isGetStatusSupported));
        } catch (IllegalArgumentException e) {
            logException(EPMD_CALLBACK_ILLEGAL_STARTUP_RESULT, e);
        }
    }

    @Override
    public void onStartAudioStreamResult(byte result) throws RemoteException {
        mExecutor.execute(
                mEpmdEventTaskCreator.createStartAudioStreamResultTask(
                        EStartStopStreamResult.fromInt(result)));
    }

    @Override
    public void onStopAudioStreamResult(byte result) throws RemoteException {
        mExecutor.execute(
                mEpmdEventTaskCreator.createStopAudioStreamResultTask(
                        EStartStopStreamResult.fromInt(result)));
    }

    @Override
    public void onUpdateResult(byte b) throws RemoteException {
        final EUpdateStatus updateStatus = EUpdateStatus.values()[b];
        mExecutor.execute(mEpmdEventTaskCreator.createUpdateResultTask(updateStatus));
    }

    @Override
    public void onVersionRequestResult(FwVersion fwVersion) throws RemoteException {
        mExecutor.execute(mEpmdEventTaskCreator.createVersionRequestResultTask(fwVersion));
    }

    @Override
    public void onLinkStatusChanged(boolean b) throws RemoteException {
        mExecutor.execute(mEpmdEventTaskCreator.createLinkStatusNotificationTask(b));
    }

    @Override
    public void onHwResetRequested() throws RemoteException {
        mExecutor.execute(mEpmdEventTaskCreator.createHwResetRequestedTask());
    }
}
