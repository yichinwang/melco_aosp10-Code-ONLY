/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionSetter;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EStartupResult;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.AbstractEpmsState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.ITimer;
import java.util.Objects;

public final class WaitForUsbConnected extends AbstractEpmsState {
    private final IAvbInterfaceLinkStatusProvider mUsbInterfaceInfoProvider;
    private final IEpmDaemonAdapter mEpmDaemon;
    private final IEndPointStatusHolder mEndPointStatusHolder;
    private final ITimer mUsbConnectionTimer;
    private final ILinkStatusNotification mLinkStatusNotification;
    private final ISavedFwVersionSetter mSavedFwVersionSetter;
    private final IAmmSubscriptionControl mAmmSubscriptionControl;

    public WaitForUsbConnected(
            IEpmsStateMachine stateMachine,
            IStartStopRequestHandler startStopRequestHandler,
            IAvbInterfaceLinkStatusProvider avbInterfaceLinkStatusProvider,
            IEpmDaemonAdapter epmDaemon,
            IEndPointStatusHolder endPointStatusHolder,
            ITimer usbConnectionTimer,
            ILinkStatusNotification linkStatusNotification,
            ISavedFwVersionSetter savedFirmwareVersionSetter,
            IAmmSubscriptionControl ammSubscriptionControl) {
        super(stateMachine, startStopRequestHandler);
        mUsbInterfaceInfoProvider =
                Objects.requireNonNull(
                        avbInterfaceLinkStatusProvider,
                        "WaitForUsbConnected constructor requires a non null "
                                + "AvbInterfaceLinkStatusProvider argument");
        mEpmDaemon =
                Objects.requireNonNull(
                        epmDaemon,
                        "WaitForUsbConnected constructor requires a non null epmDaemon argument");
        mEndPointStatusHolder =
                Objects.requireNonNull(
                        endPointStatusHolder,
                        "EPMS. WaitForUsbConnected constructor requires a non null "
                                + "endPointStatusHolder argument");
        mUsbConnectionTimer =
                Objects.requireNonNull(
                        usbConnectionTimer,
                        "EPMS. WaitForUsbConnected constructor requires a non null "
                                + "UsbConnectionTimer argument");
        mLinkStatusNotification =
                Objects.requireNonNull(
                        linkStatusNotification,
                        "EPMS. WaitForUsbConnected constructor requires a non null "
                                + "linkStatusNotification argument");
        mSavedFwVersionSetter =
                Objects.requireNonNull(
                        savedFirmwareVersionSetter,
                        "EPMS. WaitForUsbConnected constructor requires a non null  SavedFwVersionSetter "
                                + "argument");
        mAmmSubscriptionControl =
                Objects.requireNonNull(
                        ammSubscriptionControl,
                        "EPMS. WaitForUsbConnected constructor requires a non null "
                                + "AmmSubscriptionControl argument");
    }

    @Override
    public void onEnter() {
        mUsbConnectionTimer.start();
        mEpmDaemon.stopHealthCheck();
        mEpmDaemon.stopDiagRead();
        mEpmDaemon.disconnect();
        getContext().setStartupResult(EStartupResult.UNCONFIRMED);
        mEndPointStatusHolder.setEndPointStatus(EStartupResult.UNCONFIRMED);
        mSavedFwVersionSetter.setFwVersion(null);
        mAmmSubscriptionControl.unsubscribeAmmListener();
        mLinkStatusNotification.notifyLinkStatus(false);

        // there is no need to enable endpoint during SW update process
        // or when HW reset is requested
        final boolean enableSuccessful =
                getContext().getUpdating()
                        || getContext().getHwResetRequested()
                        || mEpmDaemon.enableEndpoint();

        if (!enableSuccessful) {
            transitionTo(StartupFailed.class);
        } else if (mUsbInterfaceInfoProvider.isEavbInterfaceConnected()) {
            transitionTo(PrepareAvdeccComminication.class);
        } else {
            // do nothing
        }
    }

    @Override
    public void onUsbConnected() {
        transitionTo(PrepareAvdeccComminication.class);
    }

    @Override
    public void onUsbConnectionTimeout() {
        transitionTo(UsbConnectionTimeout.class);
    }

    @Override
    public void onAppStop() {
        transitionTo(DisableEndPoint.class);
    }

    @Override
    public void onUsbDisconnected() {
        // there is no need to handle usb disconnection here, so suppress
        // unwanted call by definition of an empty method
    }

    @Override
    public void onExit() {
        mUsbConnectionTimer.stop();
    }
}
