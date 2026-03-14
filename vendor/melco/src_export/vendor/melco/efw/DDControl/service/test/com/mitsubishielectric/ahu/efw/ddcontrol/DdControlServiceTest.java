/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol;

import static android.app.Service.START_STICKY;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.TIMER_PERIOD_MS;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ACCESS_MELCO_SERVICES;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_REBOOT_ACTION_INTENT;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNull;
import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuCommSubscription;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuCommandHandler;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuCommandHandlerBuilder;
import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.FactoryReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.efw.ddcontrol.extendedservicemanager.receiver.FwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentBuilder;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentManager;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentSubscription;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.JudgmentConfig;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.JudgmentConfigProviderFactory;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.config.judgmentconfigproviderfactory.judgmentconfigproviders.IJudgmentConfigProvider;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.logger.JudgmentDecisionLogger;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.type.JudgmentProcessorInterface;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.DdControlPeriodicTaskExecutor;
import com.mitsubishielectric.ahu.efw.ddcontrol.periodictaskexecutor.DdControlTimerTask;
import com.mitsubishielectric.ahu.efw.ddcontrol.taskcreator.vpstask.VpsTaskCreator;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehicleconfig.VehicleConfigManagerAdapter;
import com.mitsubishielectric.ahu.efw.ddcontrol.vehiclepowermanager.VehiclePowerManagerListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IDdControlService;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({
    DdControlService.class,
    FwServiceRestartBroadcastReceiver.class,
    ExtSrvManager.class,
    VehicleConfigManager.class,
    VehicleConfigManagerAdapter.class,
    JudgmentConfig.class,
    JudgmentManager.class,
    CpuCommandHandler.class,
    CpuComServiceErrorListener.class,
    VehiclePowerManagerListener.class,
    DdControlTimerTask.class,
    DdControlPeriodicTaskExecutor.class,
    VehiclePowerServiceManager.class,
    VpsTaskCreator.class,
    FactoryReceiver.class,
    JudgmentConfigProviderFactory.class
})
public class DdControlServiceTest {
    @Mock private IntentFilter mIntentFilterMock;

    @Mock private CpuCommSubscription mCpuCommSubscriptionMock;

    @Mock private ScheduledThreadPoolExecutor mScheduledThreadPoolExecutor;

    @Mock private DdControlPeriodicTaskExecutor mIPeriodicalTaskExecutorMock;

    @Mock private Intent mIntentMock;

    @Mock private ServiceConnection mServiceConnectionMock;

    @Mock private IBinder mBinderMock;

    @Mock private ExtendedServiceManagerAdapter mEsmAdapterMock;

    @Mock private IDdControlService mDdControlServiceMock;

    @Mock private Bundle mBundleMock;

    private DdControlService uut;

    @Before
    public void setUp() throws Exception {
        mockStatic(MLog.class);

        uut = PowerMockito.spy(new DdControlService());

        // given
        Whitebox.setInternalState(uut, "mCpuCommSubscription", mCpuCommSubscriptionMock);
        Whitebox.setInternalState(
                uut, "mScheduledThreadPoolExecutor", mScheduledThreadPoolExecutor);
        Whitebox.setInternalState(uut, "mPeriodicalTaskExecutor", mIPeriodicalTaskExecutorMock);
        Whitebox.setInternalState(uut, "mEsmAdapter", mEsmAdapterMock);
        Whitebox.setInternalState(uut, "mDdControlService", mDdControlServiceMock);
    }

    @Test
    public void onCreate() throws Exception {
        // given
        PowerMockito.whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);

        // when
        uut.onCreate();

        // then
        PowerMockito.verifyNew(IntentFilter.class).withArguments(ESM_REBOOT_ACTION_INTENT);
        verify(uut)
                .registerReceiver(
                        any(BroadcastReceiver.class),
                        eq(mIntentFilterMock),
                        eq(ACCESS_MELCO_SERVICES),
                        eq(null));
    }

    @Test
    public void onDestroy() {
        DdControlService localUut = new DdControlService();

        Whitebox.setInternalState(localUut, "mCpuCommSubscription", mCpuCommSubscriptionMock);
        Whitebox.setInternalState(
                localUut, "mPeriodicalTaskExecutor", mIPeriodicalTaskExecutorMock);
        Whitebox.setInternalState(localUut, "mEsmAdapter", mEsmAdapterMock);
        Whitebox.setInternalState(localUut, "mDdControlService", mDdControlServiceMock);

        // when
        localUut.onDestroy();

        // then
        verify(mCpuCommSubscriptionMock).unregisterCpuCommandCallbacks();
        verify(mCpuCommSubscriptionMock).unregisterErrorCallback();
        verify(mIPeriodicalTaskExecutorMock).stop();
    }

    @Test
    public void onBind() {
        // when
        IBinder result = uut.onBind(mock(Intent.class));

        // then
        assertNull(result);
    }

    @Test
    public void onStartCommand() throws Exception {
        // switch off execution of method
        PowerMockito.doNothing().when(uut, "bindToExtSrvManager", any());

        // when
        int result = uut.onStartCommand(mIntentMock, 0, 0);

        // then
        PowerMockito.verifyPrivate(uut).invoke("bindToExtSrvManager", mIntentMock);
        assertEquals(START_STICKY, result);
    }

    @Test
    public void bindToExtSrvManager() throws Exception {
        // switch off execution method
        doNothing().when(uut).onEsmConnection(mBinderMock);

        // given
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
        when(mBundleMock.getBinder(ESM_SERVICE)).thenReturn(mBinderMock);

        // when
        Whitebox.invokeMethod(uut, "bindToExtSrvManager", mIntentMock);

        // then
        verify(uut).onEsmConnection(mBinderMock);
        PowerMockito.verifyPrivate(uut).invoke("bindToExtSrvManager", mIntentMock);
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void bindToExtSrvManager_nullIntent() throws Exception {
        // given
        ComponentName componentNameMock = mock(ComponentName.class);

        // given
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);
        PowerMockito.whenNew(ComponentName.class)
                .withArguments(ESM_PACKAGE, ESM_SERVICE)
                .thenReturn(componentNameMock);

        // switch off execution of method
        PowerMockito.when(
                        uut,
                        "bindService",
                        mIntentMock,
                        mServiceConnectionMock,
                        Context.BIND_AUTO_CREATE)
                .thenReturn(false);

        // when
        Whitebox.invokeMethod(uut, "bindToExtSrvManager", (Object) null);

        // then
        verify(uut)
                .bindService(
                        eq(mIntentMock),
                        any(ServiceConnection.class),
                        eq(Context.BIND_AUTO_CREATE));
        PowerMockito.verifyPrivate(uut).invoke("bindToExtSrvManager", (Object) null);
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void bindToExtSrvManager_nullBinder() throws Exception {
        // given
        Bundle bundleMock = mock(Bundle.class);
        ComponentName componentNameMock = mock(ComponentName.class);

        // given
        when(mIntentMock.getExtras()).thenReturn(bundleMock);
        when(bundleMock.getBinder(ESM_SERVICE)).thenReturn(null);
        PowerMockito.whenNew(Intent.class).withNoArguments().thenReturn(mIntentMock);
        PowerMockito.whenNew(ComponentName.class)
                .withArguments(ESM_PACKAGE, ESM_SERVICE)
                .thenReturn(componentNameMock);

        // switch off execution of method
        PowerMockito.when(
                        uut,
                        "bindService",
                        mIntentMock,
                        mServiceConnectionMock,
                        Context.BIND_AUTO_CREATE)
                .thenReturn(false);

        // when
        Whitebox.invokeMethod(uut, "bindToExtSrvManager", mIntentMock);

        // then
        verify(uut)
                .bindService(
                        eq(mIntentMock),
                        any(ServiceConnection.class),
                        eq(Context.BIND_AUTO_CREATE));
        PowerMockito.verifyPrivate(uut).invoke("bindToExtSrvManager", mIntentMock);
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void afterConnectionToEsm() throws Exception {
        // given
        Whitebox.setInternalState(uut, "isInstanceInitialized", false);

        // switch off execution of methods
        doNothing().when(uut).onEsmRestart(mBinderMock);
        PowerMockito.doNothing().when(uut, "initDdControlService");

        // when
        uut.onEsmConnection(mBinderMock);

        // then
        verify(uut).onEsmRestart(mBinderMock);
        PowerMockito.verifyPrivate(uut).invoke("initDdControlService");
        verify(uut).onEsmConnection(mBinderMock);
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void afterConnectionToEsm_InstanceInitialized() throws Exception {
        // given
        Whitebox.setInternalState(uut, "isInstanceInitialized", true);

        // switch off execution of methods
        doNothing().when(uut).onEsmRestart(mBinderMock);

        // when
        uut.onEsmConnection(mBinderMock);

        // then
        verify(uut).onEsmConnection(mBinderMock);
        verify(uut).onEsmRestart(mBinderMock);
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void registerFwRestartIntentFilter() throws Exception {
        // given
        FwServiceRestartBroadcastReceiver fwReceiverMock =
                mock(FwServiceRestartBroadcastReceiver.class);

        // given
        PowerMockito.whenNew(FwServiceRestartBroadcastReceiver.class)
                .withArguments(Arrays.asList(mEsmAdapterMock, mCpuCommSubscriptionMock))
                .thenReturn(fwReceiverMock);
        PowerMockito.whenNew(IntentFilter.class)
                .withArguments(ESM_FW_SERVICE_REBOOT_ACTION_INTENT)
                .thenReturn(mIntentFilterMock);

        // switch off execution of methods
        PowerMockito.when(uut, "registerReceiver", fwReceiverMock, mIntentFilterMock)
                .thenReturn(mIntentMock);

        // when
        Whitebox.invokeMethod(uut, "registerFwRestartIntentFilter");

        // then
        PowerMockito.verifyPrivate(uut)
                .invoke("registerReceiver", fwReceiverMock, mIntentFilterMock);
        PowerMockito.verifyPrivate(uut).invoke("registerFwRestartIntentFilter");
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void initDdControlService() throws Exception {
        // switch off execution of methods
        PowerMockito.doNothing().when(uut, "initJudgmentConfig");
        PowerMockito.doNothing().when(uut, "initJudgment");
        PowerMockito.doNothing().when(uut, "initCpuComm");
        PowerMockito.doNothing().when(uut, "initDdControlAdapter");
        PowerMockito.doNothing().when(uut, "initVehiclePowerManager");
        PowerMockito.doNothing().when(uut, "initTimer");
        PowerMockito.doNothing().when(uut, "registerFwRestartIntentFilter");

        // when
        Whitebox.invokeMethod(uut, "initDdControlService");

        // then
        PowerMockito.verifyPrivate(uut).invoke("initJudgmentConfig");
        PowerMockito.verifyPrivate(uut).invoke("initJudgment");
        PowerMockito.verifyPrivate(uut).invoke("initCpuComm");
        PowerMockito.verifyPrivate(uut).invoke("initDdControlAdapter");
        PowerMockito.verifyPrivate(uut).invoke("initVehiclePowerManager");
        PowerMockito.verifyPrivate(uut).invoke("initTimer");
        PowerMockito.verifyPrivate(uut).invoke("registerFwRestartIntentFilter");
        assertTrue(Whitebox.getInternalState(uut, "isInstanceInitialized"));
        PowerMockito.verifyPrivate(uut).invoke("initDdControlService");
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void initEsmAdapter() throws Exception {
        // given
        mockStatic(ExtSrvManager.class);
        ExtendedServiceManagerAdapter esmAdapter = null;
        Whitebox.setInternalState(uut, "mEsmAdapter", esmAdapter);
        PowerMockito.whenNew(ExtendedServiceManagerAdapter.class)
                .withArguments(ExtSrvManager.getInstance())
                .thenReturn(mEsmAdapterMock);

        // when
        uut.onEsmRestart(mBinderMock);

        // then
        PowerMockito.verifyStatic(ExtSrvManager.class);
        ExtSrvManager.setBinder(mBinderMock);
        PowerMockito.verifyNew(ExtendedServiceManagerAdapter.class)
                .withArguments(ExtSrvManager.getInstance());
        assertEquals(mEsmAdapterMock, Whitebox.getInternalState(uut, "mEsmAdapter"));
        verify(uut).onEsmRestart(mBinderMock);
        verifyNoMoreInteractions(uut);
    }

    @Test
    public void initEsmAdapter_notNull() throws Exception {
        // given
        mockStatic(ExtSrvManager.class);
        Whitebox.setInternalState(uut, "mEsmAdapter", mEsmAdapterMock);
        when(mDdControlServiceMock.asBinder()).thenReturn(mBinderMock);

        // when
        uut.onEsmRestart(mBinderMock);

        // then
        PowerMockito.verifyStatic(ExtSrvManager.class);
        ExtSrvManager.setBinder(mBinderMock);
        verify(mEsmAdapterMock).registerDdcBinderInEsm(mBinderMock);
    }

    @Test
    public void initJudgmentConfig() throws Exception {
        // given
        VehicleConfigManager vehicleConfigManagerMock = mock(VehicleConfigManager.class);
        VehicleConfigManagerAdapter vehicleConfigManagerAdapterMock =
                mock(VehicleConfigManagerAdapter.class);
        JudgmentConfigProviderFactory configProviderFactory =
                mock(JudgmentConfigProviderFactory.class);
        IJudgmentConfigProvider judgmentConfigProvider = mock(IJudgmentConfigProvider.class);
        JudgmentConfig judgmentConfigMock = mock(JudgmentConfig.class);

        // given
        when(mEsmAdapterMock.getVehicleConfigManager()).thenReturn(vehicleConfigManagerMock);
        PowerMockito.whenNew(VehicleConfigManagerAdapter.class)
                .withArguments(vehicleConfigManagerMock)
                .thenReturn(vehicleConfigManagerAdapterMock);
        PowerMockito.whenNew(JudgmentConfigProviderFactory.class)
                .withAnyArguments()
                .thenReturn(configProviderFactory);
        mockStatic(JudgmentConfig.class);
        when(JudgmentConfig.constructJudgmentConfig(judgmentConfigProvider))
                .thenReturn(judgmentConfigMock);
        when(configProviderFactory.createJudgmentConfigProvider())
                .thenReturn(judgmentConfigProvider);

        // when
        Whitebox.invokeMethod(uut, "initJudgmentConfig");

        // then
        verify(mEsmAdapterMock).getVehicleConfigManager();
        PowerMockito.verifyNew(VehicleConfigManagerAdapter.class)
                .withArguments(vehicleConfigManagerMock);
        PowerMockito.verifyStatic(JudgmentConfig.class);
        JudgmentConfig.constructJudgmentConfig(judgmentConfigProvider);
        assertEquals(judgmentConfigMock, Whitebox.getInternalState(uut, "mJudgmentConfig"));
    }

    @Test
    public void initJudgment() throws Exception {
        // given
        JudgmentSubscription judgmentSubscriptionMock = mock(JudgmentSubscription.class);
        JudgmentBuilder judgmentBuilderMock = mock(JudgmentBuilder.class);
        JudgmentConfig judgmentConfigMock = mock(JudgmentConfig.class);
        List<JudgmentProcessorInterface> judgmentProcessorList = new ArrayList<>();
        judgmentProcessorList.add(mock(JudgmentProcessorInterface.class));
        JudgmentDecisionLogger judgmentDecisionLoggerMock = mock(JudgmentDecisionLogger.class);
        JudgmentManager judgmentManagerMock = mock(JudgmentManager.class);
        Whitebox.setInternalState(uut, "mJudgmentConfig", judgmentConfigMock);
        Whitebox.setInternalState(uut, "mJudgmentSubscription", judgmentSubscriptionMock);
        Whitebox.setInternalState(uut, "mJudgmentDecisionLogger", judgmentDecisionLoggerMock);

        // given
        PowerMockito.whenNew(JudgmentSubscription.class)
                .withNoArguments()
                .thenReturn(judgmentSubscriptionMock);
        PowerMockito.whenNew(JudgmentBuilder.class)
                .withNoArguments()
                .thenReturn(judgmentBuilderMock);
        when(judgmentBuilderMock.build(judgmentConfigMock)).thenReturn(judgmentProcessorList);
        PowerMockito.whenNew(JudgmentManager.class)
                .withArguments(
                        judgmentProcessorList,
                        judgmentSubscriptionMock,
                        judgmentDecisionLoggerMock,
                        judgmentDecisionLoggerMock,
                        mScheduledThreadPoolExecutor)
                .thenReturn(judgmentManagerMock);

        // when
        Whitebox.invokeMethod(uut, "initJudgment");

        // then
        PowerMockito.verifyNew(JudgmentSubscription.class).withNoArguments();
        assertEquals(
                judgmentSubscriptionMock, Whitebox.getInternalState(uut, "mJudgmentSubscription"));
        PowerMockito.verifyNew(JudgmentBuilder.class).withNoArguments();
        verify(judgmentBuilderMock).build(judgmentConfigMock);
        PowerMockito.verifyNew(JudgmentManager.class)
                .withArguments(
                        judgmentProcessorList,
                        judgmentSubscriptionMock,
                        judgmentDecisionLoggerMock,
                        judgmentDecisionLoggerMock,
                        mScheduledThreadPoolExecutor);
        assertEquals(judgmentManagerMock, Whitebox.getInternalState(uut, "mJudgmentManager"));
    }

    @Test
    public void initCpuComm() throws Exception {
        // given
        CpuCommandHandler cpuCommandHandlerMock = mock(CpuCommandHandler.class);
        CpuCommandHandlerBuilder cpuCommHandBuildMock = mock(CpuCommandHandlerBuilder.class);
        JudgmentManager judgmentManagerMock = mock(JudgmentManager.class);
        JudgmentConfig judgmentConfigMock = mock(JudgmentConfig.class);
        FactoryReceiver factoryReceiver = mock(FactoryReceiver.class);
        CpuComServiceErrorListener cpuComSerErrLisMock = mock(CpuComServiceErrorListener.class);
        CpuCommSubscription cpuCommSubscriptionMock = mock(CpuCommSubscription.class);
        ExtendedServiceManagerAdapter esmAdapterMock = mock(ExtendedServiceManagerAdapter.class);
        CpuComManager cpuComManagerMock = mock(CpuComManager.class);

        // given
        PowerMockito.whenNew(CpuCommandHandlerBuilder.class)
                .withNoArguments()
                .thenReturn(cpuCommHandBuildMock);
        PowerMockito.whenNew(FactoryReceiver.class).withAnyArguments().thenReturn(factoryReceiver);
        when(cpuCommHandBuildMock.build(factoryReceiver, judgmentConfigMock))
                .thenReturn(cpuCommandHandlerMock);
        Whitebox.setInternalState(uut, "mJudgmentManager", judgmentManagerMock);
        Whitebox.setInternalState(uut, "mJudgmentConfig", judgmentConfigMock);
        PowerMockito.whenNew(CpuComServiceErrorListener.class)
                .withNoArguments()
                .thenReturn(cpuComSerErrLisMock);
        PowerMockito.whenNew(CpuCommSubscription.class)
                .withArguments(cpuCommandHandlerMock, cpuComManagerMock, cpuComSerErrLisMock)
                .thenReturn(cpuCommSubscriptionMock);
        when(esmAdapterMock.getCpuComManager()).thenReturn(cpuComManagerMock);
        Whitebox.setInternalState(uut, "mCpuCommandHandler", cpuCommandHandlerMock);
        Whitebox.setInternalState(uut, "mEsmAdapter", esmAdapterMock);
        Whitebox.setInternalState(uut, "mCpuComServiceErrorListener", cpuComSerErrLisMock);
        Whitebox.setInternalState(uut, "mCpuCommSubscription", cpuCommSubscriptionMock);

        // when
        Whitebox.invokeMethod(uut, "initCpuComm");

        // then
        PowerMockito.verifyNew(CpuCommandHandlerBuilder.class).withNoArguments();
        verify(cpuCommHandBuildMock).build(factoryReceiver, judgmentConfigMock);
        assertEquals(cpuCommandHandlerMock, Whitebox.getInternalState(uut, "mCpuCommandHandler"));
        PowerMockito.verifyNew(CpuComServiceErrorListener.class).withNoArguments();
        assertEquals(
                cpuComSerErrLisMock, Whitebox.getInternalState(uut, "mCpuComServiceErrorListener"));
        verify(esmAdapterMock).getCpuComManager();
        PowerMockito.verifyNew(CpuCommSubscription.class)
                .withArguments(cpuCommandHandlerMock, cpuComManagerMock, cpuComSerErrLisMock);
        verify(cpuCommSubscriptionMock).registerCpuCommandCallbacks();
        verify(cpuCommSubscriptionMock).registerErrorCallback();
    }

    @Test
    public void initDdControlAdapter() throws Exception {
        // given
        DdControlServiceAdapter dDCServiceAdapterMock = mock(DdControlServiceAdapter.class);
        JudgmentSubscription judgmentSubscriptionMock = mock(JudgmentSubscription.class);
        JudgmentManager judgmentManager = mock(JudgmentManager.class);
        ExtendedServiceManagerAdapter esmManAdapterMock = mock(ExtendedServiceManagerAdapter.class);

        // given
        PowerMockito.whenNew(DdControlServiceAdapter.class)
                .withArguments(
                        judgmentSubscriptionMock,
                        judgmentManager,
                        judgmentManager,
                        uut,
                        mScheduledThreadPoolExecutor)
                .thenReturn(dDCServiceAdapterMock);
        Whitebox.setInternalState(uut, "mJudgmentSubscription", judgmentSubscriptionMock);
        Whitebox.setInternalState(uut, "mJudgmentManager", judgmentManager);
        Whitebox.setInternalState(uut, "mEsmAdapter", esmManAdapterMock);
        when(dDCServiceAdapterMock.asBinder()).thenReturn(mBinderMock);

        // when
        Whitebox.invokeMethod(uut, "initDdControlAdapter");

        // then
        PowerMockito.verifyNew(DdControlServiceAdapter.class)
                .withArguments(
                        judgmentSubscriptionMock,
                        judgmentManager,
                        judgmentManager,
                        uut,
                        mScheduledThreadPoolExecutor);
        assertEquals(dDCServiceAdapterMock, Whitebox.getInternalState(uut, "mDdControlService"));
        verify(dDCServiceAdapterMock).asBinder();
        verify(esmManAdapterMock).registerDdcBinderInEsm(mBinderMock);
    }

    @Test
    public void initVehiclePowerManager() throws Exception {
        // given
        VehiclePowerManagerListener vpmListenerMock = mock(VehiclePowerManagerListener.class);
        ExtendedServiceManagerAdapter esmManAdapterMock = mock(ExtendedServiceManagerAdapter.class);
        VehiclePowerServiceManager vpsManagerMock = mock(VehiclePowerServiceManager.class);
        JudgmentManager judgmentManagerMock = mock(JudgmentManager.class);
        VpsTaskCreator vpsTaskCreator = mock(VpsTaskCreator.class);

        // given
        PowerMockito.whenNew(VpsTaskCreator.class)
                .withArguments(vpsManagerMock, judgmentManagerMock)
                .thenReturn(vpsTaskCreator);
        PowerMockito.whenNew(VehiclePowerManagerListener.class)
                .withArguments(vpsManagerMock, mScheduledThreadPoolExecutor, vpsTaskCreator)
                .thenReturn(vpmListenerMock);
        when(esmManAdapterMock.getVehiclePowerServiceManager()).thenReturn(vpsManagerMock);
        Whitebox.setInternalState(uut, "mEsmAdapter", esmManAdapterMock);
        Whitebox.setInternalState(uut, "mJudgmentManager", judgmentManagerMock);

        // when
        Whitebox.invokeMethod(uut, "initVehiclePowerManager");

        // then
        PowerMockito.verifyNew(VpsTaskCreator.class)
                .withArguments(vpsManagerMock, judgmentManagerMock);
        PowerMockito.verifyNew(VehiclePowerManagerListener.class)
                .withArguments(vpsManagerMock, mScheduledThreadPoolExecutor, vpsTaskCreator);
        verify(esmManAdapterMock).getVehiclePowerServiceManager();
        assertEquals(vpmListenerMock, Whitebox.getInternalState(uut, "mVehiclePowerManager"));
        assertEquals(judgmentManagerMock, Whitebox.getInternalState(uut, "mJudgmentManager"));
    }

    @Test
    public void initTimer() throws Exception {
        // given
        DdControlTimerTask ddControlTimerTaskMock = mock(DdControlTimerTask.class);
        JudgmentManager judgmentManagerMock = mock(JudgmentManager.class);

        // given
        PowerMockito.whenNew(DdControlTimerTask.class)
                .withArguments(judgmentManagerMock)
                .thenReturn(ddControlTimerTaskMock);
        Whitebox.setInternalState(uut, "mJudgmentManager", judgmentManagerMock);
        PowerMockito.whenNew(DdControlPeriodicTaskExecutor.class)
                .withArguments(mScheduledThreadPoolExecutor)
                .thenReturn(mIPeriodicalTaskExecutorMock);

        // when
        Whitebox.invokeMethod(uut, "initTimer");

        // then
        PowerMockito.verifyNew(DdControlTimerTask.class).withArguments(judgmentManagerMock);
        assertEquals(ddControlTimerTaskMock, Whitebox.getInternalState(uut, "mTimerTask"));
        assertEquals(
                mIPeriodicalTaskExecutorMock,
                Whitebox.getInternalState(uut, "mPeriodicalTaskExecutor"));
        verify(mIPeriodicalTaskExecutorMock).start(ddControlTimerTaskMock, TIMER_PERIOD_MS);
    }
}
