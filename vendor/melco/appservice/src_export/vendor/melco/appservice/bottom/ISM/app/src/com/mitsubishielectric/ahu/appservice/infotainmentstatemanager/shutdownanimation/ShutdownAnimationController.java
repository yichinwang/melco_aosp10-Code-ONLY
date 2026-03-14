/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAC_ON_SHUTDOWN_ANIM_CANCEL;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SAC_ON_SHUTDOWN_ANIM_REQUEST;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.IBootDaemonStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.ISystemUiWindowsControlInterface;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.EScreenProgress;
import java.util.Objects;

/**
 * This class is responsible for process notification about start, end, and cancel shutdown
 * animation.
 */
public final class ShutdownAnimationController
        implements IShutdownAnimationEventListener, IBootDaemonStatusProcessorListener {

    private final ISystemUiWindowsControlInterface mHmiDisplayModeController;

    private boolean mShutdownAnimationRequestIgnored = true;

    public ShutdownAnimationController(ISystemUiWindowsControlInterface hmiDisplayModeController) {
        mHmiDisplayModeController =
                Objects.requireNonNull(
                        hmiDisplayModeController,
                        "ISM. "
                                + "ShutdownAnimationController: ISystemUIWindowsControlInterface should be not null.");
    }

    /**
     * Start processing Shutdown Animation request
     *
     * @param screenProgress - the screen which had been shown during early boot phase
     */
    @Override
    public synchronized void bootDaemonFinished(EScreenProgress screenProgress) {
        mShutdownAnimationRequestIgnored = false;
    }

    /** This method using to process cancel shutdown animation request. */
    @Override
    public synchronized void onShutdownAnimationCancel() {
        if (mShutdownAnimationRequestIgnored) {
            return;
        }

        MLog.i(ISM_FUNCTION_ID, SAC_ON_SHUTDOWN_ANIM_CANCEL);
        mHmiDisplayModeController.cancelShutdownAnimation();
    }

    /** This method using to process show shutdown animation request. */
    @Override
    public synchronized void onShutdownAnimationRequest() {
        if (mShutdownAnimationRequestIgnored) {
            return;
        }

        MLog.i(ISM_FUNCTION_ID, SAC_ON_SHUTDOWN_ANIM_REQUEST);
        mHmiDisplayModeController.showShutdownAnimation();
    }
}
