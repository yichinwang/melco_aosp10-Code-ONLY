/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateStatusNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import java.util.Objects;

/** {@link SwUpdate} state handles events which happen during SW update process. */
public final class SwUpdate extends AbstractEpmsState {
    private final IUpdateStatusNotifier mUpdateStatusNotifier;
    private final IEpmDaemonAdapter mEpmDaemon;

    public SwUpdate(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IUpdateStatusNotifier updateStatusNotifier,
            IEpmDaemonAdapter epmDaemon) {
        super(stateMachine, startStopRequestHandler);
        mUpdateStatusNotifier =
                Objects.requireNonNull(
                        updateStatusNotifier,
                        "SwUpdate constructor requires a non null updateStatusNotifier instance");
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon, "SwUpdate constructor requires a non null epmDaemon instance");
    }

    @Override
    public void onEnter() {
        mEpmDaemon.continueUpdate();
    }

    @Override
    public void onUpdateResult(EUpdateStatus updateStatus) {
        mUpdateStatusNotifier.notifyStatus(updateStatus);
        getContext().setUpdating(false);
        if (updateStatus == EUpdateStatus.NO_ERROR) {
            transitionTo(StartDiagRead.class);
        } else {
            // In a case of OTHER_ERROR there is no need to send StartDiagRead, as
            // this case of error doesn't mean any errors from LAN9360 side, in a such
            // situation we don't transit to states which can stop DiagRead
            transitionTo(NormalOperation.class);
        }
    }
}
