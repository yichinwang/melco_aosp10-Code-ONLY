/* COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.firewall;

import static android.app.Service.START_STICKY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.FirewallLogMsg"})
@PrepareForTest({
    ExtSrvManager.class,
    VehiclePowerServiceManager.class,
    RuleBuilder.class,
    FirewallDaemonClient.class,
    FirewallLogMsg.class
})
public class FirewallServiceTest {
    @Mock private Intent mIntentMock;

    @Mock private Bundle mBundleMock;

    @Mock private ExtSrvManager mExtSrvManagerMock;

    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManager;

    @Mock private FirewallDaemonClient mFirewallDaemonClientMock;

    @Mock RuleBuilder ruleBuilderMock;

    private FirewallService mfirewallServiceMock = null;
    private IVehiclePowerServiceListener mIVehiclePowerServiceListener = null;
    private FirewallServiceImpl mFirewallServiceImplMock = null;
    private BroadcastReceiver mEsmBroadcastReceiver = null;

    @Before
    public void init() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehiclePowerServiceManager.class);
        mockStatic(RuleBuilder.class);
        suppress(everythingDeclaredIn(FirewallLogMsg.class));
        FirewallService impl = new FirewallService();
        mfirewallServiceMock = Mockito.spy(impl);
        mfirewallServiceMock.attach(new Context(), null, null, null, null, null);
        mFirewallServiceImplMock = mock(FirewallServiceImpl.class);
        Whitebox.setInternalState(mfirewallServiceMock, "mService", mFirewallServiceImplMock);
        mEsmBroadcastReceiver =
                Whitebox.getInternalState(mfirewallServiceMock, "mEsmBroadcastReceiver");
        mIVehiclePowerServiceListener =
                Whitebox.getInternalState(mfirewallServiceMock, "mVehiclePowerServiceListener");
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
    }

    @Test
    public void onDestroyNormalFlow() {
        mfirewallServiceMock.onDestroy();
        verify(mFirewallServiceImplMock, times(1)).onDestroy();
    }

    @Test
    public void onBindNormalFlow() {
        assertNull(mfirewallServiceMock.onBind(new Intent()));
    }

    @Test
    public void onStartCommandNormalFlow() {
        assertEquals(START_STICKY, mfirewallServiceMock.onStartCommand(mIntentMock, 1, 1));
    }

    @Test
    public void onStartCommandErrorlFlow() {
        assertEquals(START_STICKY, mfirewallServiceMock.onStartCommand(null, 0, 0));
    }

    @Test
    public void onAppStartNormalFlow() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test
    public void onAppStartErroFlow() throws RemoteException {
        doThrow(new RemoteException()).when(mVehiclePowerServiceManager).startComplete(anyString());
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test
    public void onAppRestartNormalFlow() throws RemoteException {
        mIVehiclePowerServiceListener.onAppRestart();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void onAppRestartErrorFlow() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .restartCompleteEfw(FirewallService.class.getCanonicalName());
        mIVehiclePowerServiceListener.onAppRestart();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void onAppStopNormalFlow() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance())
                .stopCompleteEfw(FirewallService.class.getCanonicalName());
    }

    @Test
    public void onAppStopErrorFlow() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .stopCompleteEfw(FirewallService.class.getCanonicalName());
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance())
                .stopCompleteEfw(FirewallService.class.getCanonicalName());
    }

    @Test
    public void onAppResumeNormalFlow() throws RemoteException {
        mIVehiclePowerServiceListener.onAppResume();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void onAppResumeErrorFlow() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .resumeCompleteEfw(FirewallService.class.getCanonicalName());
        mIVehiclePowerServiceListener.onAppResume();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void onReceiveNormalFLow() {
        Context test = null;

        mEsmBroadcastReceiver.onReceive(test, mIntentMock);
        verify(mIntentMock, times(1)).getExtras();
    }

    @Test
    public void onCreate() {
        mfirewallServiceMock.onCreate();
        verify(mFirewallServiceImplMock, times(1)).initRulesets();
    }

    //    @Test
    //    public void onStartCommandErrorFlowServiceException() throws RemoteException {
    //        when(VehiclePowerServiceManager.getInstance()).thenThrow(RemoteException.class);
    //        assertEquals(START_STICKY, mfirewallServiceMock.onStartCommand(mIntentMock, 1, 1));
    //    }

}
