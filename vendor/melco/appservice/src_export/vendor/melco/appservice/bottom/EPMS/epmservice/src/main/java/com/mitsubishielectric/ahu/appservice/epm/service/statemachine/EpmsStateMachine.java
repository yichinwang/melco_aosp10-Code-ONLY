/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_APP_RESTART;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_APP_RESUME;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_APP_START;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_CHECK_STARTUP_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_ESM_CONNECTED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_FOTA_UPDATE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_HEALTH_CHECK_FAILURE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_HW_RESET_REQUESTED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_START_STREAM;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_START_STREAM_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_STOP_STREAM;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_STOP_STREAM_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_UPDATE_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_USB_CONNECTED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_USB_CONNECTION_TIMEOUT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_USB_DISCONNECTED;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_ON_VERSION_REQUEST_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FSM_TRANSITION_TO;

import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.EStartStopStreamResult;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IUsbConnectionTimeoutListener;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

public final class EpmsStateMachine
        implements IEpmsStateMachine,
                IEsmConnecetedEventListener,
                IUsbInterfaceEventListener,
                IAmmEventListener,
                IFotaUpdateRequestListener,
                IEpmdEventListener,
                IVpsEventListener,
                IUsbConnectionTimeoutListener {

    private final IEpmsStateFactory mStateFactory;
    private final IEpmsFsmContext mContext;
    private IEpmsState mState;

    public EpmsStateMachine(
            IEpmsStateFactory stateFactory,
            IEpmsFsmContext context,
            IStartStopRequestHandler startStopRequestHandler) {
        mStateFactory = stateFactory;
        mContext = context;
        final IStartStopRequestHandler startStopRequestHandlerUsbDisconnected =
                Objects.requireNonNull(
                        startStopRequestHandler,
                        "EpmsStateMachine constructor "
                                + "requires a non null startStopRequestHandler argument");

        mState = new AbstractEpmsState(this, startStopRequestHandlerUsbDisconnected);
    }

    @Override
    public void transitionTo(Class<? extends IEpmsState> targetStateClass) {
        IEpmsState targetState = mStateFactory.getState(targetStateClass, this);

        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_TRANSITION_TO,
                mState.stateName() + " to " + targetState.stateName());

        mState.onExit();
        mState = targetState;
        mState.onEnter();
    }

    @Override
    public IEpmsFsmContext getContext() {
        return mContext;
    }

    @Override
    public void onStartStream() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_START_STREAM, mState.stateName());
        mState.onStartStream();
    }

    @Override
    public void onStopStream() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_STOP_STREAM, mState.stateName());
        mState.onStopStream();
    }

    @Override
    public void onCheckStartupResult(EStartupResult result, boolean isGetStatusSupported) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_ON_CHECK_STARTUP_RESULT,
                mState.stateName()
                        + "; With "
                        + "result: "
                        + result
                        + ", isGetStatusSupported: "
                        + Boolean.toString(isGetStatusSupported));
        mState.onCheckStartupResult(result, isGetStatusSupported);
    }

    @Override
    public void onHealtCheckFailure() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_HEALTH_CHECK_FAILURE, mState.stateName());
        mState.onHealtCheckFailure();
    }

    @Override
    public void onStartStreamResult(EStartStopStreamResult result) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_ON_START_STREAM_RESULT,
                mState.stateName() + "; With " + "result: " + result);
        mState.onStartStreamResult(result);
    }

    @Override
    public void onStopStreamResult(EStartStopStreamResult result) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_ON_STOP_STREAM_RESULT,
                mState.stateName() + "; With " + "result: " + result);
        mState.onStopStreamResult(result);
    }

    @Override
    public void onUpdateResult(EUpdateStatus updateStatus) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_ON_UPDATE_RESULT,
                mState.stateName() + "; With updateStatus: " + updateStatus);
        mState.onUpdateResult(updateStatus);
    }

    @Override
    public void onVersionRequestResult(FwVersion fwVersion) {
        MLog.i(
                EPMS_FUNCTION_ID,
                FSM_ON_VERSION_REQUEST_RESULT,
                mState.stateName() + "; With FwVersion: " + fwVersion);
        mState.onVersionRequestResult(fwVersion);
    }

    @Override
    public void onEsmConnected() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_ESM_CONNECTED, mState.stateName());
        mState.onEsmConnected();
    }

    @Override
    public void onFotaUpdate(String path) {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_FOTA_UPDATE, mState.stateName() + "; With path: " + path);
        mState.onFotaUpdate(path);
    }

    @Override
    public void onUsbConnected() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_USB_CONNECTED, mState.stateName());
        mState.onUsbConnected();
    }

    @Override
    public void onUsbDisconnected() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_USB_DISCONNECTED, mState.stateName());
        mState.onUsbDisconnected();
    }

    @Override
    public void onUsbConnectionTimeout() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_USB_CONNECTION_TIMEOUT, mState.stateName());
        mState.onUsbConnectionTimeout();
    }

    @Override
    public void onAppStart() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_APP_START, mState.stateName());
        mState.onAppStart();
    }

    @Override
    public void onAppStop() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_APP_STOP, mState.stateName());
        mState.onAppStop();
    }

    @Override
    public void onAppResume() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_APP_RESUME, mState.stateName());
        mState.onAppResume();
    }

    @Override
    public void onAppRestart() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_APP_RESTART, mState.stateName());
        mState.onAppRestart();
    }

    @Override
    public void onHwResetRequested() {
        MLog.i(EPMS_FUNCTION_ID, FSM_ON_HW_RESET_REQUESTED, mState.stateName());
        mState.onHwResetRequested();
    }
}
