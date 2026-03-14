/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.suspendtoram;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.os.AsyncTask;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.appmanagerdrm.AppManagerDRM;
import com.fca.uconnectservice.appmanagerinstaller.uninstaller.Uninstaller;
import com.fca.uconnectservice.connections.fcacarservice.FcaCarServiceManager;
import com.fca.uconnectservice.connections.tbmcontroller.TbmControllerManager;
import com.fca.uconnectservice.connections.variantinfo.VarianInfoManager;
import com.fca.uconnectservice.restore.RestoreApplication;
import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;
import com.fca.uconnectservice.saver.FirstBootSaver;
import com.fca.uconnectservice.saver.RestoreApplicationSaver;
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

@PrepareForTest({MLog.class, StrAppRestoreResumeTask.class, SuspendToRamController.class,
        FcaCarServiceManager.class, TbmControllerManager.class, VarianInfoManager.class,
        RestoreApplicationSaver.class, Uninstaller.class, AppManagerDRM.class, FirstBootSaver.class,
        RestoreApplication.class, AppManagerService.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController"})
@RunWith(PowerMockRunner.class)
public class StrAppRestoreResumeTaskTest {

    @Mock private SuspendToRamController mSuspendToRamControllerMock;
    @Mock private FcaCarServiceManager mFcaCarServiceManagerMock;
    @Mock private TbmControllerManager mTbmControllerManagerMock;
    @Mock private VarianInfoManager mVarianInfoManagerMock;
    @Mock private Context mContextMock;
    @Mock private RestoreApplicationSaver mRestoreApplicationSaverMock;
    @Mock private Uninstaller mUninstallerMock;
    @Mock private AppManagerDRM mAppManagerDrmMock;
    @Mock private RestoreApplication mRestoreApplicationMock;
    @Mock private FirstBootSaver mFirstBootSaverMock;

    @Before
    public void setup() throws Exception {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        mockStatic(MLog.class);
        mockStatic(SuspendToRamController.class);
        mockStatic(VarianInfoManager.class);

        when(SuspendToRamController.getInstance()).thenReturn(mSuspendToRamControllerMock);
        when(VarianInfoManager.getInstance()).thenReturn(mVarianInfoManagerMock);

        whenNew(FcaCarServiceManager.class).withAnyArguments().
                thenReturn(mFcaCarServiceManagerMock);
        whenNew(TbmControllerManager.class).withAnyArguments().
                thenReturn(mTbmControllerManagerMock);
    }

    @Test
    public void REF_19150_UT_001_doInBackground_restoreMustBeInterrupted_causeIsRtn()
            throws Exception {
        setupConnections(true, true, true);
        setupGetContext();
        setupRestoreCause(ERestoreCause.RTN);
        setupRestoreResourceClear();

        mockConstructors();

        when(mSuspendToRamControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);

        new StrAppRestoreResumeTask().doInBackground();

        verifyRestoreResourceIsCleared();
        verify(mRestoreApplicationMock).restore();
        verify(mSuspendToRamControllerMock, never()).sendShutDownRequestOn();
    }

    @Test
    public void REF_19150_UT_002_doInBackground_restoreMustNotBeInterrupted_causeIsRtn()
            throws Exception {
        setupConnections(true, true, true);
        setupGetContext();
        setupRestoreCause(ERestoreCause.RTN);
        setupRestoreResourceClear();

        mockConstructors();

        new StrAppRestoreResumeTask().doInBackground();

        verifyRestoreResourceIsCleared();
        verify(mRestoreApplicationMock).restore();
        verify(mSuspendToRamControllerMock).sendShutDownRequestOn();
    }

    @Test
    public void REF_19150_UT_003_doInBackground_causeIsFirstColdBoot() throws Exception {
        setupConnections(true, true, true);
        setupGetContext();
        setupRestoreCause(ERestoreCause.COLDBOOT);
        setupRestoreResourceClear();

        mockConstructors();

        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(true);

        new StrAppRestoreResumeTask().doInBackground();

        verifyRestoreResourceIsCleared();
        verify(mRestoreApplicationMock).restore();
        verify(mSuspendToRamControllerMock).sendShutDownRequestOn();
    }

    @Test
    public void REF_19150_UT_004_doInBackground_causeIsNone() throws Exception {
        setupConnections(true, true, true);
        setupGetContext();
        setupRestoreCause(ERestoreCause.NONE);
        setupRestoreResourceClear();

        mockConstructors();

        when(mFirstBootSaverMock.isFirstBoot()).thenReturn(true);

        new StrAppRestoreResumeTask().doInBackground();

        verifyRestoreResourceIsNeverCleared();
        verify(mRestoreApplicationMock).restore();
        verify(mSuspendToRamControllerMock).sendShutDownRequestOn();
    }

    @Test
    public void REF_19150_UT_005_doInBackground_canNotConnected() {
        setupConnections(false, true, true);

        new StrAppRestoreResumeTask().doInBackground();

        verify(mRestoreApplicationMock, never()).restore();
    }

    @Test
    public void REF_19150_UT_006_doInBackground_tbmControllerNotConnected() {
        setupConnections(true, false, true);

        new StrAppRestoreResumeTask().doInBackground();

        verify(mRestoreApplicationMock, never()).restore();
    }

    @Test
    public void REF_19150_UT_007_doInBackground_variantInfoNotConnected() {
        setupConnections(true, true, false);

        new StrAppRestoreResumeTask().doInBackground();

        verify(mRestoreApplicationMock, never()).restore();
    }

    @Test
    public void REF_19150_UT_008_doInBackground_causeIsColdBoot() throws Exception {
        setupConnections(true, true, true);
        setupGetContext();
        setupRestoreCause(ERestoreCause.COLDBOOT);
        setupRestoreResourceClear();

        mockConstructors();

        new StrAppRestoreResumeTask().doInBackground();

        verifyRestoreResourceIsNeverCleared();
        verify(mRestoreApplicationMock).restore();
        verify(mSuspendToRamControllerMock).sendShutDownRequestOn();
    }

    private void setupConnections(boolean isCanConnect, boolean isTbmConnect,
            boolean isVariantInfoConnect) {
        when(mFcaCarServiceManagerMock.isConnected()).thenReturn(isCanConnect);
        when(mTbmControllerManagerMock.isConnected()).thenReturn(isTbmConnect);
        when(mVarianInfoManagerMock.isConnected()).thenReturn(isVariantInfoConnect);
    }

    private void setupGetContext() {
        mockStatic(AppManagerService.class);
        when(AppManagerService.getContext()).thenReturn(mContextMock);
    }

    private void setupRestoreCause(ERestoreCause cause)  throws Exception {
        whenNew(RestoreApplicationSaver.class).withAnyArguments().
                thenReturn(mRestoreApplicationSaverMock);

        when(mRestoreApplicationSaverMock.getLastRestoreCause()).thenReturn(cause);
    }

    private void setupRestoreResourceClear()  throws Exception {
        whenNew(Uninstaller.class).withAnyArguments().thenReturn(mUninstallerMock);
        whenNew(AppManagerDRM.class).withAnyArguments().thenReturn(mAppManagerDrmMock);
    }

    private void mockConstructors() throws Exception {
        whenNew(RestoreApplication.class).withAnyArguments().thenReturn(mRestoreApplicationMock);
        whenNew(FirstBootSaver.class).withAnyArguments().thenReturn(mFirstBootSaverMock);
    }

    private void verifyRestoreResourceIsCleared() {
        verify(mUninstallerMock).uninstallAll(true);
        verify(mAppManagerDrmMock).deleteDRMProperties();
    }

    private void verifyRestoreResourceIsNeverCleared() {
        verify(mUninstallerMock, never()).uninstallAll(true);
        verify(mAppManagerDrmMock, never()).deleteDRMProperties();
    }
}
