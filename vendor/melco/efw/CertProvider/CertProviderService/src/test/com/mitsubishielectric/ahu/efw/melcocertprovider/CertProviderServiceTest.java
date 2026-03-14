/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED */
package com.mitsubishielectric.ahu.efw.melcocertprovider;

import static android.app.Service.START_STICKY;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberMatcher.method;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Binder;
import android.os.Bundle;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ICertProviderService;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    ExtSrvManager.class,
    VehiclePowerServiceManager.class,
})
@SuppressStaticInitializationFor({
    "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
    "com.mitsubishielectric.ahu.efw.melcocertprovider.MelcoCertProvider"
})
public class CertProviderServiceTest {

    private CertProviderService certProviderService = null;

    @Mock private Intent mIntentMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManager;
    @Mock private ExtSrvManager mExtSrvManagerMock;
    @Mock private Bundle mBundleMock;

    private ServiceConnection serviceConnection = null;
    private ICertProviderService iCertProviderService = null;
    private BroadcastReceiver mEsmBroadcastReceiver = null;
    private IVehiclePowerServiceListener mIVehiclePowerServiceListener = null;

    @Before
    public void init() throws Exception {
        mockStatic(ExtSrvManager.class);
        mockStatic(VehiclePowerServiceManager.class);
        mockStatic(MLog.class);
        mockStatic(MelcoCertProvider.class);
        suppress(everythingDeclaredIn(MLog.class));
        suppress(method(MLog.class, "w"));
        suppress(method(MLog.class, "i"));
        suppress(method(MLog.class, "initialize", int.class, java.util.List.class));
        suppress(method(MLog.class, "initialize", int.class, java.util.Map.class));
        CertProviderService impl = new CertProviderService();
        certProviderService = spy(impl);
        iCertProviderService = Whitebox.getInternalState(certProviderService, "mService");
        mEsmBroadcastReceiver =
                Whitebox.getInternalState(certProviderService, "mEsmBroadcastReceiver");
        mIVehiclePowerServiceListener =
                Whitebox.getInternalState(certProviderService, "mVehiclePowerServiceListener");
        when(VehiclePowerServiceManager.getInstance()).thenReturn(mVehiclePowerServiceManager);
        when(ExtSrvManager.class, "getInstance").thenReturn(mExtSrvManagerMock);
        certProviderService = new CertProviderService();
        when(mIntentMock.getExtras()).thenReturn(mBundleMock);
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void onCreateNormalFlow() {
        certProviderService.onCreate();
    }

    @Test
    public void onDestroyNormalFlow() {
        assertEquals(START_STICKY, certProviderService.onStartCommand(null, 0, 0));
        certProviderService.onDestroy();
    }

    @Test
    public void onBindNormalFlow() {
        assertNull(certProviderService.onBind(new Intent()));
    }

    @Test
    public void onStartCommandNormalFlow() {
        assertEquals(START_STICKY, certProviderService.onStartCommand(mIntentMock, 1, 1));
    }

    @Test
    public void onStartCommandErrorFlowExtrasNull() {
        when(mIntentMock.getExtras()).thenReturn(null);
        assertEquals(START_STICKY, certProviderService.onStartCommand(mIntentMock, 0, 0));
    }

    @Test
    public void onStartCommandErrorFlow() {
        assertEquals(START_STICKY, certProviderService.onStartCommand(null, 0, 0));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void onDestroyErrorFlow() {
        certProviderService.onDestroy();
    }

    @Test
    public void onAppStartNormalFlow() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStart();
        verify(VehiclePowerServiceManager.getInstance()).startComplete(anyString());
    }

    @Test
    public void onAppStartErrorFlow() throws RemoteException {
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
                .restartCompleteEfw(CertProviderService.class.getCanonicalName());
        mIVehiclePowerServiceListener.onAppRestart();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void onAppStopNormalFlow() throws RemoteException {
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance())
                .stopCompleteEfw(CertProviderService.class.getCanonicalName());
    }

    @Test
    public void onAppStopErrorFlow() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .stopCompleteEfw(CertProviderService.class.getCanonicalName());
        mIVehiclePowerServiceListener.onAppStop();
        verify(VehiclePowerServiceManager.getInstance())
                .stopCompleteEfw(CertProviderService.class.getCanonicalName());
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
                .resumeCompleteEfw(CertProviderService.class.getCanonicalName());
        mIVehiclePowerServiceListener.onAppResume();
        verify(VehiclePowerServiceManager.getInstance(), never()).startComplete(anyString());
        verify(VehiclePowerServiceManager.getInstance(), never()).stopCompleteEfw(anyString());
    }

    @Test
    public void onStartCommandErrorFlowRegisterServiceException() throws RemoteException {
        doThrow(new RemoteException())
                .when(mVehiclePowerServiceManager)
                .subscribeFWService(
                        any(IVehiclePowerServiceListener.class),
                        eq(CertProviderService.class.getCanonicalName()));
        assertEquals(START_STICKY, certProviderService.onStartCommand(mIntentMock, 1, 1));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void onReceiveNormalFLow() {
        Context test = null;
        mEsmBroadcastReceiver.onReceive(test, mIntentMock);
    }

    @Test
    public void iCertProviderServiceInitNormalFlow() throws RemoteException {
        long result = 1;
        ConfigType configType = null;
        when(MelcoCertProvider.init(configType)).thenReturn(result);
        assertEquals(result, iCertProviderService.init(configType));
    }

    @Test
    public void iCertProviderServiceFinishNormalFlow() throws RemoteException {
        long handle = 1;
        assertEquals(Boolean.TRUE, iCertProviderService.finish(handle));
    }

    @Test
    public void iCertProviderServiceVerifyCertificateNormalFlow() throws RemoteException {
        long handle = 1;
        byte[] cert = "test".getBytes();
        when(MelcoCertProvider.verifyCertificate(any(long.class), any(byte[].class)))
                .thenReturn(CertificateVerificationStatus.OK);
        assertEquals(
                CertificateVerificationStatus.OK,
                iCertProviderService.verifyCertificate(handle, cert));
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void onServiceConnectedNormalFlow() {
        assertEquals(START_STICKY, certProviderService.onStartCommand(null, 0, 0));
        serviceConnection = Whitebox.getInternalState(certProviderService, "mExtServiceConnection");
        ComponentName componentNameMock = mock(ComponentName.class);
        serviceConnection.onServiceConnected(componentNameMock, new Binder());
    }

    /*
    This test does not test for behavior.
    The test is needed to increase coverage.
    */
    @Test
    public void onServiceDisconnectedNormalFlow() {
        assertEquals(START_STICKY, certProviderService.onStartCommand(null, 0, 0));
        serviceConnection = Whitebox.getInternalState(certProviderService, "mExtServiceConnection");
        ComponentName componentNameMock = mock(ComponentName.class);
        serviceConnection.onServiceDisconnected(componentNameMock);
    }

    @Test
    public void addCertToChainNormalFlow() throws RemoteException {
        long handle = 1;
        byte[] cert = "test".getBytes();
        when(MelcoCertProvider.addCertToChain(any(long.class), any(byte[].class)))
                .thenReturn(Boolean.TRUE);
        assertEquals(Boolean.TRUE, iCertProviderService.addCertToChain(handle, cert));
    }

    @Test
    public void setSubjectNameNormalFlow() throws RemoteException {
        long handle = 1;
        String subjectName = "test";
        when(MelcoCertProvider.setSubjectName(any(long.class), any(String.class)))
                .thenReturn(Boolean.TRUE);
        assertEquals(Boolean.TRUE, iCertProviderService.setSubjectName(handle, subjectName));
    }
}
