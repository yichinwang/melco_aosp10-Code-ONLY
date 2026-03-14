/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.app.ActivityManager;
import android.app.ActivityManager.StackInfo;
import android.app.IActivityManager;
import android.app.TaskStackListener;
import android.content.ComponentName;
import android.content.Context;
import android.os.Binder;
import android.os.RemoteException;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;

import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationServiceLog;
import com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.adapters.AospAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.reflect.Whitebox;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest({MLog.class, Binder.class, ComponentName.class, ActivityManager.class,
        AospAdapter.class, Display.class, DisplayMetrics.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog",
        "android.util.DisplayMetrics"})
public class AospAdapterTest {

    private final String PACKAGE_NAME = "package name";
    private final String TOP_ACTIVITY_CHANGE_LISTENERS_FIELD_NAME = "mTopActivityChangeListeners";
    public final String EMPTY_STRING = "";

    private final double DEFAULT_DIAGONAL_INCHES = 0.0;

    @Mock private Context mContextMock;
    @Mock private IActivityManager mIActivityManagerMock;
    @Mock private StackInfo mStackInfoMock;
    @Mock private ComponentName mComponentNameMock;
    @Mock private AospAdapter.ITopActivityChangeListener mITopActivityChangeListenerMock;
    @Mock private WindowManager mWindowManagerMock;
    @Mock private Display mDisplayMock;
    @Mock private DisplayMetrics mDisplayMetricsMock;

    @Captor ArgumentCaptor<TaskStackListener> mTaskStackListenerCaptor;

    private AospAdapter mAospAdapterInstance;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);
        mockStatic(ActivityManager.class);

        when(ActivityManager.getService()).thenReturn(mIActivityManagerMock);

        mAospAdapterInstance = AospAdapter.getInstance();
    }

    @Test
    public void REF_13813_UT_001_AospAdapter_getInstance() {
        assertNotNull(AospAdapter.getInstance());
    }

    @Test
    public void REF_13813_UT_002_AospAdapter_initializeConnection() {
        assertTrue(mAospAdapterInstance.initializeConnection(mContextMock));
        // coverage when the adapter already init
        assertTrue(mAospAdapterInstance.initializeConnection(mContextMock));
    }

    @Test
    public void REF_13813_UT_003_AospAdapter_terminateConnection() {
        assertTrue(mAospAdapterInstance.terminateConnection());
        // coverage when the adapter already terminate
        assertTrue(mAospAdapterInstance.terminateConnection());
    }

    @Test
    public void REF_13813_UT_004_AospAdapter_getTimestamp() {
        assertNotEquals(mAospAdapterInstance.getTimestamp(), 0);
    }

    @Test
    public void REF_13813_UT_005_AospAdapter_getTopActivityPackageName() throws Exception {
        when(mIActivityManagerMock.getFocusedStackInfo()).thenReturn(mStackInfoMock);
        mStackInfoMock.topActivity = mComponentNameMock;
        when(mComponentNameMock.getPackageName()).thenReturn(PACKAGE_NAME);

        assertEquals(mAospAdapterInstance.getTopActivityPackageName(), PACKAGE_NAME);
    }

    @Test
    public void REF_13813_UT_006_AospAdapter_getTopActivityPackageName_topActivityNull()
            throws Exception {
        when(mIActivityManagerMock.getFocusedStackInfo()).thenReturn(mStackInfoMock);
        mStackInfoMock.topActivity = null;

        assertEquals(mAospAdapterInstance.getTopActivityPackageName(), EMPTY_STRING);
    }

    @Test
    public void REF_13813_UT_007_AospAdapter_getTopActivityPackageName_focusedStackInfoNull()
            throws Exception {
        when(mIActivityManagerMock.getFocusedStackInfo()).thenReturn(null);

        assertEquals(mAospAdapterInstance.getTopActivityPackageName(), EMPTY_STRING);
    }

    @Test
    public void REF_13813_UT_008_AospAdapter_getTopActivityPackageName_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIActivityManagerMock).getFocusedStackInfo();

        assertEquals(mAospAdapterInstance.getTopActivityPackageName(), EMPTY_STRING);
        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION),
                anyString());
    }

    @Test
    public void REF_13813_UT_009_AospAdapter_startActivityStackListener()
            throws Exception {
        getTopActivityChangeListeners().clear();

        mAospAdapterInstance.startActivityStackListener(mITopActivityChangeListenerMock);
        verify(mIActivityManagerMock).registerTaskStackListener(any());

        // coverage when mTopActivityChangeListeners isn`t empty
        reset(mIActivityManagerMock);
        mAospAdapterInstance.startActivityStackListener(mITopActivityChangeListenerMock);
        verify(mIActivityManagerMock, never()).registerTaskStackListener(any());
    }

    @Test
    public void REF_13813_UT_010_AospAdapter_stopActivityStackListener() throws Exception {
        mAospAdapterInstance.stopActivityStackListener(mITopActivityChangeListenerMock);
        verify(mIActivityManagerMock, never()).unregisterTaskStackListener(any());

        // coverage when mTopActivityChangeListeners is empty
        getTopActivityChangeListeners().clear();
        mAospAdapterInstance.stopActivityStackListener(mITopActivityChangeListenerMock);
        verify(mIActivityManagerMock).unregisterTaskStackListener(any());
    }

    @Test
    public void REF_13813_UT_011_AospAdapter_stopActivityStackListener_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIActivityManagerMock).
                unregisterTaskStackListener(any());

        mAospAdapterInstance.stopActivityStackListener(mITopActivityChangeListenerMock);

        verifyStatic(MLog.class);
        MLog.w(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION), anyString());
    }

    @Test
    public void REF_13813_UT_012_AospAdapter_startActivityStackListener_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIActivityManagerMock).
                registerTaskStackListener(any());

        mAospAdapterInstance.startActivityStackListener(mITopActivityChangeListenerMock);

        verifyStatic(MLog.class);
        MLog.e(eq(FcaEventNotificationServiceLog.FUNC_ID),
                eq(FcaEventNotificationServiceLog.LOG_ID_ON_REMOTE_EXCEPTION), anyString());
    }

    @Test
    public void REF_13813_UT_013_AospAdapter_getPhysicalDisplaySize() throws Exception {
        mAospAdapterInstance.initializeConnection(mContextMock);
        when(mContextMock.getSystemService(Context.WINDOW_SERVICE)).thenReturn(mWindowManagerMock);
        when(mWindowManagerMock.getDefaultDisplay()).thenReturn(mDisplayMock);

        whenNew(DisplayMetrics.class).withNoArguments().thenReturn(mDisplayMetricsMock);
        mDisplayMetricsMock.widthPixels = 1280;
        mDisplayMetricsMock.xdpi = (float)240.0;
        mDisplayMetricsMock.heightPixels = 568;
        mDisplayMetricsMock.ydpi = (float)240.0;
        double expectedResult = 5.834856943880934;

        assertEquals(mAospAdapterInstance.getPhysicalDisplaySize(), expectedResult,
                DEFAULT_DIAGONAL_INCHES); // here as a format
    }

    @Test
    public void REF_13813_UT_014_AospAdapter_getPhysicalDisplaySize_adapterNotInit() {
        mAospAdapterInstance.terminateConnection();
        assertEquals(mAospAdapterInstance.getPhysicalDisplaySize(), DEFAULT_DIAGONAL_INCHES,
                DEFAULT_DIAGONAL_INCHES); // here as a format
    }

    @Test
    public void REF_13813_UT_015_AospAdapter_onTaskStackChanged() throws Exception {
        Set<AospAdapter.ITopActivityChangeListener> listeners = getTopActivityChangeListeners();
        listeners.clear();
        mAospAdapterInstance.startActivityStackListener(mITopActivityChangeListenerMock);
        verify(mIActivityManagerMock).registerTaskStackListener(mTaskStackListenerCaptor.capture());
        TaskStackListener listener = mTaskStackListenerCaptor.getValue();

        when(mIActivityManagerMock.getFocusedStackInfo()).thenReturn(mStackInfoMock);
        mStackInfoMock.topActivity = mComponentNameMock;
        when(mComponentNameMock.getPackageName()).thenReturn(PACKAGE_NAME);

        listeners.add(mITopActivityChangeListenerMock);

        listener.onTaskStackChanged();

        verify(mITopActivityChangeListenerMock).onTopActivityChanged(PACKAGE_NAME);
    }

    private Set<AospAdapter.ITopActivityChangeListener> getTopActivityChangeListeners() {
        return Whitebox.getInternalState(mAospAdapterInstance,
                TOP_ACTIVITY_CHANGE_LISTENERS_FIELD_NAME);
    }
}
