/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ARH_END_POINT_STREAM_CHANGE_ACTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ARH_END_POINT_STREAM_CHANGE_ACTION_SUCCESS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ARH_NOTIFY_START_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.ARH_NOTIFY_STOP_RESULT;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.AmmTaskCreator;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager.OnEndPointStreamChangeListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.concurrent.Executor;

/** AmmRequestHandler class to control the start and stop of the stream */
public final class AmmRequestHandler implements OnEndPointStreamChangeListener {
    private final IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProvider;
    private final IStartStopStreamResultNotifier mStartStopStreamResultNotifier;
    private final Executor mExecutor;
    private final AmmTaskCreator mTaskCreator;

    public AmmRequestHandler(
            IAvbInterfaceLinkStatusProvider avbInterfaceLinkStatusProvider,
            IStartStopStreamResultNotifier startStopStreamResultNotifier,
            Executor executor,
            AmmTaskCreator taskCreator) {
        mAvbInterfaceLinkStatusProvider =
                Objects.requireNonNull(
                        avbInterfaceLinkStatusProvider,
                        "AmmRequestHandler constructor requires a non null "
                                + "avbInterfaceLinkStatusProvider argument");
        mStartStopStreamResultNotifier =
                Objects.requireNonNull(
                        startStopStreamResultNotifier,
                        "AmmRequestHandler constructor requires a non null "
                                + "startStopStreamResultNotifier argument");
        mExecutor =
                Objects.requireNonNull(
                        executor,
                        "AmmRequestHandler constructor requires a non null" + " executor argument");
        mTaskCreator =
                Objects.requireNonNull(
                        taskCreator,
                        "AmmRequestHandler constructor requires a non null "
                                + "taskCreator argument");
    }

    @Override
    public void onEndPointStreamChangeAction(int action) {
        MLog.i(EPMS_FUNCTION_ID, ARH_END_POINT_STREAM_CHANGE_ACTION, action);
        final EAmmRequest eAmmRequest = EAmmRequest.fromInt(action);

        if (mAvbInterfaceLinkStatusProvider.isEavbInterfaceConnected()) {

            mExecutor.execute(mTaskCreator.create(eAmmRequest));

        } else {
            if (eAmmRequest == EAmmRequest.START_STREAM) {
                MLog.i(EPMS_FUNCTION_ID, ARH_NOTIFY_START_RESULT);
                mStartStopStreamResultNotifier.notifyStartResult(
                        EStartStopStreamResult.USB_DISCONNECTED);
            } else {
                MLog.i(EPMS_FUNCTION_ID, ARH_NOTIFY_STOP_RESULT);
                mStartStopStreamResultNotifier.notifyStopResult(
                        EStartStopStreamResult.USB_DISCONNECTED);
            }
        }
        MLog.i(EPMS_FUNCTION_ID, ARH_END_POINT_STREAM_CHANGE_ACTION_SUCCESS, action);
    }
}
