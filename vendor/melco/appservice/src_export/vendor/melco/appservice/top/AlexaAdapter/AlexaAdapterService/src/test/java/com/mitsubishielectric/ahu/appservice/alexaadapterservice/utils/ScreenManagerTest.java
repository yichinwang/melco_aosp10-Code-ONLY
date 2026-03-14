/**
 * @file        ScreenManagerTest.java
 * Class used to handle the screen manager test stub.
 * @copyright   COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */
package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import android.app.ActivityManager;
import android.app.ComponentName;
import android.app.IActivityManager;
import android.app.IProcessObserver;
import android.app.TaskStackListener;
import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterServiceManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * Class used to handle the screen manager test stub.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"jdk.internal.reflect.*"})
@PrepareForTest({AlexaAdapterLog.class, AlexaAdapterServiceManager.class,
        ActivityManager.class})
public class ScreenManagerTest {

    /**
     * Variable to store the object of IActivityManager.
     */
    @Mock
    private IActivityManager mIActivityManager;

    /**
     * Variable to store the object of TaskStackListener.
     */
    @Mock
    private AlexaAdapterLog mLogUtility;

    /**
     * Variable to store the object of IProcessObserver.
     */
    private TaskStackListener mTaskStackListener;

    /**
     * Variable to store the object of ScreenManager.
     */
    private IProcessObserver.Stub mProcessObserver;

    /**
     * Variable to store the object of Context.
     */
    private ScreenManager mScreenManager;

    /**
     * Variable to store the object of ActivityManager.
     */
    @Mock
    private Context mContext;

    /**
     * Variable to store the object of .
     */
    private ActivityManager mActivityManager;

    /**
     * Method to setup test app.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(AlexaAdapterLog.class);
        PowerMockito.mockStatic(ActivityManager.class);
        MockitoAnnotations.openMocks(this);
        mLogUtility = mock(AlexaAdapterLog.class);
        Whitebox.setInternalState(AlexaAdapterLog.class, "sAlexaLogUtils",
                mLogUtility);
        mScreenManager = ScreenManager.getInstance();
        Whitebox.setInternalState(mScreenManager,
                "mIActivityManager", mIActivityManager);
        PowerMockito.when(ActivityManager.getService())
                .thenReturn(mIActivityManager);
        mTaskStackListener = Whitebox.getInternalState(mScreenManager,
                "mTaskStackListener");
        mProcessObserver = Whitebox.getInternalState(mScreenManager,
                "mProcessObserver");
        Whitebox.setInternalState(mScreenManager, "mLogUtility", mLogUtility);
    }

    /**
     * Method to test init.
     * @throws Exception : exception.
     */
    @Test
    public void testInit() throws Exception {
        mScreenManager.init(mContext);
        verify(mIActivityManager).registerProcessObserver(mProcessObserver);
        verify(mIActivityManager).registerTaskStackListener(mTaskStackListener);
    }

    /**
     * Method to test init_throwsRemoteException.
     * @throws Exception : exception.
     */
    @Test
    public void testInit_throwsRemoteException() throws Exception {
        doThrow(RemoteException.class).when(mIActivityManager)
                .registerTaskStackListener(mTaskStackListener);
        mScreenManager.init(mContext);
        verify(mIActivityManager, never()).registerProcessObserver(mProcessObserver);
    }

    /**
     * Method to test testGetTopActivityName_iActivityManagerNull.
     */
    @Test
    public void testTestGetTopActivityName_iActivityManagerNull() {
        Whitebox.setInternalState(mScreenManager, "mIActivityManager", (Object) null);
        mScreenManager.getTopActivityName();
        verifyNoMoreInteractions(mIActivityManager);
    }

    /**
     * Method to test testGetTopActivityName_iActivityManagerAllStackInfo_Null.
     * @throws RemoteException : exception.
     */
    @Test
    public void testTestGetTopActivityName_iActivityManagerAllStackInfo_Null() throws RemoteException {
        mScreenManager.getTopActivityName();
        verify(mIActivityManager).getAllStackInfos();
    }

    /**
     * Method to test testGetTopActivityName_iActivityManagerAllStackInfo.
     * @throws RemoteException : exception.
     */
    @Test
    public void testTestGetTopActivityName_iActivityManagerAllStackInfo() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        mScreenManager.getTopActivityName();
        verify(mIActivityManager).getAllStackInfos();
    }

    /**
     * Method to test testGetTopActivityName_getAllStackInfosNull.
     * @throws RemoteException : exception.
     */
    @Test
    public void testTestGetTopActivityName_getAllStackInfosNull() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        doThrow(RemoteException.class).when(mIActivityManager).getAllStackInfos();
        mScreenManager.getTopActivityName();
        verify(mIActivityManager).getAllStackInfos();
    }

    /**
     * Method to test getTopActivity_media.
     * @throws RemoteException : exception.
     */
    @Test
    public void testGetTopActivity_media() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.mitsubishielectric.ahu.app.media");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfo.topActivity = componentName;
        stackInfos.add(stackInfo);
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        assertEquals(Constants.ScreenName.MEDIA, mScreenManager.getTopActivity());
    }

    /**
     * Method to test getTopActivity_navi.
     * @throws RemoteException : exception.
     */
    @Test
    public void testGetTopActivity_navi() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.tomtom.r1navapp");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        assertEquals(Constants.ScreenName.NAV, mScreenManager.getTopActivity());
    }

    /**
     * Method to test getTopActivity_phone.
     * @throws RemoteException : exception.
     */
    @Test
    public void testGetTopActivity_phone() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.mitsubishielectric.ahu.app.phone");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        assertEquals(Constants.ScreenName.PHONE, mScreenManager.getTopActivity());
    }

    /**
     * Method to test getTopActivity_projection.
     * @throws RemoteException : exception.
     */
    @Test
    public void testGetTopActivity_projection() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.mitsubishielectric.ahu.appservice.showprojection");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        assertEquals(Constants.ScreenName.PROJECTION, mScreenManager.getTopActivity());
    }

    /**
     * Method to test getTopActivity_others.
     * @throws RemoteException : exception.
     */
    @Test
    public void testGetTopActivity_others() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.mitsubishielectric.ahu.app.app");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        assertEquals(Constants.ScreenName.OTHERS, mScreenManager.getTopActivity());
    }

    /**
     * Method to test taskStackChanged_media.
     * @throws RemoteException : exception.
     */
    @Test
    public void testTaskStackChanged_media() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.mitsubishielectric.ahu.app.media");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        mTaskStackListener.onTaskStackChanged();
        assertEquals(Constants.ScreenName.MEDIA,
                (int) Whitebox.getInternalState(mScreenManager, "mTopActivity"));
    }

    /**
     * Method to test taskStackChanged_packageNull.
     * @throws RemoteException : exception.
     */
    @Test
    public void testTaskStackChanged_packageNull() throws RemoteException {
        Whitebox.setInternalState(mScreenManager, "mTopActivity", Constants.ScreenName.HOME);
        mTaskStackListener.onTaskStackChanged();
        assertEquals(Constants.ScreenName.HOME,
                (int) Whitebox.getInternalState(mScreenManager, "mTopActivity"));
    }

    /**
     * Method to test processObserver_onForegroundActivitiesChanged.
     * @throws RemoteException : exception.
     */
    @Test
    public void testProcessObserver_onForegroundActivitiesChanged() {
        Whitebox.setInternalState(mScreenManager, "mTopActivity", Constants.ScreenName.HOME);
        mProcessObserver.onForegroundActivitiesChanged(0, 1, false);
        assertEquals(Constants.ScreenName.HOME,
                (int) Whitebox.getInternalState(mScreenManager, "mTopActivity"));
    }

    /**
     * Method to test processObserver_onForegroundActivitiesChangedMedia.
     * @throws RemoteException : exception.
     */
    @Test
    public void testProcessObserver_onForegroundActivitiesChangedMedia() throws RemoteException {
        List<ActivityManager.StackInfo> stackInfos = new ArrayList<>();
        ComponentName componentName = mock(ComponentName.class);
        when(componentName.getPackageName())
                .thenReturn("com.mitsubishielectric.ahu.app.media");
        ActivityManager.StackInfo stackInfo = new ActivityManager.StackInfo();
        stackInfos.add(stackInfo);
        stackInfo.topActivity = componentName;
        when(mIActivityManager.getAllStackInfos())
                .thenReturn(stackInfos);
        mProcessObserver.onForegroundActivitiesChanged(0, 1, false);
        assertEquals(Constants.ScreenName.MEDIA,
                (int) Whitebox.getInternalState(mScreenManager, "mTopActivity"));
    }

    /**
     * Method to test processDied.
     * @throws RemoteException : exception.
     */
    @Test
    public void testProcessDied() throws RemoteException {
        int topActivity = Whitebox.getInternalState(mScreenManager, "mTopActivity");
        mProcessObserver.onProcessDied(0, 0);
        assertEquals(topActivity, (int) Whitebox.getInternalState(mScreenManager, "mTopActivity"));
    }

    /**
     * Method to test foregroundServicesChanged.
     * @throws RemoteException : exception.
     */
    @Test
    public void testForegroundServicesChanged() throws RemoteException {
        int topActivity = Whitebox.getInternalState(mScreenManager, "mTopActivity");
        mProcessObserver.onForegroundServicesChanged(0, 0, 0);
        assertEquals(topActivity, (int) Whitebox.getInternalState(mScreenManager, "mTopActivity"));
    }
}