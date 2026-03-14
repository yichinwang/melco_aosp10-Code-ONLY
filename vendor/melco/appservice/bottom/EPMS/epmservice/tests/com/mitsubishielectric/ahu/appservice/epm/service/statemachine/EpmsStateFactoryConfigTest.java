/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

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
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest(EpmsStateFactory.class)
public class EpmsStateFactoryConfigTest {
    @Mock private EpmsStateFactory mEpmsStateFactoryMock;

    @Mock private IStartStopRequestHandler mStartStopRequestHandlerMock;

    @Mock private IVpsSubscriptionConrol mVpsSubscriptionControlMock;

    @Mock private IVehiclePowerService mVehiclePowerServiceMock;

    @Mock private IEnsSubscriptionControl mEnsSubscriptionControlMock;

    @Mock private IAvbInterfaceNameProvider mAvbInterfaceNamProviderMock;

    @Mock private IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProviderMock;

    @Mock private IAmmSubscriptionControl mAmmSubscriptionControlMock;

    @Mock private IVehicleDataProvider mVehicleDataProviderMock;

    @Mock private IEpmDaemonAdapter mEpmDaemonMock;

    @Mock private IStartStopStreamResultNotifier mStartStopStreamResultNotifierMock;

    @Mock private IUpdateStatusNotifier mUpdateStatusNotifierMock;

    @Mock private IEndPointStatusHolder mEndPointStatusHolderMock;

    @Mock private IEpmsStateMachine mEpmsStateMachineMock;

    @Mock private ISavedFwVersionSetter mSavedFwVersionSetterMock;

    @Mock private ITimer mTimerMock;

    @Mock private ILinkStatusNotification mLinkStatusNotificationMock;

    @InjectMocks private EpmsStateFactoryConfig mEpmsStateFactoryConfig;

    @Captor private ArgumentCaptor<IStateCreator> argumentCaptor;

    @Before
    public void setUp() {
        mEpmsStateFactoryConfig.use(mVpsSubscriptionControlMock);
        mEpmsStateFactoryConfig.use(mVehiclePowerServiceMock);
        mEpmsStateFactoryConfig.use(mEnsSubscriptionControlMock);
        mEpmsStateFactoryConfig.use(mAvbInterfaceNamProviderMock);
        mEpmsStateFactoryConfig.use(mAvbInterfaceLinkStatusProviderMock);
        mEpmsStateFactoryConfig.use(mAmmSubscriptionControlMock);
        mEpmsStateFactoryConfig.use(mVehicleDataProviderMock);
        mEpmsStateFactoryConfig.use(mEpmDaemonMock);
        mEpmsStateFactoryConfig.use(mStartStopStreamResultNotifierMock);
        mEpmsStateFactoryConfig.use(mUpdateStatusNotifierMock);
        mEpmsStateFactoryConfig.use(mEndPointStatusHolderMock);
        mEpmsStateFactoryConfig.use(mSavedFwVersionSetterMock);
        mEpmsStateFactoryConfig.use(mTimerMock);
        mEpmsStateFactoryConfig.use(mLinkStatusNotificationMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullStateFactory() {
        mEpmsStateFactoryConfig = new EpmsStateFactoryConfig(null, mStartStopRequestHandlerMock);
    }

    @Test(expected = NullPointerException.class)
    public void constructorWithNullStartStopRequestHandler() {
        mEpmsStateFactoryConfig = new EpmsStateFactoryConfig(mEpmsStateFactoryMock, null);
    }

    @Test
    public void doConfigMustAddCheckCarlineIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(CheckCarline.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState epmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(epmsState instanceof CheckCarline);
    }

    @Test
    public void doConfigMustAddCheckIfEndpointStartedUpCorrectlyIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(CheckIfEndpointStartedUpCorrectly.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState epmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(epmsState instanceof CheckIfEndpointStartedUpCorrectly);
    }

    @Test
    public void doConfigMustAddConnectToVpsIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(ConnectToVps.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState epmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(epmsState instanceof ConnectToVps);
    }

    @Test
    public void doConfigMustAddDisableEndPointIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(DisableEndPoint.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState epmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(epmsState instanceof DisableEndPoint);
    }

    @Test
    public void doConfigMustAddGetCurrentVersionIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(GetCurrentVersion.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState epmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(epmsState instanceof GetCurrentVersion);
    }

    @Test
    public void doConfigMustAddInitialStateIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(InitialState.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState epmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(epmsState instanceof InvalidCarline);
    }

    @Test
    public void doConfigMustAddInvalidCarlineIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(InvalidCarline.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof InvalidCarline);
    }

    @Test
    public void doConfigMustAddNormalOperationIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(NormalOperation.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof NormalOperation);
    }

    @Test
    public void doConfigMustAddFirmwareOrConfigurationCorruptedIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(FirmwareOrConfigurationCorrupted.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof FirmwareOrConfigurationCorrupted);
    }

    @Test
    public void doConfigMustAddPrepareAvdeccComminicationIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(PrepareAvdeccComminication.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof PrepareAvdeccComminication);
    }

    @Test
    public void doConfigMustAddStartDiagReadIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(StartDiagRead.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof StartDiagRead);
    }

    @Test
    public void doConfigMustAddStartupFailedIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(StartupFailed.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof StartupFailed);
    }

    @Test
    public void doConfigMustAddRequestHwResetIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(RequestHwReset.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof RequestHwReset);
    }

    @Test
    public void doConfigMustAddSuspendIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(Suspend.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof Suspend);
    }

    @Test
    public void doConfigMustAddWaitForUsbConnectedIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(WaitForUsbConnected.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof WaitForUsbConnected);
    }

    @Test
    public void doConfigMustAddUsbConnectionTimeoutIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock)
                .addCreator(eq(UsbConnectionTimeout.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof UsbConnectionTimeout);
    }

    @Test
    public void doConfigMustAddSwUpdateIntoEpmsStateFactory() {
        mEpmsStateFactoryConfig.doCondig();

        verify(mEpmsStateFactoryMock).addCreator(eq(SwUpdate.class), argumentCaptor.capture());

        IStateCreator stateCreator = argumentCaptor.getValue();
        IEpmsState iEpmsState = stateCreator.create(mEpmsStateMachineMock);

        assertTrue(iEpmsState instanceof SwUpdate);
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigVpsSubscriptionControlIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((IVpsSubscriptionConrol) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigVehiclePowerServiceIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((IVehiclePowerService) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigEnsSubscriptionControlIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((IEnsSubscriptionControl) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigUsbInterfaceInfoProviderIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((IAvbInterfaceNameProvider) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigAvbInterfaceLinkStatusProviderIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((IAvbInterfaceLinkStatusProvider) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigAmmSubscriptionControlIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((IAmmSubscriptionControl) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigVehicleDataProviderIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((IVehicleDataProvider) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigEpmDaemonIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((IEpmDaemonAdapter) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigStartStopStreamResultNotifierIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((IStartStopStreamResultNotifier) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigUpdateStatusNotifierIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((IUpdateStatusNotifier) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigEndPointStatusHolderIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((IEndPointStatusHolder) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigTimerIsNotSet() {
        assertEquals(mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((ITimer) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigISavedFwVersionSetterIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig, mEpmsStateFactoryConfig.use((ISavedFwVersionSetter) null));
        mEpmsStateFactoryConfig.doCondig();
    }

    @Test(expected = IllegalStateException.class)
    public void doConfigLinkStatusNotificationIsNotSet() {
        assertEquals(
                mEpmsStateFactoryConfig,
                mEpmsStateFactoryConfig.use((ILinkStatusNotification) null));
        mEpmsStateFactoryConfig.doCondig();
    }
}
