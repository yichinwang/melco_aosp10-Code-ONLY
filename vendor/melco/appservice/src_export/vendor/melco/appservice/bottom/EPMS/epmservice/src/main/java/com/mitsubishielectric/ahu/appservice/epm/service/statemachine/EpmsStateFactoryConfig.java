/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import com.mitsubishielectric.ahu.appservice.epm.service.amm.IAmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.IStartStopStreamResultNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionSetter;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceNameProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IEnsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.ILinkStatusNotification;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.IEpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateStatusNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.IStartStopRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.StartStopRequestHandlerNormalOperation;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.CheckCarline;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.CheckIfEndpointStartedUpCorrectly;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.ConnectToVps;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.DisableEndPoint;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.FirmwareOrConfigurationCorrupted;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.GetCurrentVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.InitialState;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.InvalidCarline;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.NormalOperation;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.PrepareAvdeccComminication;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.RequestHwReset;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.StartDiagRead;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.StartupFailed;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.Suspend;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.SwUpdate;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.UsbConnectionTimeout;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.WaitForUsbConnected;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.ITimer;
import com.mitsubishielectric.ahu.appservice.epm.service.vc.IVehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVehiclePowerService;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.IVpsSubscriptionConrol;
import java.util.Objects;

/**
 * EpmsStateFactoryConfig - is a class which adds creators for all FSM states to EpmsStateFactory.
 */
public class EpmsStateFactoryConfig {
    private final EpmsStateFactory mEpmsStateFactory;
    private IVpsSubscriptionConrol mVpsSubscriptionControl;
    private IVehiclePowerService mVehiclePowerService;
    private IEnsSubscriptionControl mEnsSubscriptionControl;
    private IAvbInterfaceNameProvider mUsbInterfaceInfoProvider;
    private IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProvider;
    private IAmmSubscriptionControl mAmmSubscriptionControl;
    private IVehicleDataProvider mVehicleDataProvider;
    private IEpmDaemonAdapter mEpmDaemon;
    private IStartStopStreamResultNotifier mStartStopStreamResultNotifier;
    private IUpdateStatusNotifier mUpdateStatusNotifier;
    private IStartStopRequestHandler mStartStopRequestHandlerUsbDisconnected;
    private IEndPointStatusHolder mEndPointStatusHolder;
    private ISavedFwVersionSetter mSavedFwVersionSetter;
    private ITimer mUsbConnectionTimer;
    private ILinkStatusNotification mLinkStatusNotification;

    public EpmsStateFactoryConfig(
            EpmsStateFactory epmsStateFactory, IStartStopRequestHandler startStopRequestHandler) {
        mEpmsStateFactory =
                Objects.requireNonNull(
                        epmsStateFactory,
                        "EpmsStateFactoryConfig constructor requires a non null "
                                + "epmsStateFactory argument");
        mStartStopRequestHandlerUsbDisconnected =
                Objects.requireNonNull(
                        startStopRequestHandler,
                        "EpmsStateFactoryConfig "
                                + "constructor requires a non null startStopRequestHandler argument");
    }

    public EpmsStateFactoryConfig use(IVpsSubscriptionConrol vpsSubscriptionControl) {
        mVpsSubscriptionControl = vpsSubscriptionControl;
        return this;
    }

    public EpmsStateFactoryConfig use(IVehiclePowerService vehiclePowerService) {
        mVehiclePowerService = vehiclePowerService;
        return this;
    }

    public EpmsStateFactoryConfig use(IEnsSubscriptionControl ensSubscriptionControl) {
        mEnsSubscriptionControl = ensSubscriptionControl;
        return this;
    }

    public EpmsStateFactoryConfig use(IAvbInterfaceNameProvider usbInterfaceInfoProvider) {
        mUsbInterfaceInfoProvider = usbInterfaceInfoProvider;
        return this;
    }

    public EpmsStateFactoryConfig use(
            IAvbInterfaceLinkStatusProvider avbInterfaceLinkStatusProvider) {
        mAvbInterfaceLinkStatusProvider = avbInterfaceLinkStatusProvider;
        return this;
    }

    public EpmsStateFactoryConfig use(IAmmSubscriptionControl ammSubscriptionControl) {
        mAmmSubscriptionControl = ammSubscriptionControl;
        return this;
    }

    public EpmsStateFactoryConfig use(IVehicleDataProvider vehicleDataProvider) {
        mVehicleDataProvider = vehicleDataProvider;
        return this;
    }

    public EpmsStateFactoryConfig use(IEpmDaemonAdapter epmDaemon) {
        mEpmDaemon = epmDaemon;
        return this;
    }

    public EpmsStateFactoryConfig use(IStartStopStreamResultNotifier startStopStreamResNotifier) {
        mStartStopStreamResultNotifier = startStopStreamResNotifier;
        return this;
    }

    public EpmsStateFactoryConfig use(IUpdateStatusNotifier statusNotifier) {
        mUpdateStatusNotifier = statusNotifier;
        return this;
    }

    public EpmsStateFactoryConfig use(IEndPointStatusHolder endPointStatusHolder) {
        mEndPointStatusHolder = endPointStatusHolder;
        return this;
    }

    public EpmsStateFactoryConfig use(ISavedFwVersionSetter savedFirmwareVersionSetter) {
        mSavedFwVersionSetter = savedFirmwareVersionSetter;
        return this;
    }

    public EpmsStateFactoryConfig use(ITimer usbConnectionTimer) {
        mUsbConnectionTimer = usbConnectionTimer;
        return this;
    }

    public EpmsStateFactoryConfig use(ILinkStatusNotification linkStatusNotification) {
        mLinkStatusNotification = linkStatusNotification;
        return this;
    }

    public void doCondig() {
        if (checkConfigState()) {
            throw new IllegalStateException("EpmsStateFactoryConfig is not properly initialized!");
        }

        mEpmsStateFactory.addCreator(
                CheckCarline.class,
                (IEpmsStateMachine sm) ->
                        new CheckCarline(
                                sm, mStartStopRequestHandlerUsbDisconnected, mVehicleDataProvider));

        mEpmsStateFactory.addCreator(
                CheckIfEndpointStartedUpCorrectly.class,
                (IEpmsStateMachine sm) ->
                        new CheckIfEndpointStartedUpCorrectly(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mEpmDaemon,
                                mEndPointStatusHolder));

        mEpmsStateFactory.addCreator(
                ConnectToVps.class,
                (IEpmsStateMachine sm) ->
                        new ConnectToVps(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mEnsSubscriptionControl,
                                mVpsSubscriptionControl,
                                mVehiclePowerService));

        mEpmsStateFactory.addCreator(
                DisableEndPoint.class,
                (IEpmsStateMachine sm) ->
                        new DisableEndPoint(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mEpmDaemon,
                                mAmmSubscriptionControl));

        mEpmsStateFactory.addCreator(
                GetCurrentVersion.class,
                (IEpmsStateMachine sm) ->
                        new GetCurrentVersion(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mEpmDaemon,
                                mSavedFwVersionSetter));

        mEpmsStateFactory.addCreator(
                InitialState.class,
                (IEpmsStateMachine sm) ->
                        new InvalidCarline(
                                sm, mStartStopRequestHandlerUsbDisconnected, mVehiclePowerService));

        mEpmsStateFactory.addCreator(
                InvalidCarline.class,
                (IEpmsStateMachine sm) ->
                        new InvalidCarline(
                                sm, mStartStopRequestHandlerUsbDisconnected, mVehiclePowerService));

        final IStartStopRequestHandler startStopRequestHandlerNormalOperation =
                new StartStopRequestHandlerNormalOperation(mEpmDaemon);
        mEpmsStateFactory.addCreator(
                NormalOperation.class,
                (IEpmsStateMachine sm) ->
                        new NormalOperation(
                                sm,
                                startStopRequestHandlerNormalOperation,
                                mEpmDaemon,
                                mAmmSubscriptionControl,
                                mStartStopStreamResultNotifier));

        mEpmsStateFactory.addCreator(
                FirmwareOrConfigurationCorrupted.class,
                (IEpmsStateMachine sm) ->
                        new FirmwareOrConfigurationCorrupted(
                                sm, mStartStopRequestHandlerUsbDisconnected, mEpmDaemon));

        mEpmsStateFactory.addCreator(
                PrepareAvdeccComminication.class,
                (IEpmsStateMachine sm) ->
                        new PrepareAvdeccComminication(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mUsbInterfaceInfoProvider,
                                mEpmDaemon));

        mEpmsStateFactory.addCreator(
                StartupFailed.class,
                (IEpmsStateMachine sm) ->
                        new StartupFailed(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mEpmDaemon,
                                mUpdateStatusNotifier));

        mEpmsStateFactory.addCreator(
                StartDiagRead.class,
                (IEpmsStateMachine sm) ->
                        new StartDiagRead(sm, mStartStopRequestHandlerUsbDisconnected, mEpmDaemon));

        mEpmsStateFactory.addCreator(
                RequestHwReset.class,
                (IEpmsStateMachine sm) ->
                        new RequestHwReset(
                                sm, mStartStopRequestHandlerUsbDisconnected, mEpmDaemon));

        mEpmsStateFactory.addCreator(
                Suspend.class,
                (IEpmsStateMachine sm) ->
                        new Suspend(
                                sm, mStartStopRequestHandlerUsbDisconnected, mVehiclePowerService));

        mEpmsStateFactory.addCreator(
                WaitForUsbConnected.class,
                (IEpmsStateMachine sm) ->
                        new WaitForUsbConnected(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mAvbInterfaceLinkStatusProvider,
                                mEpmDaemon,
                                mEndPointStatusHolder,
                                mUsbConnectionTimer,
                                mLinkStatusNotification,
                                mSavedFwVersionSetter,
                                mAmmSubscriptionControl));

        mEpmsStateFactory.addCreator(
                SwUpdate.class,
                (IEpmsStateMachine sm) ->
                        new SwUpdate(
                                sm,
                                mStartStopRequestHandlerUsbDisconnected,
                                mUpdateStatusNotifier,
                                mEpmDaemon));

        mEpmsStateFactory.addCreator(
                UsbConnectionTimeout.class,
                (IEpmsStateMachine sm) ->
                        new UsbConnectionTimeout(
                                sm, mStartStopRequestHandlerUsbDisconnected,
                                mUpdateStatusNotifier, mEpmDaemon));
    }

    private boolean checkConfigState() {
        return mVpsSubscriptionControl == null
                || mVehiclePowerService == null
                || mEnsSubscriptionControl == null
                || mUsbInterfaceInfoProvider == null
                || mAvbInterfaceLinkStatusProvider == null
                || mAmmSubscriptionControl == null
                || mVehicleDataProvider == null
                || mEpmDaemon == null
                || mStartStopStreamResultNotifier == null
                || mEndPointStatusHolder == null
                || mUpdateStatusNotifier == null
                || mSavedFwVersionSetter == null
                || mUsbConnectionTimer == null
                || mLinkStatusNotification == null;
    }
}
