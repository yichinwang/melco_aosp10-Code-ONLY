/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.uconnectservice.launcher;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.content.Context;
import android.os.AsyncTask;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.connections.ism.InfortaimentStateManager;
import com.fca.uconnectservice.restore.RestoreApplication;
import com.fca.uconnectservice.restore.RestoreApplication.ERestoreCause;
import com.fca.uconnectservice.suspendtoram.SuspendToRamController;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@PrepareForTest(fullyQualifiedNames = {
        "com.fca.uconnectservice.*",
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.content.Context",
        "android.os.AsyncTask*"})
@SuppressStaticInitializationFor({
        "com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "com.fca.uconnectservice.suspendtoram.SuspendToRamController"})
@RunWith(PowerMockRunner.class)
public class LaunchTaskTest {

    private LaunchTask mLaunchTask = null;

    @Mock private Context mContextMock;
    @Mock private RestoreApplication mRestoreApplicationMock;
    @Mock private InfortaimentStateManager mInfortaimentStateManagerMock;
    @Mock private SuspendToRamController mStrControllerMock;

    @Before
    public void createInstance() throws Exception {
        mockStatic(AppManagerService.class);
        mockStatic(MLog.class);
        mockStatic(SuspendToRamController.class);

        when(AppManagerService.getContext()).thenReturn(mContextMock);
        whenNew(RestoreApplication.class).withArguments(ERestoreCause.COLDBOOT)
                .thenReturn(mRestoreApplicationMock);
        whenNew(InfortaimentStateManager.class).withAnyArguments()
                .thenReturn(mInfortaimentStateManagerMock);
        when(SuspendToRamController.getInstance()).thenReturn(mStrControllerMock);

        suppress(MemberMatcher.everythingDeclaredIn(AsyncTask.class));

        mLaunchTask = new LaunchTask();
    }

    @Test
    public void REF_30809_UT_001_objectCreation() {
        assertNotNull(mLaunchTask);
    }

    @Test
    public void REF_30809_UT_002_launchingDone() {
        mLaunchTask.doInBackground();

        verify(mRestoreApplicationMock).restore();
        verify(mInfortaimentStateManagerMock).sendShutDownRequestOn(mContextMock);
    }

    @Test
    public void REF_30809_UT_003_restore_interrupted() {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(true);

        mLaunchTask.doInBackground();

        verify(mInfortaimentStateManagerMock, never()).sendShutDownRequestOn(mContextMock);
    }

    @Test
    public void REF_30809_UT_004_restore_not_interrupted() {
        when(mStrControllerMock.isRestoreMustBeInterrupted()).thenReturn(false);

        mLaunchTask.doInBackground();

        verify(mInfortaimentStateManagerMock).sendShutDownRequestOn(mContextMock);
    }
}
