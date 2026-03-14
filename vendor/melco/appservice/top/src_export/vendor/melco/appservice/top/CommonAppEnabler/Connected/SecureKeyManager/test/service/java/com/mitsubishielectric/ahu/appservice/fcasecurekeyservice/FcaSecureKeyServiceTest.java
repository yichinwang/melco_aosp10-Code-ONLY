/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcasecurekeyservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.ActivityManager;
import android.app.ActivityManager.RunningAppProcessInfo;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.RemoteException;

import com.fca.uconnectservice.AppManagerConstants;
import com.mitsubishielectric.ahu.appservice.fcasecurekeyservice.FcaSecureKeyService;
import com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.ECUCertAliasServiceManager;
import com.mitsubishielectric.ahu.appservice.fcasecurekeyserviceinterface.IFcaSecureKeyService;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.lib.utillib.connections.ESMServiceConnector;

import org.junit.runner.RunWith;
import org.junit.Test;
import org.junit.Before;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.List;
import java.util.ArrayList;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, FcaSecureKeyService.class, ContextWrapper.class,
        ECUCertAliasServiceManager.class, ComponentName.class, RunningAppProcessInfo.class,
        ActivityManager.class})
@SuppressStaticInitializationFor("com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog")
public class FcaSecureKeyServiceTest {

    private final int BIG_CALLING_UID = 10001;
    private final int SMALL_CALLING_UID = 9999;

    private final String SAM_STATUS_RECEIVED_FIELD_NAME = "mSamStatusReceived";
    private final String SAM_STATUS_FIELD_NAME = "mSamStatus";
    private final String CONTEXT_FIELD_NAME = "mContext";
    private final String PROC_NAME = "proc name";
    private final String KEY_ALIAS = "key alias";
    private final String EMPTY_STRING = "";
    private final String NULL_STR = "null";

    @Mock private Intent mIntentMock;
    @Mock private ESMServiceConnector mESMServiceConnectorMock;
    @Mock private IntentFilter mIntentFilterMock;
    @Mock private Context mContextMock;
    @Mock private PackageManager mPackageManagerMock;
    @Mock private ECUCertAliasServiceManager mECUCertAliasServiceManagerMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private Binder mBinderMock;
    @Mock private ActivityManager mActivityManagerMock;

    @Captor ArgumentCaptor<BroadcastReceiver> mBroadcastReceiverCaptor;

    private FcaSecureKeyService mFcaSecureKeyService;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.constructorsDeclaredIn(Binder.class));
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(ContextWrapper.class));

        mockStatic(MLog.class);
        mockStatic(ECUCertAliasServiceManager.class);

        whenNew(ESMServiceConnector.class).withAnyArguments().thenReturn(mESMServiceConnectorMock);
        whenNew(Intent.class).withAnyArguments().thenReturn(mIntentMock);
        whenNew(IntentFilter.class).withAnyArguments().thenReturn(mIntentFilterMock);

        mFcaSecureKeyService = new FcaSecureKeyService();
    }

    private void verifySamStatusLogging(int samEnable, int samDisable) {
        verifyStatic(MLog.class, times(samEnable));
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_SAM_ENABLED);
        verifyStatic(MLog.class, times(samDisable));
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_SAM_DISABLED);
    }

    private BroadcastReceiver captureOfBroadcastReceiver() {
        FcaSecureKeyService serviceSpy = spy(mFcaSecureKeyService);
        serviceSpy.onCreate();
        verify(serviceSpy).registerReceiver(mBroadcastReceiverCaptor.capture(),
                eq(mIntentFilterMock), eq(AppManagerConstants.PERMISSION_SAM_STATUS), eq(null));
        return mBroadcastReceiverCaptor.getValue();
    }

    @Test
    public void REF_8402_UT_001_onBind() {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, false);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, mContextMock);

        assertNotNull(mFcaSecureKeyService.onBind(mIntentMock));

        verify(mIntentMock).setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_8402_UT_002_onStartCommand() {
        assertEquals(mFcaSecureKeyService.onStartCommand(mIntentMock, Service.START_FLAG_RETRY, 0),
                Service.START_STICKY);

        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_ON_START_COMMAND, Service.START_FLAG_RETRY);
    }

    @Test
    public void REF_8402_UT_003_onCreate() {
        mFcaSecureKeyService.onCreate();

        verifyStatic(MLog.class);
        MLog.initialize(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.logMessageFormats);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_ON_CREATE);
        verify(mESMServiceConnectorMock).connectToService();
    }

    @Test
    public void REF_8402_UT_004_onDestroy() {
        mFcaSecureKeyService.onDestroy();

        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_ON_DESTROY);
        verifyStatic(MLog.class);
        MLog.terminate(FcaSecureKeyServiceLog.FUNC_ID);
        verify(mESMServiceConnectorMock).disconnectFromService();
    }

    @Test
    public void REF_8402_UT_005_initManager() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.ECUCERT_SERVICE);

        assertTrue(mFcaSecureKeyService.initManager(mComponentNameMock, mBinderMock));
        verifyStatic(ECUCertAliasServiceManager.class);
        ECUCertAliasServiceManager.setBinder(mBinderMock);
    }

    @Test
    public void REF_8402_UT_006_uninitManager() {
        when(mComponentNameMock.getClassName()).thenReturn(Const.ECUCERT_SERVICE);

        assertTrue(mFcaSecureKeyService.uninitManager(mComponentNameMock));
        verifyStatic(ECUCertAliasServiceManager.class, never());
        ECUCertAliasServiceManager.setBinder(any(Binder.class));
    }

    @Test
    public void REF_8402_UT_007_initManager_otherClassName() {
        when(mComponentNameMock.getClassName()).thenReturn(EMPTY_STRING);

        assertFalse(mFcaSecureKeyService.initManager(mComponentNameMock, mBinderMock));
        verifyStatic(ECUCertAliasServiceManager.class, never());
        ECUCertAliasServiceManager.setBinder(any(Binder.class));
    }

    @Test
    public void REF_8402_UT_008_getUPDCKeyAlias() throws Exception {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, mContextMock);

        mockStatic(Binder.class);
        mockStatic(ECUCertAliasServiceManager.class);

        IFcaSecureKeyService.Stub binder = PowerMockito.spy(
                (IFcaSecureKeyService.Stub)mFcaSecureKeyService.onBind(mIntentMock));

        PowerMockito.when(Binder.getCallingUid()).thenReturn(BIG_CALLING_UID);
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getNameForUid(BIG_CALLING_UID)).thenReturn(PROC_NAME);
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(ECUCertAliasServiceManager.getInstance()).thenReturn(mECUCertAliasServiceManagerMock);
        when(mECUCertAliasServiceManagerMock.getKeyAlias(PROC_NAME)).thenReturn(KEY_ALIAS);

        assertEquals(binder.getUPDCKeyAlias(), KEY_ALIAS);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_GET_PROC_NAME, PROC_NAME);
    }

    @Test
    public void REF_8402_UT_009_getUPDCKeyAlias_connectionInvalid() throws Exception {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, mContextMock);

        mockStatic(Binder.class);
        mockStatic(RunningAppProcessInfo.class);

        IFcaSecureKeyService.Stub binder = PowerMockito.spy(
                (IFcaSecureKeyService.Stub)mFcaSecureKeyService.onBind(mIntentMock));

        RunningAppProcessInfo procInfo1 = PowerMockito.mock(RunningAppProcessInfo.class);
        procInfo1.pid = SMALL_CALLING_UID;
        procInfo1.processName = EMPTY_STRING;
        RunningAppProcessInfo procInfo2 = PowerMockito.mock(RunningAppProcessInfo.class);
        procInfo2.pid = BIG_CALLING_UID;
        procInfo2.processName = PROC_NAME;

        List<RunningAppProcessInfo> procInfos = new ArrayList<>();
        procInfos.add(procInfo1);
        procInfos.add(procInfo2);

        PowerMockito.when(Binder.getCallingUid()).thenReturn(SMALL_CALLING_UID);
        PowerMockito.when(Binder.getCallingPid()).thenReturn(BIG_CALLING_UID);
        when(mContextMock.getSystemService(Service.ACTIVITY_SERVICE)).
                thenReturn(mActivityManagerMock);
        when(mActivityManagerMock.getRunningAppProcesses()).thenReturn(procInfos);

        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(false);

        assertEquals(binder.getUPDCKeyAlias(), EMPTY_STRING);

        verifyStatic(MLog.class);
        MLog.w(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_CONNECTED_NULL);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_GET_PROC_NAME, PROC_NAME);
    }

    @Test
    public void REF_8402_UT_010_getUPDCKeyAlias_procNameNull() throws Exception {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, mContextMock);

        mockStatic(Binder.class);
        mockStatic(RunningAppProcessInfo.class);

        IFcaSecureKeyService.Stub binder = PowerMockito.spy(
                (IFcaSecureKeyService.Stub)mFcaSecureKeyService.onBind(mIntentMock));

        RunningAppProcessInfo procInfo1 = PowerMockito.mock(RunningAppProcessInfo.class);
        procInfo1.pid = BIG_CALLING_UID;
        procInfo1.processName = null;

        List<RunningAppProcessInfo> procInfos = new ArrayList<>();
        procInfos.add(procInfo1);

        PowerMockito.when(Binder.getCallingUid()).thenReturn(SMALL_CALLING_UID);
        PowerMockito.when(Binder.getCallingPid()).thenReturn(BIG_CALLING_UID);
        when(mContextMock.getSystemService(Service.ACTIVITY_SERVICE)).
                thenReturn(mActivityManagerMock);
        when(mActivityManagerMock.getRunningAppProcesses()).thenReturn(procInfos);

        assertEquals(binder.getUPDCKeyAlias(), EMPTY_STRING);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_GET_PROC_NAME, NULL_STR);
    }

    @Test
    public void REF_8402_UT_011_getUPDCKeyAlias_remoteException() throws Exception {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, mContextMock);

        mockStatic(Binder.class);
        mockStatic(ECUCertAliasServiceManager.class);

        IFcaSecureKeyService.Stub binder = PowerMockito.spy(
                (IFcaSecureKeyService.Stub)mFcaSecureKeyService.onBind(mIntentMock));

        PowerMockito.when(Binder.getCallingUid()).thenReturn(BIG_CALLING_UID);
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);
        when(mPackageManagerMock.getNameForUid(BIG_CALLING_UID)).thenReturn(PROC_NAME);
        when(mESMServiceConnectorMock.isConnectionValid()).thenReturn(true);
        when(ECUCertAliasServiceManager.getInstance()).thenReturn(mECUCertAliasServiceManagerMock);
        doThrow(RemoteException.class).when(mECUCertAliasServiceManagerMock).getKeyAlias(PROC_NAME);

        assertEquals(binder.getUPDCKeyAlias(), EMPTY_STRING);

        verifyStatic(MLog.class);
        MLog.e(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_GET_GET_KEY_REM_EX);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_GET_PROC_NAME, PROC_NAME);
    }

    @Test
    public void REF_8402_UT_012_getUPDCKeyAlias_EmptyListReceive() throws Exception {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_FIELD_NAME, true);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, mContextMock);

        mockStatic(Binder.class);
        mockStatic(RunningAppProcessInfo.class);

        IFcaSecureKeyService.Stub binder = PowerMockito.spy(
                (IFcaSecureKeyService.Stub)mFcaSecureKeyService.onBind(mIntentMock));

        List<RunningAppProcessInfo> procInfos = new ArrayList<>();

        PowerMockito.when(Binder.getCallingUid()).thenReturn(SMALL_CALLING_UID);
        PowerMockito.when(Binder.getCallingPid()).thenReturn(BIG_CALLING_UID);
        when(mContextMock.getSystemService(Service.ACTIVITY_SERVICE)).
                thenReturn(mActivityManagerMock);
        when(mActivityManagerMock.getRunningAppProcesses()).thenReturn(procInfos);

        assertEquals(binder.getUPDCKeyAlias(), EMPTY_STRING);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID,
                FcaSecureKeyServiceLog.LOG_ID_GET_PROC_NAME, NULL_STR);
    }

    @Test
    public void REF_8402_UT_013_onBind_contextNull() {
        Whitebox.setInternalState(mFcaSecureKeyService, SAM_STATUS_RECEIVED_FIELD_NAME, false);
        Whitebox.setInternalState(mFcaSecureKeyService, CONTEXT_FIELD_NAME, (Context)null);

        assertNotNull(mFcaSecureKeyService.onBind(mIntentMock));

        verify(mIntentMock, never()).setPackage(AppManagerConstants.PACKAGE_APP_MANAGER);
        verifyStatic(MLog.class);
        MLog.i(FcaSecureKeyServiceLog.FUNC_ID, FcaSecureKeyServiceLog.LOG_ID_ON_BIND);
    }

    @Test
    public void REF_8402_UT_014_onReceive_hasExtra_samEnabled() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(true);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(1, 0);
    }

    @Test
    public void REF_8402_UT_015_onReceive_hasExtra_samDisabled() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(true);
        when(mIntentMock.getBooleanExtra(AppManagerConstants.EXTRA_SAM, false)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 1);
    }

    @Test
    public void REF_8402_UT_016_onReceive_hasNotExtra() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        when(mIntentMock.hasExtra(AppManagerConstants.EXTRA_SAM)).thenReturn(false);

        receiver.onReceive(mContextMock, mIntentMock);

        verifySamStatusLogging(0, 0);
    }

    @Test
    public void REF_8402_UT_017_onReceive_intentNull() {
        BroadcastReceiver receiver = captureOfBroadcastReceiver();

        receiver.onReceive(null, null);

        verifySamStatusLogging(0, 0);
    }
}
