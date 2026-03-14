/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyBoolean;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.TaskStackListener;
import android.content.ComponentName;
import android.os.Binder;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.SystemClock;

import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@PrepareForTest({MLog.class, ActivityManagerAdapter.class,
        Handler.class, SystemClock.class, Binder.class, ComponentName.class})
@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"android.os.SystemClock", "android.os.Binder"})
public class ActivityManagerAdapterTest {

    private static final String packageName1 = "packageName1";
    private static final String packageName2 = "packageName2";

    ActivityManagerAdapter mAMAdapter = null;

    @Mock private IActivityManager mActivityManagerMock = null;
    @Mock private IFCAIUserDataCallback mIFCAIUserDataCallbackMock = null;
    // PowerMockito mocks
    private RemoteCallbackList<IFCAIUserDataCallback> mRemoteListMock
            = mock(RemoteCallbackList.class);
    private Handler mHandlerMock = mock(Handler.class);
    ComponentName mComponentNameMock = mock(ComponentName.class);

    @Before
    public void createInstance() {
        suppress(everythingDeclaredIn(SystemClock.class));
        suppress(everythingDeclaredIn(Binder.class));

        MockitoAnnotations.openMocks(this);

        mockStatic(MLog.class);

        when(mRemoteListMock.beginBroadcast()).thenReturn(1);
        when(mRemoteListMock.getBroadcastItem(anyInt()))
                .thenReturn(mIFCAIUserDataCallbackMock);
        doAnswer(invocation -> {
            Runnable r = (Runnable) invocation.getArgument(0);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));

        mAMAdapter = ActivityManagerAdapter.getInstance();
        resetSingleton();
    }

    private TaskStackListener getTaskStackListener() {
        return Whitebox.getInternalState(mAMAdapter, "mTaskStackListener");
    }

    private void mockStaticList(List list) {
        Whitebox.setInternalState(ActivityManagerAdapter.class,
                "sTargetActivitiesList", list);
    }

    private void mockTopPackageName(String packageName) throws RemoteException {
        ActivityManager.StackInfo focusedStackInfo = new ActivityManager.StackInfo();
        when(mActivityManagerMock.getFocusedStackInfo()).thenReturn(focusedStackInfo);
        focusedStackInfo.topActivity = mComponentNameMock;
        when(mComponentNameMock.getPackageName()).thenReturn(packageName);
    }

    private void resetSingleton() {
        Whitebox.setInternalState(mAMAdapter,
                "mAidlUserDataCallbacks", new RemoteCallbackList<>());
        Whitebox.setInternalState(mAMAdapter,
                "mAidlCallbacksEventsHandler", (Handler) null);
        Whitebox.setInternalState(mAMAdapter,
                "mActivityManager", (IActivityManager) null);
        Whitebox.setInternalState(mAMAdapter,
                "mLastProjectionStatus", new AtomicBoolean(false));
    }

    private void mockConnection() {
        mAMAdapter.initializeCallback(mHandlerMock, mRemoteListMock);
        mAMAdapter.initializeConnection(mActivityManagerMock);
    }

    @Test
    public void REF_19464_UT_001_ActivityManagerAdapter_initializeConnection_adapterInitialized()
            throws RemoteException {
        mockConnection();
        mAMAdapter.initializeConnection(mActivityManagerMock);

        verify(mActivityManagerMock)
                .unregisterTaskStackListener(any(TaskStackListener.class));
        verify(mActivityManagerMock, times(2))
                .registerTaskStackListener(any(TaskStackListener.class));
    }

    @Test
    public void REF_19464_UT_002_ActivityManagerAdapter_initializeConnection_remoteException()
            throws RemoteException {
        doThrow(new RemoteException())
                .when(mActivityManagerMock)
                .registerTaskStackListener(any(TaskStackListener.class));

        mockConnection();

        verify(mActivityManagerMock, never()).getFocusedStackInfo();
        verifyStatic(MLog.class);
        MLog.e(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_CREATE);
    }

    @Test
    public void REF_19464_UT_003_ActivityManagerAdapter_initializeConnection()
            throws RemoteException {
        mockConnection();

        verify(mActivityManagerMock)
                .registerTaskStackListener(any(TaskStackListener.class));
        verify(mActivityManagerMock).getFocusedStackInfo();
    }

    @Test
    public void REF_19464_UT_004_ActivityManagerAdapter_terminateConnection()
            throws RemoteException {
        mockConnection();

        mAMAdapter.terminateConnection();

        verify(mActivityManagerMock)
                .unregisterTaskStackListener(any(TaskStackListener.class));
    }

    @Test
    public void REF_19464_UT_005_ActivityManagerAdapter_terminateConnection_adapterNotInitialized()
            throws RemoteException {
        mAMAdapter.terminateConnection();

        verify(mActivityManagerMock, never())
                .unregisterTaskStackListener(any(TaskStackListener.class));
    }

    @Test
    public void REF_19464_UT_006_ActivityManagerAdapter_terminateConnection_RemoteException()
            throws RemoteException {
        mockConnection();

        doThrow(new RemoteException())
                .when(mActivityManagerMock)
                .unregisterTaskStackListener(any(TaskStackListener.class));

        mAMAdapter.terminateConnection();

        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_DESTROY);
    }

    @Test
    public void REF_19464_UT_007_ActivityManagerAdapter_isAdapterInitialized_true()
            throws RemoteException {
        mockConnection();

        assertTrue(mAMAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_008_ActivityManagerAdapter_isAdapterInitialized_falseConnection()
            throws RemoteException {
        mAMAdapter.initializeCallback(mHandlerMock, mRemoteListMock);

        assertFalse(mAMAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_009_ActivityManagerAdapter_isAdapterInitialized_falseCallback()
            throws RemoteException {
        mAMAdapter.initializeConnection(mActivityManagerMock);

        assertFalse(mAMAdapter.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_010_ActivityManagerAdapter_determineCurrentProjectionStatus_exception()
            throws RemoteException {
        when(mActivityManagerMock.getFocusedStackInfo())
                .thenThrow(new RemoteException());

        mockConnection();

        assertFalse(mAMAdapter.getProjectionStatus());
        verifyStatic(MLog.class);
        MLog.e(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_ON_CREATE);
    }

    @Test
    public void REF_19464_UT_011_ActivityManagerAdapter_determineCurrentProjectionStatus_stackNull()
            throws RemoteException {
        when(mActivityManagerMock.getFocusedStackInfo()).thenReturn(null);

        mockConnection();

        assertFalse(mAMAdapter.getProjectionStatus());
        verifyStatic(MLog.class, times(1));
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_IS_NULL);
    }

    @Test
    public void REF_19464_UT_012_ActivityManagerAdapter_determineCurrentProjectionStatus_activNull()
            throws RemoteException {
        ActivityManager.StackInfo focusedStackInfo = new ActivityManager.StackInfo();
        when(mActivityManagerMock.getFocusedStackInfo()).thenReturn(focusedStackInfo);
        focusedStackInfo.topActivity = null;

        mockConnection();

        verifyStatic(MLog.class, never());
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_IS_NULL);
        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_TOP_ACTIVITY_IS_NULL);
    }

    @Test
    public void REF_19464_UT_013_ActivityManagerAdapter_determineCurrentProjectionStatus_OK()
            throws RemoteException {
        mockTopPackageName(packageName1);

        mockConnection();

        verifyStatic(MLog.class, never());
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_IS_NULL);
        verifyStatic(MLog.class, never());
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_FOCUSED_STACK_INFO_TOP_ACTIVITY_IS_NULL);
    }

    @Test
    public void REF_19464_UT_014_ActivityManagerAdapter_getProjectionStatus_false()
            throws RemoteException {
        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName2);

        mockConnection();

        assertFalse(mAMAdapter.getProjectionStatus());
    }

    @Test
    public void REF_19464_UT_015_ActivityManagerAdapter_getProjectionStatus_true()
            throws RemoteException {
        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName1);

        mockConnection();

        assertTrue(mAMAdapter.getProjectionStatus());
    }

    @Test
    public void REF_19464_UT_016_ActivityManagerAdapter_onTaskStackChanged_exception_getStackInfo()
            throws RemoteException {
        when(mActivityManagerMock.getFocusedStackInfo())
                .thenThrow(new RemoteException());

        mockConnection();

        getTaskStackListener().onTaskStackChanged();

        verify(mIFCAIUserDataCallbackMock, never())
                .onProjectionStatusChange(anyBoolean());
        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_GET_STACK_INFO);
    }

    @Test
    public void REF_19464_UT_017_ActivityManagerAdapter_onTaskStackChanged_exception_broadcast()
            throws RemoteException {
        doThrow(new RemoteException())
                .when(mIFCAIUserDataCallbackMock)
                .onProjectionStatusChange(anyBoolean());

        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName1);

        mockConnection();

        mockTopPackageName(packageName2);
        getTaskStackListener().onTaskStackChanged();

        verifyStatic(MLog.class);
        MLog.w(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_REMOTE_EXCEPTION_TASK_STACK_CHANGED_BROADCAST);
    }

    @Test
    public void REF_19464_UT_018_ActivityManagerAdapter_onTaskStackChanged_broadcast()
            throws RemoteException {
        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName1);

        mockConnection();

        mockTopPackageName(packageName2);
        getTaskStackListener().onTaskStackChanged();

        verify(mIFCAIUserDataCallbackMock)
                .onProjectionStatusChange(anyBoolean());
    }

    @Test
    public void REF_19464_UT_019_ActivityManagerAdapter_onTaskStackChanged_noChange()
            throws RemoteException {
        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName1);

        mockConnection();

        getTaskStackListener().onTaskStackChanged();

        verify(mIFCAIUserDataCallbackMock, never())
                .onProjectionStatusChange(anyBoolean());
    }

    @Test
    public void REF_19464_UT_020_ActivityManagerAdapter_onTaskStackChanged_changeTrueToFalse()
            throws RemoteException {
        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName1);

        mockConnection();

        mockTopPackageName(packageName2);
        getTaskStackListener().onTaskStackChanged();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_PROJECTION_STATUS_CHANGED, 0);
    }

    @Test
    public void REF_19464_UT_021_ActivityManagerAdapter_onTaskStackChanged_changeFalseToTrue()
            throws RemoteException {
        mockStaticList(Arrays.asList(packageName1));
        mockTopPackageName(packageName2);

        mockConnection();

        mockTopPackageName(packageName1);
        getTaskStackListener().onTaskStackChanged();

        verifyStatic(MLog.class);
        MLog.i(FcaUserDataServiceLog.FUNC_ID,
                FcaUserDataServiceLog.LOG_ID_ON_PROJECTION_STATUS_CHANGED, 1);
    }
}
