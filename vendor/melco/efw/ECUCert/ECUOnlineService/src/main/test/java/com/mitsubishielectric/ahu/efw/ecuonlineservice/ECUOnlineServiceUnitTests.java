/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import static android.app.Service.START_STICKY;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methods;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.ComponentName;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.SystemProperties;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.onlineservicemgr.IECUOnlineService;
import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

@RunWith(PowerMockRunner.class)
@PrepareForTest({
    CountDownLatch.class,
    VinNumber.class,
    ECUOnlineService.class,
    SystemProperties.class,
    ServerUrlManager.class,
    ComponentName.class,
    ECUOnlineServiceImpl.class,
    IECUOnlineService.Stub.class,
    ExtSrvManager.class,
    FileOperationWrapper.class
})
public class ECUOnlineServiceUnitTests {
    private ECUOnlineService ecuOnlineService;
    private static final int serviceUsedNum = 3;
    @Mock private CountDownLatch mCountDownLatch;
    @Mock private ECUCertManager mECUCertManager;
    @Mock private VinNumber mVinNumber;
    private ServerUrlManager mServerUrlManager;
    @Mock private ServiceConnection mServiceConnection;
    @Mock private ServiceConnection mFeatureSetServiceConnection;
    @Mock private IECUOnlineService.Stub mBinder;
    @Mock private Intent androidIntent;
    @Mock private File mFile;
    @Mock private ExtSrvManager mExtSrvManager;
    @Mock private IBinder mIBinder;
    @Mock private FileOperationWrapper mFileOperationWrapper;
    @Mock private ContextWrapper mContextWrapperMock;
    String prodPropertyName = "ro.vendor.build.product";

    @Before
    public void init() throws Exception {
        mockStatic(SystemProperties.class);
        mockStatic(ECUOnlineService.class);
        mockStatic(ExtSrvManager.class);
        suppress(constructor(IECUOnlineService.Stub.class));
        suppress(methods(ContextWrapper.class, "bindService"));
        suppress(methods(ContextWrapper.class, "unbindService"));
        mockStatic(CountDownLatch.class, VinNumber.class, ServerUrlManager.class);
        when(SystemProperties.getBoolean(prodPropertyName, false)).thenReturn(Boolean.TRUE);
        when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        when(mExtSrvManager.getService(ECUCERT_SERVICE)).thenReturn(mIBinder);
        mServerUrlManager = mock(ServerUrlManager.class);
        mBinder = PowerMockito.mock(IECUOnlineService.Stub.class);
        whenNew(CountDownLatch.class).withArguments(serviceUsedNum).thenReturn(mCountDownLatch);
        whenNew(ECUCertManager.class).withAnyArguments().thenReturn(mECUCertManager);
        whenNew(VinNumber.class).withNoArguments().thenReturn(mVinNumber);
        whenNew(ServerUrlManager.class).withAnyArguments().thenReturn(mServerUrlManager);
        ecuOnlineService = spy(new ECUOnlineService());
        Mockito.doReturn(mContextWrapperMock)
                .when((ContextWrapper) ecuOnlineService)
                .getApplicationContext();
        Mockito.doReturn(mFile).when((ContextWrapper) ecuOnlineService).getFilesDir();
    }

    @Test
    public void onBind() {
        Intent intent = mock(Intent.class);
        assertNotEquals(null, ecuOnlineService.onBind(intent));
    }

    @Test
    public void onCreate() {
        ecuOnlineService.onCreate();
    }

    @Test
    public void initVehicleConfigServiceBinderEF() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        File mFile = mock(File.class);
        Mockito.doReturn(mFile).when((ContextWrapper) ecuOnlineService).getFilesDir();
        when(mServerUrlManager.initVehicleConfigServiceBinder()).thenReturn(Boolean.FALSE);
        ecuOnlineService.onCreate();
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mServiceConnection.onServiceConnected(name, binder);
    }

    @Test
    public void connectToEcuCertServiceManagerEF() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        File mFile = mock(File.class);
        Mockito.doReturn(mFile).when((ContextWrapper) ecuOnlineService).getFilesDir();
        ecuOnlineService.onCreate();
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        when(mExtSrvManager.getService(ECUCERT_SERVICE)).thenReturn(null);
        mServiceConnection.onServiceConnected(name, binder);
        ecuOnlineService.onCreate();
    }

    @Test
    public void mExtServiceConnectionOnServiceConnected() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        File mFile = mock(File.class);
        Mockito.doReturn(mFile).when((ContextWrapper) ecuOnlineService).getFilesDir();
        ecuOnlineService.onCreate();
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mServiceConnection.onServiceConnected(name, binder);
    }

    @Test
    public void mFeatureSetServiceConnectionOnServiceConnected() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        ecuOnlineService.onCreate();
        mFeatureSetServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mFeatureSetServiceConnection");
        mFeatureSetServiceConnection.onServiceConnected(name, binder);
    }

    @Test
    public void mExtServiceConnectionOnServiceConnectedBinderNull() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = null;
        ecuOnlineService.onCreate();
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mServiceConnection.onServiceConnected(name, binder);
    }

    @Test
    public void mFeatureSetServiceConnectionOnServiceConnectedBinderNull() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = null;
        ecuOnlineService.onCreate();
        mFeatureSetServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mFeatureSetServiceConnection");
        mFeatureSetServiceConnection.onServiceConnected(name, binder);
    }

    @Test
    public void mExtServiceConnectionOnServiceConnectedInitCpuComServiceConnection() {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        File mFile = mock(File.class);
        Mockito.doReturn(mFile).when((ContextWrapper) ecuOnlineService).getFilesDir();
        ecuOnlineService.onCreate();
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        when(mVinNumber.initCpuComServiceConnection()).thenReturn(Boolean.TRUE);
        mServiceConnection.onServiceConnected(name, binder);
    }

    @Test
    public void mExtServiceConnectionOnServiceDisconnected() {
        ecuOnlineService.onCreate();
        ComponentName name = mock(ComponentName.class);
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mServiceConnection.onServiceDisconnected(name);
    }

    @Test
    public void mFeatureSetServiceConnectionOnServiceDisconnected() {
        ecuOnlineService.onCreate();
        ComponentName name = mock(ComponentName.class);
        mFeatureSetServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mFeatureSetServiceConnection");
        mFeatureSetServiceConnection.onServiceDisconnected(name);
    }

    @Test
    public void onStartCommandOnlineServiceNull() {
        when(androidIntent.getBooleanExtra("isNetworkReconnect", false)).thenReturn(true);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(androidIntent, 0, 0));
    }

    @Test
    public void onStartCommandOnlineServiceNF() throws Exception {
        int errorId = 0;
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        byte[] leafCert = "test".getBytes();
        ECUOnlineServiceImpl mECUOnlineServiceImpl = mock(ECUOnlineServiceImpl.class);
        ecuOnlineService.onCreate();
        whenNew(ECUOnlineServiceImpl.class).withAnyArguments().thenReturn(mECUOnlineServiceImpl);
        when(mECUOnlineServiceImpl.downloadEcuCert()).thenReturn(leafCert);
        when(mECUOnlineServiceImpl.sendReport(errorId)).thenReturn(true);
        ServiceConnection mEcuCertServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mEcuCertServiceConnection.onServiceConnected(name, binder);
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mServiceConnection.onServiceConnected(name, binder);
        Intent intent = mock(Intent.class);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(intent, 0, 0));
    }

    @Test
    public void onStartCommandOnlineServiceWaitException() throws Exception {
        int errorId = 0;
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        byte[] leafCert = "test".getBytes();
        ECUOnlineServiceImpl mECUOnlineServiceImpl = mock(ECUOnlineServiceImpl.class);
        ecuOnlineService.onCreate();
        whenNew(ECUOnlineServiceImpl.class).withAnyArguments().thenReturn(mECUOnlineServiceImpl);
        when(mECUOnlineServiceImpl.downloadEcuCert()).thenReturn(leafCert);
        when(mECUOnlineServiceImpl.sendReport(errorId)).thenReturn(true);
        when(mECUOnlineServiceImpl.startDownloadingOfEcuCert())
                .thenThrow(InterruptedException.class);
        ServiceConnection mEcuCertServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mEcuCertServiceConnection.onServiceConnected(name, binder);
        mServiceConnection = Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mServiceConnection.onServiceConnected(name, binder);
        Intent intent = mock(Intent.class);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(intent, 0, 0));
    }

    @Test
    public void onStartCommandAwait() throws InterruptedException {
        ecuOnlineService.onCreate();
        when(androidIntent.getBooleanExtra("isNetworkReconnect", false)).thenReturn(true);
        when(mCountDownLatch.await(15, TimeUnit.SECONDS)).thenReturn(Boolean.TRUE);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(androidIntent, 0, 0));
    }

    @Test
    public void onStartCommandInterruptedException() throws InterruptedException {
        ecuOnlineService.onCreate();
        when(androidIntent.getBooleanExtra("isNetworkReconnect", false)).thenReturn(true);
        when(mCountDownLatch.await(15, TimeUnit.SECONDS)).thenThrow(InterruptedException.class);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(androidIntent, 0, 0));
    }

    @Test
    public void onDestroy() throws Exception {
        Thread mThread = mock(Thread.class);
        whenNew(Thread.class).withAnyArguments().thenReturn(mThread);
        when(androidIntent.getBooleanExtra("isNetworkReconnect", false)).thenReturn(true);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(androidIntent, 0, 0));
        ecuOnlineService.onDestroy();
    }

    @Test
    public void onDestroyNF() throws Exception {
        ecuOnlineService.onCreate();
        Thread mThread = mock(Thread.class);
        whenNew(Thread.class).withAnyArguments().thenReturn(mThread);
        when(androidIntent.getBooleanExtra("isNetworkReconnect", false)).thenReturn(true);
        assertEquals(START_STICKY, ecuOnlineService.onStartCommand(androidIntent, 0, 0));
        ecuOnlineService.onDestroy();
    }

    @Test
    public void onUnbind() {
        Intent intent = mock(Intent.class);
        assertNotEquals(null, ecuOnlineService.onUnbind(intent));
    }

    @Test
    public void onRebind() {
        Intent intent = mock(Intent.class);
        ecuOnlineService.onRebind(intent);
    }

    @Test
    public void downloadCertificateEF() throws Exception {
        byte[] result = Whitebox.invokeMethod(ecuOnlineService, "downloadEcuCert");
        assertEquals(result.length, 0);
    }

    @Test
    public void downloadCertificate() throws Exception {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        byte[] leafCert = "test".getBytes();
        ECUOnlineServiceImpl mECUOnlineServiceImpl = mock(ECUOnlineServiceImpl.class);
        whenNew(ECUOnlineServiceImpl.class).withAnyArguments().thenReturn(mECUOnlineServiceImpl);
        ecuOnlineService.onCreate();
        when(mECUOnlineServiceImpl.downloadEcuCert()).thenReturn(leafCert);
        ServiceConnection mEcuCertServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mEcuCertServiceConnection.onServiceConnected(name, binder);
        byte[] result = Whitebox.invokeMethod(ecuOnlineService, "downloadEcuCert");
        assertEquals(result.length, leafCert.length);
    }

    @Test
    public void sendReportToServerEF() throws Exception {
        int errorId = 0;
        boolean result = Whitebox.invokeMethod(ecuOnlineService, "sendReportToServer", errorId);
        assertEquals(result, false);
    }

    @Test
    public void sendReportToServerNF() throws Exception {
        int errorId = 0;
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        byte[] leafCert = "test".getBytes();
        ECUOnlineServiceImpl mECUOnlineServiceImpl = mock(ECUOnlineServiceImpl.class);
        whenNew(ECUOnlineServiceImpl.class).withAnyArguments().thenReturn(mECUOnlineServiceImpl);
        ecuOnlineService.onCreate();
        when(mECUOnlineServiceImpl.downloadEcuCert()).thenReturn(leafCert);
        when(mECUOnlineServiceImpl.sendReport(errorId)).thenReturn(true);
        ServiceConnection mEcuCertServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mEcuCertServiceConnection.onServiceConnected(name, binder);
        boolean result = Whitebox.invokeMethod(ecuOnlineService, "sendReportToServer", errorId);
        assertEquals(result, true);
    }

    @Test
    public void onServiceConnectedEcuCertServiceConnection() throws Exception {
        ComponentName name = mock(ComponentName.class);
        IBinder binder = mock(IBinder.class);
        ecuOnlineService.onCreate();
        ServiceConnection mEcuCertServiceConnection =
                Whitebox.getInternalState(ecuOnlineService, "mExtServiceConnection");
        mEcuCertServiceConnection.onServiceConnected(name, binder);
    }
}
