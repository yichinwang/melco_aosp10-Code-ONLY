/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.IBinder;

import com.fca.uconnectservice.connections.AppManagerConnector;
import com.fca.uconnectservice.connections.AppManagerLoader;
import com.fca.uconnectservice.log.AppManagerDrmLog;
import com.fca.uconnectservice.log.AppManagerInstallerLog;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.receiver.AppManagerReceiverManager;
import com.fca.uconnectservice.rtn.RtnExecutor;
import com.fca.uconnectservice.manifestreceiverdeclaration.ManifestReceiverManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest({MLog.class, ManifestReceiverManagerImpl.class, Binder.class, AppManagerSAM.class,
        AppManagerService.class, AppManagerConnector.class, AppManagerLoader.class,
        RtnExecutor.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class AppManagerServiceTest {

    private final static String EMPTY_STRING = "";

    private final static int START_ID = 0;

    @Mock private Intent mIntentMock;
    @Mock private ManifestReceiverManagerImpl mManifestReceiverManagerImplMock;
    @Mock private RestoreStatusImpl mRestoreStatusImplMock;
    @Mock private SecondAppStsManagerImpl mSecondAppStsManagerImplMock;
    @Mock private IBinder mIBinderMock;
    @Mock private AppManagerSAM mAppManagerSamMock;
    @Mock private AppManagerReceiverManager mAppManagerReceiverManagerMock;
    @Mock private AppManagerLoader mAppManagerLoaderMock;
    @Mock private RtnExecutor mRtnExecutorMock;
    @Mock private AppManagerConnector mAppManagerConnectorMock;

    private AppManagerService mAppManagerService;

    @Before
    public void setup() throws Exception {
        mockStatic(MLog.class);
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        whenNew(AppManagerReceiverManager.class).withAnyArguments().
                thenReturn(mAppManagerReceiverManagerMock);

        mAppManagerService = new AppManagerService();
    }

    @Test
    public void REF_8354_UT_001_onBind_manifestReceiverDeclarationAction() throws Exception {
        when(mIntentMock.getAction()).
                thenReturn(AppManagerConstants.ACTION_MANIFEST_RECEIVER_DECLARATION);

        whenNew(ManifestReceiverManagerImpl.class).withAnyArguments().
                thenReturn(mManifestReceiverManagerImplMock);
        when(mManifestReceiverManagerImplMock.getBinder()).thenReturn(mIBinderMock);

        assertEquals(mAppManagerService.onBind(mIntentMock), mIBinderMock);
    }

    @Test
    public void REF_8354_UT_002_onBind_restoreStatusAction() throws Exception {
        when(mIntentMock.getAction()).thenReturn(AppManagerConstants.RESTORE_STATUS_ACTION);

        whenNew(RestoreStatusImpl.class).withAnyArguments().thenReturn(mRestoreStatusImplMock);
        when(mRestoreStatusImplMock.getBinder()).thenReturn(mIBinderMock);

        assertEquals(mAppManagerService.onBind(mIntentMock), mIBinderMock);
    }

    @Test
    public void REF_8354_UT_003_onBind_nullAction() throws Exception {
        when(mIntentMock.getAction()).thenReturn(null);

        whenNew(SecondAppStsManagerImpl.class).withAnyArguments().
                thenReturn(mSecondAppStsManagerImplMock);
        when(mSecondAppStsManagerImplMock.getBinder()).thenReturn(mIBinderMock);

        assertEquals(mAppManagerService.onBind(mIntentMock), mIBinderMock);
    }

    @Test
    public void REF_8354_UT_004_onBind_emptyStringAction() throws Exception {
        when(mIntentMock.getAction()).thenReturn(EMPTY_STRING);

        whenNew(SecondAppStsManagerImpl.class).withAnyArguments().
                thenReturn(mSecondAppStsManagerImplMock);
        when(mSecondAppStsManagerImplMock.getBinder()).thenReturn(mIBinderMock);

        assertEquals(mAppManagerService.onBind(mIntentMock), mIBinderMock);
    }

    @Test
    public void REF_8354_UT_005_onStartCommand_debugMode() throws Exception {
        mockAppManagerSamInstance();
        when(mAppManagerSamMock.getSamState()).thenReturn(true);

        assertEquals(mAppManagerService.onStartCommand(
                mIntentMock, Service.START_FLAG_RETRY, START_ID), Service.START_STICKY);
        verify(mAppManagerReceiverManagerMock).setDebugMode(any());
    }

    @Test
    public void REF_8354_UT_006_onStartCommand_secureMode() throws Exception {
        mockAppManagerSamInstance();
        when(mAppManagerSamMock.getSamState()).thenReturn(false);

        assertEquals(mAppManagerService.onStartCommand(
                mIntentMock, Service.START_FLAG_RETRY, START_ID), Service.START_STICKY);
        verify(mAppManagerReceiverManagerMock).setSecureMode(any());
    }

    @Test
    public void REF_8354_UT_007_onCreate() throws Exception {
        mockAppManagerSamInstance();
        mockAppManagerLoaderInstance();

        mAppManagerService.onCreate();

        verifyOnCreate();
    }

    @Test
    public void REF_8354_UT_008_onDestroy() throws Exception {
        mockAppManagerLoaderInstance();
        mockAppManagerConnectorInstance();
        mockRtnExecutorInstance();

        mAppManagerService.onDestroy();

        verifyOnDestroy();
    }

    @Test
    public void REF_8354_UT_009_setDebugMode() throws Exception {
        mAppManagerService.setDebugMode();

        verify(mAppManagerReceiverManagerMock).setDebugMode(any());
    }

    @Test
    public void REF_8354_UT_010_setSecureMode() throws Exception {
        mAppManagerService.setSecureMode();

        verify(mAppManagerReceiverManagerMock).setSecureMode(any());
    }

    @Test
    public void REF_8354_UT_011_resetMode() throws Exception {
        mAppManagerService.resetMode();

        verify(mAppManagerReceiverManagerMock).resetMode(any());
    }

    private void mockAppManagerSamInstance() {
        mockStatic(AppManagerSAM.class);
        when(AppManagerSAM.getInstance()).thenReturn(mAppManagerSamMock);
    }

    private void mockAppManagerLoaderInstance() {
        mockStatic(AppManagerLoader.class);
        when(AppManagerLoader.getInstance()).thenReturn(mAppManagerLoaderMock);
    }

    private void mockRtnExecutorInstance() {
        mockStatic(RtnExecutor.class);
        when(RtnExecutor.getInstance()).thenReturn(mRtnExecutorMock);
    }

    private void mockAppManagerConnectorInstance() {
        mockStatic(AppManagerConnector.class);
        when(AppManagerConnector.getInstance()).thenReturn(mAppManagerConnectorMock);
    }

    private void verifyOnCreate() {
        verifyStatic(MLog.class);
        MLog.initialize(AppManagerServiceLog.FUNC_ID, AppManagerServiceLog.logMessageFormats);

        verifyStatic(MLog.class);
        MLog.initialize(AppManagerInstallerLog.FUNC_ID, AppManagerInstallerLog.logMessageFormats);

        verifyStatic(MLog.class);
        MLog.initialize(AppManagerDrmLog.FUNC_ID, AppManagerDrmLog.logMessageFormats);

        verify(mAppManagerLoaderMock).init();
        verify(mAppManagerSamMock).init(any());

        assertEquals(mAppManagerService.getContext(), mAppManagerService);
    }

    private void verifyOnDestroy() {
        verify(mAppManagerLoaderMock).terminate();
        verify(mAppManagerConnectorMock).unregisterTbmCallbacks();
        verify(mAppManagerConnectorMock).unregisterTbmFotaCallback();
        verify(mRtnExecutorMock).terminate();

        mockStatic(MLog.class);
        MLog.terminate(AppManagerServiceLog.FUNC_ID);

        mockStatic(MLog.class);
        MLog.terminate(AppManagerInstallerLog.FUNC_ID);

        mockStatic(MLog.class);
        MLog.terminate(AppManagerDrmLog.FUNC_ID);
    }
}
