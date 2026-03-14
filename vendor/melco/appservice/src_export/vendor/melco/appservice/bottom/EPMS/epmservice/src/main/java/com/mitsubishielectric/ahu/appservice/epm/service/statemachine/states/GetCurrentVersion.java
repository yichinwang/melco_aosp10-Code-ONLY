/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_STATE_GCV_LAN9360_FW_VER;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionSetter;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

public final class GetCurrentVersion extends AbstractEpmsState {
    private final IEpmDaemonAdapter mEpmDaemon;
    private final ISavedFwVersionSetter mSavedFwVersionSetter;

    public GetCurrentVersion(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IEpmDaemonAdapter epmDaemon,
            ISavedFwVersionSetter savedFirmwareVersionSetter) {
        super(stateMachine, startStopRequestHandler);
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "GetCurrentVersion constructor requires a non null  epmDaemon argument");
        mSavedFwVersionSetter =
                Objects.requireNonNull(
                        savedFirmwareVersionSetter,
                        "GetCurrentVersion constructor requires a non null  SavedFwVersionSetter "
                                + "argument");
    }

    private static boolean isEmptyResponse(FwVersion version) {
        return version.activeExcecutable.isEmpty()
                && version.bootloader.isEmpty()
                && version.chipRevision.isEmpty()
                && version.configuration.isEmpty()
                && version.main.isEmpty()
                && version.root.isEmpty();
    }

    @Override
    public void onEnter() {
        mEpmDaemon.requestVersion();
    }

    @Override
    public void onVersionRequestResult(FwVersion version) {
        mSavedFwVersionSetter.setFwVersion(version);

        if (!isEmptyResponse(version)) {
            logFwVersion(version);
        }
        final EStartupResult result = getContext().getStartupResult();

        if (result == EStartupResult.NO_ERROR_UNDER_UPDATE || getContext().getUpdating()) {
            transitionTo(SwUpdate.class);
        } else if (result == EStartupResult.NO_ERROR_NORMAL_OPERATION) {
            transitionTo(StartDiagRead.class);
        } else if (result == EStartupResult.FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED) {
            transitionTo(FirmwareOrConfigurationCorrupted.class);
        }
    }

    private void logFwVersion(FwVersion version) {
        MLog.i(EPMS_FUNCTION_ID, FSM_STATE_GCV_LAN9360_FW_VER, ">>>>>>>>>>>>>>BEGIN<<<<<<<<<<<<<<");
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_STATE_GCV_LAN9360_FW_VER,
                "Active Executable: \"" + version.activeExcecutable + "\"");
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_STATE_GCV_LAN9360_FW_VER,
                "Chip Revision: \"" + version.chipRevision + "\"");
        MLog.i(EPMS_FUNCTION_ID, FSM_STATE_GCV_LAN9360_FW_VER, "Root: \"" + version.root + "\"");
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_STATE_GCV_LAN9360_FW_VER,
                "Bootloader: \"" + version.bootloader + "\"");
        MLog.i(EPMS_FUNCTION_ID, FSM_STATE_GCV_LAN9360_FW_VER, "Main: \"" + version.main + "\"");
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_STATE_GCV_LAN9360_FW_VER,
                "Configuration: \"" + version.configuration + "\"");
        MLog.i(EPMS_FUNCTION_ID, FSM_STATE_GCV_LAN9360_FW_VER, ">>>>>>>>>>>>>>END<<<<<<<<<<<<<<");
    }
}
