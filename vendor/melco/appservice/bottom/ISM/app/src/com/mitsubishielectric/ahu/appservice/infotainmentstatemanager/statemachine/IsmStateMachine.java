/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_ANTITHEFT_USER_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_APP_RESTART;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_APP_RESUME;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_APP_START;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_APP_STOP;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_BLACK_SCREEN_DATE_AND_TIME_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_BLACK_SCREEN_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_BOOTD_FINISHED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_DRIVER_DOOR_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_FULL_HMI_DISPLAYED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_HIDE_BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_READY_TO_DISPLAY_FULL_HMI;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_REMOVE_BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_SHOW_BLACK_SCREEN;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_SHUTDOWN_SCREEN_DISPLAY_END;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_SPLASH_SCREEN_DISPLAY_END;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_STARTUP_ANIMATION_DISPLAY_END;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_SYSTEM_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_TRANSITION_TO;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISMSM_VCPU_ACTIVATION_TYPE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.IAntitheftUserProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.EDriverDoorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.IDoorStatusNotificationProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.IHmiEventListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.EVcpuActivationType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.concurrent.Executor;

/** IsmStateMachine - implementation of FSM for InfotainmentStateManager */
public class IsmStateMachine
        implements IIsmStateMachine,
                IHmiEventListener,
                IBootDaemonStatusProcessorListener,
                IVehiclePowerServiceStateListener,
                IAntitheftUserProcessorListener,
                ISystemStateProcessorListener,
                IDoorStatusNotificationProcessorListener,
                IBlackScreenControl,
                IVcpuActivationTypeListener {
    private static final class InitialState extends IsmAbstractState {
        InitialState(
                IIsmStateMachine stateMachine,
                ISystemUiWindowsControlInterface hmiDisplayModeController) {
            super(stateMachine, hmiDisplayModeController);
        }
    }

    private final IIsmStateFactory mStateFactory;
    private final IIsmFsmContext mContext;
    private IIsmFsmState mState;
    private Executor mExecutor;

    public IsmStateMachine(
            IIsmStateFactory stateFactory,
            IIsmFsmContext context,
            Executor executor,
            ISystemUiWindowsControlInterface hmiDisplayModeController) {
        mStateFactory = stateFactory;
        mContext = context;
        mState = new InitialState(this, hmiDisplayModeController);
        mExecutor = executor;
    }

    @Override
    public void transitionTo(Class<? extends IIsmFsmState> targetStateClass) {
        IIsmFsmState targetState = mStateFactory.getState(targetStateClass, this);
        MLog.i(
                ISM_FUNCTION_ID,
                ISMSM_TRANSITION_TO,
                mState.stateName() + " to " + targetState.stateName());

        mState.onExit();
        mState = targetState;
        mState.onEnter();
    }

    @Override
    public IIsmFsmContext getContext() {
        return mContext;
    }

    @Override
    public void readyToDisplayFullHmi() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_READY_TO_DISPLAY_FULL_HMI, mState.stateName());

        mExecutor.execute(mState::onReadyToDisplayFullHmi);
    }

    @Override
    public void shutdownScreenDisplayEnd() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_SHUTDOWN_SCREEN_DISPLAY_END, mState.stateName());

        mExecutor.execute(mState::onShutdownScreenDisplayEnd);
    }

    @Override
    public void splashScreenDisplayEnd() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_SPLASH_SCREEN_DISPLAY_END, mState.stateName());

        mExecutor.execute(mState::onSplashScreenDisplayEnd);
    }

    @Override
    public void startupAnimationDisplayEnd() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_STARTUP_ANIMATION_DISPLAY_END, mState.stateName());

        mExecutor.execute(mState::onStartupAnimationDisplayed);
    }

    @Override
    public void fullHmiIsDisplayed() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_FULL_HMI_DISPLAYED, mState.stateName());

        mExecutor.execute(mState::onFullHmiDisplayed);
    }

    @Override
    public void blackScreenIsDisplayed() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_BLACK_SCREEN_DISPLAYED, mState.stateName());

        mExecutor.execute(mState::onBlackScreenIsDisplayed);
    }

    @Override
    public void disclaimerDisplayed() {}

    @Override
    public void blackScreenDateAndTimeDisplayed() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_BLACK_SCREEN_DATE_AND_TIME_DISPLAYED, mState.stateName());

        mExecutor.execute(mState::onBlackScreenDateAndTimeDisplayed);
    }

    @Override
    public void screenOffDisplayed() {}

    @Override
    public void onAppStart() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_APP_START, mState.stateName());

        mExecutor.execute(mState::onAppStart);
    }

    @Override
    public void onAppRestart() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_APP_RESTART, mState.stateName());

        mExecutor.execute(mState::onAppRestart);
    }

    @Override
    public void onAppStop() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_APP_STOP, mState.stateName());

        mExecutor.execute(mState::onAppStop);
    }

    @Override
    public void onAppResume() {
        MLog.i(ISM_FUNCTION_ID, ISMSM_APP_RESUME, mState.stateName());

        mExecutor.execute(mState::onAppResume);
    }

    @Override
    public void onAntitheftUserOnStateChanged(boolean antitheftState, boolean userState) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISMSM_ANTITHEFT_USER_STATUS_CHANGED,
                antitheftState
                        + ", userState: "
                        + userState
                        + ". Current state: "
                        + mState.stateName());
        mContext.setUserStatus(userState);
        mContext.setAntitheftStatus(antitheftState);
        if (antitheftState || userState) {
            mExecutor.execute(mState::onAntitheftOrUserOn);
        }
    }

    @Override
    public void onStateChanged(ESystemState systemState) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISMSM_SYSTEM_STATE_CHANGED,
                systemState + ". Current state: " + mState.stateName());
        mContext.setSystemStateIdle(systemState == ESystemState.IDLE);
        if (systemState == ESystemState.IDLE) {
            mExecutor.execute(mState::onSystemStateIdle);
        }
    }

    @Override
    public void bootDaemonFinished(EScreenProgress screenProgress) {
        MLog.i(ISM_FUNCTION_ID, ISMSM_BOOTD_FINISHED, mState.stateName());

        final boolean isLkPlayedAnimation =
                (screenProgress == EScreenProgress.STARTUP_ANIMATION
                        || screenProgress == EScreenProgress.DISCLAIMER);
        final boolean isLkShowDi = (screenProgress == EScreenProgress.DISCLAIMER);

        mContext.setStartupAnimationShown(isLkPlayedAnimation);
        mContext.setSplashScreenDisplayEndNotificationReceived(isLkPlayedAnimation);
        mContext.setDisclaimerShown(isLkShowDi);

        mExecutor.execute(mState::onLkFinish);
    }

    @Override
    public void onDoorStatusChanged(EDriverDoorStatus driverDoorStatus) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISMSM_DRIVER_DOOR_STATUS_CHANGED,
                driverDoorStatus + ". Current state: " + mState.stateName());
        if (driverDoorStatus == EDriverDoorStatus.CLOSED) {
            mExecutor.execute(mState::onDriverDoorClosed);
        }
    }

    @Override
    public void showBlackScreen(boolean status) {
        MLog.i(ISM_FUNCTION_ID, ISMSM_SHOW_BLACK_SCREEN, mState.stateName());

        mExecutor.execute(() -> mState.onShowBlackScreen(status));
    }

    @Override
    public void hideBlackScreen(boolean status) {
        MLog.i(ISM_FUNCTION_ID, ISMSM_HIDE_BLACK_SCREEN, mState.stateName());

        mExecutor.execute(() -> mState.onHideBlackScreen(status));
    }

    @Override
    public void onVcpuActivationTypeChanged(EVcpuActivationType vcpuActivationType) {
        MLog.i(
                ISM_FUNCTION_ID,
                ISMSM_VCPU_ACTIVATION_TYPE_CHANGED,
                vcpuActivationType + ". Current state: " + mState.stateName());

        mContext.setUserStatus(true);
        if (vcpuActivationType == EVcpuActivationType.PBL) {
            mExecutor.execute(mState::onPblMode);
        }
    }

    @Override
    public void removeBlackScreen(boolean status) {
        MLog.i(ISM_FUNCTION_ID, ISMSM_REMOVE_BLACK_SCREEN, mState.stateName());

        mExecutor.execute(() -> mState.onRemoveBlackScreen(status));
    }
}
