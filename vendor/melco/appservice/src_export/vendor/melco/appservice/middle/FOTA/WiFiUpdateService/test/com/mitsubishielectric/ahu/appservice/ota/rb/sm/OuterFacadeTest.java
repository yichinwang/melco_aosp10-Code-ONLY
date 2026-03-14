/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import android.content.Context;
import android.os.Binder;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.arbiter.ArbiterServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.SilentUpdateHMINotifier;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.UpdateSyncRetryCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.rearcamera.RearCameraStateTracker;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterRB;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.sxm.SiriusXMUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.EVcpuUpdatePhase;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.rb.WifiLogdogFCAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.battery.BatteryHelper;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.ConditionChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.condition.TBMFreeUpdateTrigger;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.DoorStateHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.OutsideRTCListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.TBMUpdateAvailableHandler;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EngModeDatabase;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.NetworkSelectionManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.net.WiFiClientManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.LogSnapshotMaxCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.OutOfSyncMessageCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.persist.PowerLossResumeCounter;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.UpdateScheduler;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.systemstate.SystemStateProxy;
import com.mitsubishielectric.ahu.appservice.ota.rb.smm.SmmAdapter;
import com.mitsubishielectric.ahu.appservice.ota.rb.unpack.Unpacker;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.internal.util.reflection.Whitebox;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyString;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.appservice.ota.common.hmi.UAAdapter",
    "com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater",
    "com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL",
        "android.os.HwBinder"
})
@PrepareForTest({
    UpdateType.class,
    OuterFacade.class,
    TBMUpdateAvailableHandler.class,
    Unpacker.class,
    WifiIsmAdapter.class,
    DoorStateHandler.class,
    RearCameraStateTracker.class,
    UpdateScheduler.class,
    OutsideRTCListener.class,
    MCPUUpdaterRB.class,
    VCPUUpdater.class,
    ExtSrvManager.class,
    WiFiClientManager.class,
    TBMFreeUpdateTrigger.class,
    WifiLogdogFCAdapter.class,
    MelcoPL.class,
    ArbiterServiceManager.class,
    CpuComManager.class
})
public class OuterFacadeTest {
    private OuterFacade mOuterFacade;

    @Before
    public void setUp() {
        // PowerMockito.suppress(PowerMockito.method(Binder.class, "init"));
        mOuterFacade = new OuterFacade(mock(Context.class), mock(FOTAStateMachine.class), mock(UpdateType.class));
    }

    @Test
    public void setSilentUpdateEnabled_true() throws Exception {
        boolean isSilent = true;
        whenNew(SilentUpdateHMINotifier.class).withAnyArguments().thenReturn(mock(SilentUpdateHMINotifier.class));
        assertNotNull(mOuterFacade.setSilentUpdateEnabled(isSilent));
        verifyNew(SilentUpdateHMINotifier.class);
        assertTrue((mOuterFacade.getHMINotifier() instanceof SilentUpdateHMINotifier));
    }

    @Test
    public void setSilentUpdateEnabled_false() {
        boolean isSilent = false;
        assertNotNull(mOuterFacade.setSilentUpdateEnabled(isSilent));
        assertFalse((mOuterFacade.getHMINotifier() instanceof SilentUpdateHMINotifier));
    }

    @Test
    public void setVCPUUpdaterWithPhases() throws Exception {
        whenNew(VCPUUpdater.class).withAnyArguments().thenReturn(mock(VCPUUpdater.class));
        IUpdater oldUpdater = mOuterFacade.getVCPUUpdater();
        assertNotEquals(oldUpdater, mOuterFacade.setVcpuUpdaterWithPhases(EVcpuUpdatePhase.getAllPhasesList()));
        verifyNew(VCPUUpdater.class);
    }

    @Test
    public void getEngModeDatabase() throws Exception {
        whenNew(EngModeDatabase.class).withAnyArguments().thenReturn(mock(EngModeDatabase.class));
        assertNotNull(mOuterFacade.getEngModeDatabase());
        verifyNew(EngModeDatabase.class);
    }

    @Test
    public void getUnpacker() throws Exception {
        whenNew(Unpacker.class).withAnyArguments().thenReturn(mock(Unpacker.class));
        assertNotNull(mOuterFacade.getUnpacker());
        verifyNew(Unpacker.class);
    }

    @Test
    public void getMCPUUpdater() throws Exception {
        whenNew(MCPUUpdaterRB.class).withAnyArguments().thenReturn(mock(MCPUUpdaterRB.class));
        assertNotNull(mOuterFacade.getMCPUUpdater());
        verifyNew(MCPUUpdaterRB.class);
    }

    @Test
    public void getVCPUUpdater() throws Exception {
        whenNew(VCPUUpdater.class).withAnyArguments().thenReturn(mock(VCPUUpdater.class));
        assertNotNull(mOuterFacade.getVCPUUpdater());
        verifyNew(VCPUUpdater.class);
    }

    @Test
    public void getSiriusXMUpdater() throws Exception {
        whenNew(SiriusXMUpdater.class).withAnyArguments().thenReturn(mock(SiriusXMUpdater.class));
        PackageVersionInfo packageVersionInfo = new PackageVersionInfo();
        packageVersionInfo.setSiriusXMFilePath("test");
        Whitebox.setInternalState( mOuterFacade.getPackageInfoHelper(), "mPackageInfo", packageVersionInfo);
        assertNotNull(mOuterFacade.getSiriusXMUpdater());
        verifyNew(SiriusXMUpdater.class);
    }

    @Test
    public void getSmmAdapter() throws Exception {
        whenNew(SmmAdapter.class).withAnyArguments().thenReturn(mock(SmmAdapter.class));
        assertNotNull(mOuterFacade.getSmmAdapter());
    }

    @Test
    public void getTbmUpdateAvailableHandler() throws Exception {
        whenNew(TBMUpdateAvailableHandler.class).withAnyArguments().thenReturn(mock(TBMUpdateAvailableHandler.class));
        assertNotNull(mOuterFacade.getTbmUpdateAvailableHandler());
        verifyNew(TBMUpdateAvailableHandler.class);
    }

    @Test
    public void getOutsideRTCListener() throws Exception {
        whenNew(OutsideRTCListener.class).withAnyArguments().thenReturn(mock(OutsideRTCListener.class));
        assertNotNull(mOuterFacade.getOutsideRTCListener());
        verifyNew(OutsideRTCListener.class);
    }

    @Test
    public void getOutOfSyncMessageCounter() throws Exception {
        whenNew(OutOfSyncMessageCounter.class).withAnyArguments().thenReturn(mock(OutOfSyncMessageCounter.class));
        assertNotNull(mOuterFacade.getOutOfSyncMessageCounter());
        verifyNew(OutOfSyncMessageCounter.class);
    }

    @Test
    public void getLogSnapshotCounter() throws Exception {
        whenNew(LogSnapshotMaxCounter.class).withAnyArguments().thenReturn(mock(LogSnapshotMaxCounter.class));
        assertNotNull(mOuterFacade.getLogSnapshotCounter());
        verifyNew(LogSnapshotMaxCounter.class);
    }

    @Test
    public void getHMINotifier() {
        assertNotNull(mOuterFacade.getHMINotifier());
    }

    @Test
    public void getHMIAdapter() {
        assertNotNull(mOuterFacade.getHMIAdapter());
    }

    @Test
    public void getBrickCounter() {
        assertNotNull(mOuterFacade.getBrickCounter());
    }

    @Test
    public void getUpdateSyncRetryCounter() throws Exception {
        whenNew(UpdateSyncRetryCounter.class).withAnyArguments().thenReturn(mock(UpdateSyncRetryCounter.class));
        assertNotNull(mOuterFacade.getUpdateSyncRetryCounter());
        verifyNew(UpdateSyncRetryCounter.class);
    }

    @Test
    public void getPostponeCounter() {
        assertNotNull(mOuterFacade.getPostponeCounter());
    }

    @Test
    public void getDoorStateHandler() throws Exception {
        whenNew(DoorStateHandler.class).withAnyArguments().thenReturn(mock(DoorStateHandler.class));
        assertNotNull(mOuterFacade.getDoorStateHandler());
        verifyNew(DoorStateHandler.class);
    }

    @Test
    public void getWhatsNew() {
        assertNotNull(mOuterFacade.getWhatsNew());
    }

    @Test
    public void getUpdateScheduler() throws Exception {
        whenNew(UpdateScheduler.class).withAnyArguments().thenReturn(mock(UpdateScheduler.class));
        assertNotNull(mOuterFacade.getUpdateScheduler());
        verifyNew(UpdateScheduler.class);
    }

    @Test
    public void getPersistUpdateScheduler() throws Exception {
        mockStatic(CpuComManager.class);
        mockStatic(ExtSrvManager.class);
        ExtSrvManager mockExtSrvManager = mock(ExtSrvManager.class);
        doNothing().when(CpuComManager.class, "setBinder", any(IBinder.class));
        when(ExtSrvManager.getInstance()).thenReturn(mockExtSrvManager);
        when(mockExtSrvManager.getService(anyString())).thenReturn(mock(IBinder.class));
        assertNotNull(mOuterFacade.getPersistUpdateScheduler());
    }

    @Test
    public void getLogdogAdapter() {
        assertNotNull(mOuterFacade.getLogdogAdapter());
    }

    @Test
    public void getPrefsPersister() {
        assertNotNull(mOuterFacade.getPrefsPersister());
    }

    @Test
    public void getRearCameraStateTracker() throws Exception {
        whenNew(SystemStateProxy.class).withAnyArguments().thenReturn(mock(SystemStateProxy.class));
        whenNew(WifiIsmAdapter.class).withAnyArguments().thenReturn(mock(WifiIsmAdapter.class));
        whenNew(RearCameraStateTracker.class).withAnyArguments().thenReturn(mock(RearCameraStateTracker.class));
        assertNotNull(mOuterFacade.getRearCameraStateTracker());
        verifyNew(RearCameraStateTracker.class);
    }

    @Test
    public void getIsmAdapter() throws Exception {
        whenNew(SystemStateProxy.class).withAnyArguments().thenReturn(mock(SystemStateProxy.class));
        whenNew(WifiIsmAdapter.class).withAnyArguments().thenReturn(mock(WifiIsmAdapter.class));
        assertNotNull(mOuterFacade.getIsmAdapter());
        verifyNew(WifiIsmAdapter.class);
    }

    @Test
    public void getConditionChecker() throws Exception {
        whenNew(ConditionChecker.class).withAnyArguments().thenReturn(mock(ConditionChecker.class));
        assertNotNull(mOuterFacade.getConditionChecker());
        verifyNew(ConditionChecker.class);
    }

    @Test
    public void getBatteryHelper() throws Exception {
        whenNew(BatteryHelper.class).withAnyArguments().thenReturn(mock(BatteryHelper.class));
        assertNotNull(mOuterFacade.getBatteryHelper());
        verifyNew(BatteryHelper.class);
    }

    @Test
    public void getNetworkSelectionManager() throws Exception {
        whenNew(NetworkSelectionManager.class).withAnyArguments().thenReturn(mock(NetworkSelectionManager.class));
        assertNotNull(mOuterFacade.getNetworkSelectionManager());
        verifyNew(NetworkSelectionManager.class);
    }

    @Test
    public void getWiFiClientManager() throws Exception {
        whenNew(WiFiClientManager.class).withAnyArguments().thenReturn(mock(WiFiClientManager.class));
        assertNotNull(mOuterFacade.getWiFiClientManager());
        verifyNew(WiFiClientManager.class);
    }

    @Test
    public void getWifiConfig() {
        assertNotNull(mOuterFacade.getWifiConfig());
    }

    @Test
    public void getConnectionCounter() {
        assertNotNull(mOuterFacade.getConnectionCounter());
    }

    @Test
    public void getDownloadRetryCounter() {
        assertNotNull(mOuterFacade.getDownloadRetryCounter());
    }

    @Test
    public void getInstallRetryCounter() {
        assertNotNull(mOuterFacade.getInstallRetryCounter());
    }

    @Test
    public void getPowerLossResumeCounter() throws Exception {
        whenNew(PowerLossResumeCounter.class).withAnyArguments().thenReturn(mock(PowerLossResumeCounter.class));
        assertNotNull(mOuterFacade.getPowerLossResumeCounter());
        verifyNew(PowerLossResumeCounter.class);
    }

    @Test
    public void getFOTAErrorState() {
        assertNotNull(mOuterFacade.getFOTAErrorStore());
    }

    @Test
    public void getVersionState() throws Exception {
        whenNew(BootControl.class).withAnyArguments().thenReturn(mock(BootControl.class));
        assertNotNull(mOuterFacade.getVersionStore());
    }

    @Test
    public void getDownloadFailedClock() {
        assertNotNull(mOuterFacade.getDownloadFailedClock());
    }

    @Test
    public void getReportTimeoutHandler() {
        assertNotNull(mOuterFacade.getReportTimeoutHandler());
    }

    @Test
    public void getTBMFreeUpdateTrigger() throws Exception {
        whenNew(TBMFreeUpdateTrigger.class).withAnyArguments().thenReturn(mock(TBMFreeUpdateTrigger.class));
        assertNotNull(mOuterFacade.getTBMFreeUpdateTrigger());
        verifyNew(TBMFreeUpdateTrigger.class);
    }

    @Test
    public void getUpdateStateManager() {
        assertNotNull(mOuterFacade.getUpdateStateManager());
    }

    @Test
    public void getCheckUpdateTimeoutHandler() {
        assertNotNull(mOuterFacade.getCheckUpdateTimeoutHandler());
    }

    @Test
    public void getUpdateArbiter() {
        assertNotNull(mOuterFacade.getUpdateArbiter());
    }

    @Test
    public void getArbitrationController() throws Exception {
        mockStatic(MelcoPL.class);
        mockStatic(ArbiterServiceManager.class);
        when(ArbiterServiceManager.getInstance(any())).thenReturn(mock(ArbiterServiceManager.class));
        assertNotNull(mOuterFacade.getArbitrationController());
    }

    @Test
    public void getLogdogFCAdapter() throws Exception {
        whenNew(WifiLogdogFCAdapter.class).withAnyArguments().thenReturn(mock(WifiLogdogFCAdapter.class));
        assertNotNull(mOuterFacade.getLogdogFCAdapter());
        verifyNew(WifiLogdogFCAdapter.class);
    }

    @Test
    public void getPackageInfoHelper() {
        assertNotNull(mOuterFacade.getPackageInfoHelper());
    }

    @Test
    public void getReleaseNotesXMLParser() {
        assertNotNull(mOuterFacade.getReleaseNotesXMLParser());
    }

    @Test
    public void getSharedPersistentStore() throws Exception {
        whenNew(SharedPersistentStore.class).withAnyArguments().thenReturn(mock(SharedPersistentStore.class));
        assertNotNull(SharedPersistentStore.getInstance());
        verifyNew(SharedPersistentStore.class);
    }

    @Test
    public void getVcpuInFoManager() throws Exception {
        whenNew(VcpuInfoManager.class).withAnyArguments().thenReturn(mock(VcpuInfoManager.class));
        assertNotNull(mOuterFacade.getVcpuInFoManager());
        verifyNew(VcpuInfoManager.class);
    }

    @Test
    public void getConsistencyChecker() throws Exception {
        whenNew(ConsistencyChecker.class).withAnyArguments().thenReturn(mock(ConsistencyChecker.class));
        whenNew(BootControl.class).withAnyArguments().thenReturn(mock(BootControl.class));
        assertNotNull(mOuterFacade.getConsistencyChecker());
        verifyNew(ConsistencyChecker.class);
    }
}
