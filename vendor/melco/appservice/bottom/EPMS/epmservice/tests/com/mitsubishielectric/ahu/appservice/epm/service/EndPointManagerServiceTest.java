package com.mitsubishielectric.ahu.appservice.epm.service;

import static android.app.Service.START_STICKY;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.AmmSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.amm.StartStopResultNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.SavedFwVersionHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.EndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceEntityProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.AvbInterfaceInfoProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.EnsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceEntityProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceLinkStatusProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.IAvbInterfaceNameProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.LinkStatusNotificator;
import com.mitsubishielectric.ahu.appservice.epm.service.ens.UsbConnectionTimeoutNotifier;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmDaemonAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.epmd.EpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.EfwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.epm.service.esm.EsmAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.FotaCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.UpdateRequestChecker;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.UpdateRequestHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateFactory;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateFactoryConfig;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.EpmsStateMachine;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IEpmsFsmContext;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.startstoprequest.StartStopRequestHandlerUsbDisconnected;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.states.CheckCarline;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.AmmTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.amm.StartStopTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens.EnsEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.epmd.EpmdEventTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota.FotaTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.vps.VpsTaskCreator;
import com.mitsubishielectric.ahu.appservice.epm.service.timer.Timer;
import com.mitsubishielectric.ahu.appservice.epm.service.vc.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsAdapter;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsEventDecorator;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsEventHandler;
import com.mitsubishielectric.ahu.appservice.epm.service.vps.VpsSubscriptionControl;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ExtNetworkManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.IVehiclePowerServiceListenerLog;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.AbstractLogdogCyclic",
    "android.os.Bundle"
})
@PrepareForTest({
    EndPointManagerService.class,
    IEndPointManagerService.Stub.class,
    LogdogCyclic.class,
    EndPointManagerServiceImpl.class,
    IBinder.class,
    ExtSrvManager.class,
    IEpmdCallback.Stub.class,
    IEpmDaemon.class,
    MLog.class,
    ServiceLog.class,
    EsmAdapter.class,
    AudioModeManager.class,
    StartStopTaskCreator.class,
    StartStopResultNotifier.class,
    Executor.class,
    StartStopRequestHandlerUsbDisconnected.class,
    EpmsStateMachine.class,
    ExtNetworkManager.class,
    IAvbInterfaceEntityProvider.class,
    AvbInterfaceInfoProvider.class,
    IAvbInterfaceLinkStatusProvider.class,
    IAvbInterfaceNameProvider.class,
    AmmTaskCreator.class,
    AmmRequestHandler.class,
    AmmSubscriptionControl.class,
    EnsEventTaskCreator.class,
    LinkEventHandler.class,
    EnsSubscriptionControl.class,
    LinkStatusNotificator.class,
    AvbInterfaceEntityProvider.class,
    LinkStatusNotificator.class,
    VehiclePowerServiceManager.class,
    VpsAdapter.class,
    VpsEventDecorator.class,
    VpsTaskCreator.class,
    VpsEventHandler.class,
    VpsSubscriptionControl.class,
    EpmdEventTaskCreator.class,
    EpmdCallback.class,
    EpmDaemonAdapter.class,
    VehicleDataProvider.class,
    FotaTaskCreator.class,
    IUpdateResultCallback.class,
    UpdateRequestChecker.class,
    FotaCallback.class,
    UpdateRequestHandler.class,
    SavedFwVersionHolder.class,
    UsbConnectionTimeoutNotifier.class,
    ScheduledThreadPoolExecutor.class,
    Timer.class,
    EndPointStatusHolder.class,
    VehicleConfigManager.class,
    EpmsStateFactory.class,
    EpmsStateFactoryConfig.class,
    IVehiclePowerServiceListenerLog.class
})
public class EndPointManagerServiceTest {

    @Mock private IEpmsFsmContext mFsmContextMock;

    @Mock private EndPointStatusHolder mEndPointStatusHolderMock;

    @Mock private LogdogCyclic mLogdogCyclicMock;

    @Mock private EndPointManagerServiceImpl mServiceImplMock;

    @Mock private Intent mIntentMock;

    @Mock private IBinder mEsmBinderMock;

    @Mock private Bundle mBundleMock;

    @Mock private Context mContextMock;

    @Mock private IntentFilter mIntentFilterMock;

    @Mock private IntentFilter mfwIntentFilterMock;

    @Mock private EsmAdapter mEsmAdapterMock;

    @Mock private AudioModeManager mAudioModeManagerMock;

    @Mock private StartStopTaskCreator mStartStopTaskCreatorMock;

    @Mock private StartStopResultNotifier mStartStopResultNotifierMock;

    @Mock
    private StartStopRequestHandlerUsbDisconnected mStartStopRequestHandlerUsbDisconnectedMock;

    @Mock private EpmsStateMachine mEpmsStateMachineMock;

    @Mock private ExtNetworkManager mExtNetworkManagerMock;

    @Mock private AvbInterfaceEntityProvider mAvbInterfaceEntityProviderMock;

    @Mock private AvbInterfaceInfoProvider mAvbInterfaceInfoProviderMock;

    @Mock private AmmTaskCreator mAmmTaskCreatorMock;

    @Mock private AmmRequestHandler mAmmRequestHandlerMock;

    @Mock private AmmSubscriptionControl mAmmSubscriptionControlMock;

    @Mock private EnsEventTaskCreator mEnsEventTaskCreator;

    @Mock private LinkEventHandler mLinkEventHandlerMock;

    @Mock private EnsSubscriptionControl mEnsAdapterMock;

    @Mock private LinkStatusNotificator mLinkStatusNotificatorMock;

    @Mock private AvbInterfaceEntityProvider mExternalAvbLinkEntityProviderMock;

    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;

    @Mock private VpsAdapter mVpsAdapterMock;

    @Mock private VpsEventDecorator mVpsEventDecoratorMock;

    @Mock private VpsTaskCreator mVpsTaskCreatorMock;

    @Mock private VpsEventHandler mVpsEventHandlerMock;

    @Mock private VpsSubscriptionControl mVpsSubscriptionControlMock;

    @Mock private EpmdEventTaskCreator mEpmdEventTaskCreatorMock;

    @Mock private EpmdCallback mEpmdCallbackMock;

    @Mock private EpmDaemonAdapter mEpmDaemonAdapterMock;

    @Mock private VehicleDataProvider mVehicleDataProviderMock;

    @Mock private FotaTaskCreator mFotaTaskCreatorMock;

    @Mock private UpdateRequestChecker mUpdateRequestCheckerMock;

    @Mock private FotaCallback mFotaCallbackMock;

    @Mock private UpdateRequestHandler mUpdateRequestHandlerMock;

    @Mock private SavedFwVersionHolder mSavedFwVersionHolderMock;

    @Mock private UsbConnectionTimeoutNotifier mUsbConnectionTimeoutNotifierMock;

    @Mock private ScheduledThreadPoolExecutor mUsbConnectionTimerExecutorMock;

    @Mock private Timer mTimerMock;

    @Mock private EpmsStateFactoryConfig mEpmsStateFactoryConfigMock;

    @Mock private ExtSrvManager mExtSrvManagerMock;

    private IAvbInterfaceLinkStatusProvider mAvbInterfaceLinkStatusProvider;

    private IAvbInterfaceNameProvider mAvbInterfaceNameProvider;

    private EndPointManagerService mEndPointManagerService;

    @Before
    public void setUp() throws Exception {
        mockStatic(
                MLog.class,
                LogdogCyclic.class,
                ServiceLog.class,
                EndPointManagerService.class,
                IEpmDaemon.class,
                ExtSrvManager.class,
                VehicleConfigManager.class,
                AudioModeManager.class);

        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(ServiceLog.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(Service.class));
        PowerMockito.suppress(MemberMatcher.methodsDeclaredIn(IEndPointManagerService.Stub.class));

        when(LogdogCyclic.getInstance(anyInt()))
                .thenAnswer(
                        new Answer<LogdogCyclic>() {
                            @Override
                            public LogdogCyclic answer(InvocationOnMock invocation)
                                    throws Throwable {
                                return mLogdogCyclicMock;
                            }
                        });

        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(Const.ESM_SERVICE)).thenReturn(mEsmBinderMock);

        whenNew(EsmAdapter.class).withAnyArguments().thenReturn(mEsmAdapterMock);
        whenNew(AudioModeManager.class).withAnyArguments().thenReturn(mAudioModeManagerMock);
        whenNew(StartStopTaskCreator.class)
                .withAnyArguments()
                .thenReturn(mStartStopTaskCreatorMock);
        whenNew(StartStopResultNotifier.class)
                .withAnyArguments()
                .thenReturn(mStartStopResultNotifierMock);
        whenNew(StartStopRequestHandlerUsbDisconnected.class)
                .withAnyArguments()
                .thenReturn(mStartStopRequestHandlerUsbDisconnectedMock);
        whenNew(EpmsStateMachine.class).withAnyArguments().thenReturn(mEpmsStateMachineMock);
        when(mEpmsStateMachineMock.getContext()).thenReturn(mFsmContextMock);
        whenNew(ExtNetworkManager.class).withAnyArguments().thenReturn(mExtNetworkManagerMock);
        whenNew(AvbInterfaceEntityProvider.class)
                .withAnyArguments()
                .thenReturn(mAvbInterfaceEntityProviderMock);
        whenNew(AvbInterfaceInfoProvider.class)
                .withAnyArguments()
                .thenReturn(mAvbInterfaceInfoProviderMock);
        mAvbInterfaceLinkStatusProvider =
                new AvbInterfaceInfoProvider(mAvbInterfaceEntityProviderMock);
        mAvbInterfaceNameProvider = new AvbInterfaceInfoProvider(mAvbInterfaceEntityProviderMock);
        whenNew(AmmTaskCreator.class).withAnyArguments().thenReturn(mAmmTaskCreatorMock);
        whenNew(AmmRequestHandler.class).withAnyArguments().thenReturn(mAmmRequestHandlerMock);
        whenNew(AmmSubscriptionControl.class)
                .withAnyArguments()
                .thenReturn(mAmmSubscriptionControlMock);
        whenNew(EnsEventTaskCreator.class).withAnyArguments().thenReturn(mEnsEventTaskCreator);
        whenNew(LinkEventHandler.class).withAnyArguments().thenReturn(mLinkEventHandlerMock);
        whenNew(EnsSubscriptionControl.class).withAnyArguments().thenReturn(mEnsAdapterMock);
        whenNew(LinkStatusNotificator.class)
                .withAnyArguments()
                .thenReturn(mLinkStatusNotificatorMock);
        whenNew(AvbInterfaceEntityProvider.class)
                .withAnyArguments()
                .thenReturn(mExternalAvbLinkEntityProviderMock);
        whenNew(LinkStatusNotificator.class)
                .withAnyArguments()
                .thenReturn(mLinkStatusNotificatorMock);
        whenNew(VehiclePowerServiceManager.class)
                .withAnyArguments()
                .thenReturn(mVehiclePowerServiceManagerMock);
        whenNew(VpsAdapter.class).withAnyArguments().thenReturn(mVpsAdapterMock);
        whenNew(VpsEventDecorator.class).withAnyArguments().thenReturn(mVpsEventDecoratorMock);
        whenNew(VpsTaskCreator.class).withAnyArguments().thenReturn(mVpsTaskCreatorMock);
        whenNew(VpsEventHandler.class).withAnyArguments().thenReturn(mVpsEventHandlerMock);
        whenNew(VpsSubscriptionControl.class)
                .withAnyArguments()
                .thenReturn(mVpsSubscriptionControlMock);
        whenNew(EpmdEventTaskCreator.class)
                .withAnyArguments()
                .thenReturn(mEpmdEventTaskCreatorMock);
        whenNew(EpmdCallback.class).withAnyArguments().thenReturn(mEpmdCallbackMock);
        whenNew(EpmDaemonAdapter.class).withAnyArguments().thenReturn(mEpmDaemonAdapterMock);
        whenNew(VehicleDataProvider.class).withAnyArguments().thenReturn(mVehicleDataProviderMock);
        whenNew(FotaTaskCreator.class).withAnyArguments().thenReturn(mFotaTaskCreatorMock);
        whenNew(UpdateRequestChecker.class)
                .withAnyArguments()
                .thenReturn(mUpdateRequestCheckerMock);
        whenNew(EndPointStatusHolder.class)
                .withAnyArguments()
                .thenReturn(mEndPointStatusHolderMock);
        whenNew(FotaCallback.class).withAnyArguments().thenReturn(mFotaCallbackMock);
        whenNew(UpdateRequestHandler.class)
                .withAnyArguments()
                .thenReturn(mUpdateRequestHandlerMock);
        whenNew(UsbConnectionTimeoutNotifier.class)
                .withAnyArguments()
                .thenReturn(mUsbConnectionTimeoutNotifierMock);
        whenNew(SavedFwVersionHolder.class)
                .withAnyArguments()
                .thenReturn(mSavedFwVersionHolderMock);
        whenNew(ScheduledThreadPoolExecutor.class)
                .withAnyArguments()
                .thenReturn(mUsbConnectionTimerExecutorMock);
        whenNew(Timer.class).withAnyArguments().thenReturn(mTimerMock);
        whenNew(EpmsStateFactoryConfig.class)
                .withAnyArguments()
                .thenReturn(mEpmsStateFactoryConfigMock);
        whenNew(EndPointManagerServiceImpl.class).withArguments(any()).thenReturn(mServiceImplMock);

        when(mEpmsStateFactoryConfigMock.use(mVpsSubscriptionControlMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mVpsAdapterMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mAvbInterfaceNameProvider))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mAvbInterfaceLinkStatusProvider))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mEnsAdapterMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mAmmSubscriptionControlMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mVehicleDataProviderMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mEpmDaemonAdapterMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mStartStopResultNotifierMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mEndPointStatusHolderMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mFotaCallbackMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mSavedFwVersionHolderMock))
                .thenReturn(mEpmsStateFactoryConfigMock);
        when(mEpmsStateFactoryConfigMock.use(mTimerMock)).thenReturn(mEpmsStateFactoryConfigMock);

        mEndPointManagerService = spy(new EndPointManagerService());
    }

    @Test
    public void onServiceConnected() throws Exception {
        ServiceConnection esmServiceConnection =
                Whitebox.getInternalState(mEndPointManagerService, "mEsmServiceConnection");
        ComponentName cn = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        Whitebox.invokeMethod(esmServiceConnection, "onServiceConnected", cn, mEsmBinderMock);
        verify(mEpmsStateMachineMock).transitionTo(CheckCarline.class);
    }

    @Test
    public void onServiceDisconnected() throws Exception {
        ServiceConnection esmServiceConnection =
                Whitebox.getInternalState(mEndPointManagerService, "mEsmServiceConnection");
        ComponentName cn = new ComponentName(ESM_PACKAGE, ESM_SERVICE);
        Whitebox.invokeMethod(esmServiceConnection, "onServiceDisconnected", cn);
        verify(mEpmsStateMachineMock, times(0)).transitionTo(CheckCarline.class);
    }

    @Test
    public void BroadcastReceiver() throws Exception {
        BroadcastReceiver esmBroadcastReceiver =
                Whitebox.getInternalState(mEndPointManagerService, "mEsmBroadcastReceiver");
        Whitebox.invokeMethod(esmBroadcastReceiver, "onReceive", mContextMock, mIntentMock);
        verifyNoInteractions(mExtSrvManagerMock);
    }

    @Test
    public void BroadcastReceiverIntentNull() throws Exception {
        BroadcastReceiver esmBroadcastReceiver =
                Whitebox.getInternalState(mEndPointManagerService, "mEsmBroadcastReceiver");
        Whitebox.invokeMethod(esmBroadcastReceiver, "onReceive", mContextMock, null);
        verifyNoInteractions(mExtSrvManagerMock);
    }

    @Test
    public void BroadcastReceiverEsmServiceNotNull() throws Exception {
        when(mIntentMock.hasExtra(ESM_SERVICE)).thenReturn(true);
        BroadcastReceiver esmBroadcastReceiver =
                Whitebox.getInternalState(mEndPointManagerService, "mEsmBroadcastReceiver");
        Whitebox.invokeMethod(esmBroadcastReceiver, "onReceive", mContextMock, mIntentMock);
        verifyStatic(ExtSrvManager.class);
        ExtSrvManager.setBinder(mEsmBinderMock);
    }

    @Test
    public void BroadcastReceiverEsmServiceNull() throws Exception {
        Intent intent = mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        when(intent.hasExtra(ESM_SERVICE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(null);
        BroadcastReceiver esmBroadcastReceiver =
                Whitebox.getInternalState(mEndPointManagerService, "mEsmBroadcastReceiver");
        Whitebox.invokeMethod(esmBroadcastReceiver, "onReceive", mContextMock, intent);
        verifyNoInteractions(mExtSrvManagerMock);
    }

    @Test
    public void onCreate() throws Exception {
        PowerMockito.whenNew(IntentFilter.class)
                .withArguments(ESM_REBOOT_ACTION_INTENT)
                .thenReturn(mIntentFilterMock);
        PowerMockito.whenNew(IntentFilter.class)
                .withArguments(ESM_FW_SERVICE_REBOOT_ACTION_INTENT)
                .thenReturn(mfwIntentFilterMock);

        mEndPointManagerService.onCreate();

        verify(mEndPointManagerService)
                .registerReceiver(
                        any(BroadcastReceiver.class),
                        eq(mIntentFilterMock),
                        eq(ACCESS_MELCO_SERVICES),
                        eq(null));
        verify(mEndPointManagerService)
                .registerReceiver(
                        any(EfwServiceRestartBroadcastReceiver.class),
                        eq(mfwIntentFilterMock),
                        eq(ACCESS_MELCO_SERVICES),
                        eq(null));
    }

    @Test
    public void onDestroyUsbConnectionTimerExecutorNotNull() throws Exception {
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        mEndPointManagerService.onStartCommand(mIntentMock, 0, 0);

        mEndPointManagerService.onDestroy();

        verify(mEndPointManagerService, times(2)).unregisterReceiver(any());

        verify(mUsbConnectionTimerExecutorMock).shutdownNow();
    }

    @Test
    public void onDestroyUsbConnectionTimerExecutorIsNull() throws Exception {
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        mEndPointManagerService.onDestroy();

        verify(mEndPointManagerService, times(2)).unregisterReceiver(any());

        verifyNoMoreInteractions(mUsbConnectionTimerExecutorMock);
    }

    @Test
    public void onStartCommandEsmDisconnectTrue() throws Exception {

        Whitebox.invokeMethod(mEndPointManagerService, "initService", mEsmBinderMock);

        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        int result = mEndPointManagerService.onStartCommand(mIntentMock, 0, 0);

        assertEquals(START_STICKY, result);
    }

    @Test
    public void onStartCommandEsmDisconnectFalse() throws Exception {

        mEndPointManagerService.onStartCommand(null, 0, 0);
        int result = mEndPointManagerService.onStartCommand(null, 0, 0);

        assertEquals(START_STICKY, result);
    }

    @Test
    public void onBind() throws Exception {
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);

        IBinder result = mEndPointManagerService.onBind(mIntentMock);

        assertNull(result);
    }
}
